package com.eliudsystems.saboresdelbarrio.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.eliudsystems.saboresdelbarrio.data.ApiService
import com.eliudsystems.saboresdelbarrio.data.CartItem
import com.eliudsystems.saboresdelbarrio.data.GuestProfile
import com.eliudsystems.saboresdelbarrio.data.LocalStorage
import com.eliudsystems.saboresdelbarrio.data.MenuItem
import com.eliudsystems.saboresdelbarrio.data.OrderRecord
import com.eliudsystems.saboresdelbarrio.data.Restaurant
import com.eliudsystems.saboresdelbarrio.util.FormatUtils
import com.eliudsystems.saboresdelbarrio.util.LocationHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Pantallas de la app Cliente (iguales a C1..C6 del prototipo UI/UX).
enum class ClientScreen {
    INICIO,     // C1 · Inicio · Catálogo
    EXPLORAR,   // C4 · Explorar
    FAVORITOS,  // C5 · Favoritos
    PEDIDOS,    // C6 · Mis pedidos
    DETALLE,    // C2 · Menú del negocio
    CARRITO,    // C3 · Tu pedido
    EXITO,      // Confirmación tras enviar por WhatsApp
}

// Estado completo de la app en un solo lugar (como los useState de Catalog.jsx en React).
data class SaboresUiState(
    val screen: ClientScreen = ClientScreen.INICIO,
    val previousTab: ClientScreen = ClientScreen.INICIO,
    val restaurants: List<Restaurant> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val searchQuery: String = "",
    val selectedCategory: String = "Todos",
    val onlyOpen: Boolean = false,
    val favoriteIds: Set<Int> = emptySet(),
    val selectedRestaurantId: Int? = null,
    val cartRestaurantId: Int? = null,
    val cartQuantities: Map<Int, Int> = emptyMap(), // Map<MenuItem.id, cantidad>
    val orderNote: String = "",
    val customerName: String = "",
    val customerWhatsapp: String = "",
    val fulfillment: String = "pickup",
    val deliveryAddress: String = "",
    val isSendingOrder: Boolean = false,
    val orders: List<OrderRecord> = emptyList(),
    val lastOrderedRestaurantName: String? = null,
    val directWhatsAppRestaurant: Restaurant? = null, // Para hoja "WhatsApp directo"
    val showOrderPreviewSheet: Boolean = false,         // Para hoja "Así llega tu pedido"
    val userLatitude: Double? = null,
    val userLongitude: Double? = null,
    val gpsZoneLabel: String? = null,
    val toastMessage: String? = null,
) {
    // Lista de categorías disponibles basada en los negocios reales de la API.
    val categories: List<String>
        get() = listOf("Todos") + restaurants.map { it.category }.distinct().sorted()

    // Distancia en km desde el usuario hasta un restaurante (null si falta GPS o coordenadas).
    fun distanceKmFor(restaurant: Restaurant): Double? {
        val uLat = userLatitude ?: return null
        val uLon = userLongitude ?: return null
        val rLat = restaurant.latitude ?: return null
        val rLon = restaurant.longitude ?: return null
        return LocationHelper.distanceKm(uLat, uLon, rLat, rLon)
    }

    // Negocios filtrados por búsqueda, categoría y switch "Abiertos".
    // Abiertos siempre primero, y dentro de cada grupo los más cercanos primero si hay GPS.
    val filteredRestaurants: List<Restaurant>
        get() {
            val query = searchQuery.trim().lowercase()
            return restaurants.filter { restaurant ->
                if (selectedCategory != "Todos" && restaurant.category != selectedCategory) {
                    return@filter false
                }
                if (onlyOpen && !restaurant.isOpen) {
                    return@filter false
                }
                if (query.isNotEmpty()) {
                    val searchable = buildString {
                        append(restaurant.name).append(' ')
                        append(restaurant.category).append(' ')
                        append(restaurant.description).append(' ')
                        restaurant.menuItems.forEach { append(it.name).append(' ') }
                    }.lowercase()
                    if (query !in searchable) return@filter false
                }
                true
            }.sortedWith(
                compareByDescending<Restaurant> { it.isOpen }
                    .thenBy { distanceKmFor(it) ?: Double.MAX_VALUE },
            )
        }

    // Restaurante abierto en la pantalla de detalle (C2).
    val selectedRestaurant: Restaurant?
        get() = restaurants.firstOrNull { it.id == selectedRestaurantId }

    // Restaurante dueño de los platillos que están en el carrito.
    val cartRestaurant: Restaurant?
        get() = restaurants.firstOrNull { it.id == cartRestaurantId }

    // Platillos del carrito con su cantidad actual.
    val cartItems: List<CartItem>
        get() {
            val rest = cartRestaurant ?: return emptyList()
            return rest.menuItems.mapNotNull { item ->
                val qty = cartQuantities[item.id] ?: 0
                if (qty > 0) CartItem(item = item, quantity = qty) else null
            }
        }

    val cartTotalCount: Int
        get() = cartItems.sumOf { it.quantity }

    val cartTotalPrice: Double
        get() = cartItems.sumOf { it.lineTotal }

    // Etiqueta de zona mostrada en el encabezado verde.
    val zoneLabel: String
        get() = gpsZoneLabel
            ?: restaurants.map { it.locationLabel }.firstOrNull { it.isNotBlank() }
            ?: "Tu colonia"

    val hasGpsLocation: Boolean
        get() = userLatitude != null && userLongitude != null

    val favoriteRestaurants: List<Restaurant>
        get() = restaurants.filter { it.id in favoriteIds }
}

// ViewModel: guarda los datos aunque el usuario gire el celular.
// AndroidViewModel nos da acceso seguro al Context para SharedPreferences.
class SaboresViewModel(application: Application) : AndroidViewModel(application) {

    private val storage = LocalStorage(application)

    private val guestProfile = storage.loadGuestProfile()
    private val _uiState = MutableStateFlow(
        SaboresUiState(
            favoriteIds = storage.loadFavoriteIds(),
            orders = storage.loadOrders(),
            customerName = guestProfile.name,
            customerWhatsapp = guestProfile.whatsapp,
            fulfillment = guestProfile.fulfillment,
            deliveryAddress = guestProfile.address,
        ),
    )
    // La UI solo lee este StateFlow (inmutable desde fuera).
    val uiState: StateFlow<SaboresUiState> = _uiState.asStateFlow()

    init {
        loadRestaurants()
        if (LocationHelper.hasLocationPermission(application)) {
            refreshUserLocation(showFeedback = false)
        }
    }

    fun refreshUserLocation(showFeedback: Boolean = true) {
        viewModelScope.launch {
            val location = LocationHelper.getLastKnownLocation(getApplication())
            if (location != null) {
                _uiState.update {
                    it.copy(
                        userLatitude = location.latitude,
                        userLongitude = location.longitude,
                        gpsZoneLabel = location.label,
                        toastMessage = if (showFeedback) "Ubicación actualizada: ${location.label}" else it.toastMessage,
                    )
                }
            } else if (showFeedback) {
                showToast("No pudimos obtener tu GPS por ahora")
            }
        }
    }

    fun loadRestaurants(showSpinner: Boolean = true) {
        viewModelScope.launch {
            if (showSpinner) {
                _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            }
            runCatching {
                ApiService.fetchRestaurants()
            }.onSuccess { list ->
                _uiState.update { current ->
                    val validIds = list.map { it.id }.toSet()
                    current.copy(
                        restaurants = list,
                        isLoading = false,
                        errorMessage = null,
                        selectedRestaurantId = current.selectedRestaurantId?.takeIf { it in validIds },
                    )
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = error.message
                            ?: "Revisa tu conexión a internet e intenta de nuevo.",
                    )
                }
            }
        }
    }

    fun navigateToTab(tab: ClientScreen) {
        _uiState.update {
            it.copy(
                screen = tab,
                previousTab = tab,
                directWhatsAppRestaurant = null,
                showOrderPreviewSheet = false,
            )
        }
    }

    fun openRestaurant(restaurant: Restaurant) {
        _uiState.update { current ->
            val tab = if (current.screen in setOf(
                    ClientScreen.INICIO,
                    ClientScreen.EXPLORAR,
                    ClientScreen.FAVORITOS,
                    ClientScreen.PEDIDOS,
                )
            ) current.screen else current.previousTab
            current.copy(
                screen = ClientScreen.DETALLE,
                previousTab = tab,
                selectedRestaurantId = restaurant.id,
                directWhatsAppRestaurant = null,
            )
        }
        // Igual que la web: avisamos al panel que alguien abrió la ficha.
        viewModelScope.launch {
            ApiService.trackEvent(restaurant.id, "detail_view")
        }
    }

    fun openRestaurantById(restaurantId: Int) {
        val restaurant = _uiState.value.restaurants.firstOrNull { it.id == restaurantId }
        if (restaurant != null) {
            openRestaurant(restaurant)
        } else {
            showToast("Ese negocio ya no está disponible")
        }
    }

    fun goBackFromDetail() {
        _uiState.update { it.copy(screen = it.previousTab) }
    }

    fun openCart() {
        _uiState.update { it.copy(screen = ClientScreen.CARRITO) }
    }

    fun goBackFromCart() {
        _uiState.update { current ->
            val target = if (current.selectedRestaurantId != null) {
                ClientScreen.DETALLE
            } else {
                current.previousTab
            }
            current.copy(screen = target)
        }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun setCategory(category: String) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun toggleOnlyOpen() {
        _uiState.update { it.copy(onlyOpen = !it.onlyOpen) }
    }

    fun clearFilters() {
        _uiState.update {
            it.copy(searchQuery = "", selectedCategory = "Todos", onlyOpen = false)
        }
    }

    fun toggleFavorite(restaurantId: Int) {
        val currentFavs = _uiState.value.favoriteIds
        val isNowFavorite = restaurantId !in currentFavs
        val updated = if (isNowFavorite) currentFavs + restaurantId else currentFavs - restaurantId
        storage.saveFavoriteIds(updated)
        _uiState.update {
            it.copy(
                favoriteIds = updated,
                toastMessage = if (isNowFavorite) "Guardado en favoritos" else "Quitado de favoritos",
            )
        }
    }

    fun updateItemQuantity(restaurantId: Int, item: MenuItem, delta: Int) {
        if (item.unavailable && delta > 0) return
        _uiState.update { current ->
            // Si el vecino agrega de un negocio distinto, reiniciamos el carrito
            // para no mezclar pedidos de dos WhatsApps diferentes.
            val switchedRestaurant = current.cartRestaurantId != null &&
                current.cartRestaurantId != restaurantId &&
                current.cartQuantities.isNotEmpty()
            val baseMap = if (switchedRestaurant) emptyMap() else current.cartQuantities
            val newQty = ((baseMap[item.id] ?: 0) + delta).coerceIn(0, 99)
            val newMap = if (newQty == 0) baseMap - item.id else baseMap + (item.id to newQty)

            current.copy(
                cartRestaurantId = if (newMap.isEmpty()) null else restaurantId,
                cartQuantities = newMap,
                toastMessage = if (switchedRestaurant) "Nuevo pedido iniciado en este negocio" else current.toastMessage,
            )
        }
    }

    fun setOrderNote(note: String) {
        _uiState.update { it.copy(orderNote = note) }
    }

    fun setCustomerName(name: String) {
        _uiState.update { it.copy(customerName = name) }
        saveGuestProfile()
    }

    fun setCustomerWhatsapp(whatsapp: String) {
        _uiState.update { it.copy(customerWhatsapp = whatsapp) }
        saveGuestProfile()
    }

    fun setFulfillment(fulfillment: String) {
        _uiState.update { it.copy(fulfillment = fulfillment) }
        saveGuestProfile()
    }

    fun setDeliveryAddress(address: String) {
        _uiState.update { it.copy(deliveryAddress = address) }
        saveGuestProfile()
    }

    private fun saveGuestProfile() {
        val state = _uiState.value
        storage.saveGuestProfile(
            GuestProfile(
                name = state.customerName,
                whatsapp = state.customerWhatsapp,
                fulfillment = state.fulfillment,
                address = state.deliveryAddress,
            ),
        )
    }

    fun openDirectWhatsAppSheet(restaurant: Restaurant) {
        _uiState.update { it.copy(directWhatsAppRestaurant = restaurant) }
    }

    fun closeDirectWhatsAppSheet() {
        _uiState.update { it.copy(directWhatsAppRestaurant = null) }
    }

    fun trackDirectWhatsAppClick(restaurant: Restaurant) {
        _uiState.update { it.copy(directWhatsAppRestaurant = null) }
        viewModelScope.launch {
            ApiService.trackEvent(restaurant.id, "whatsapp_click")
        }
    }

    fun openOrderPreviewSheet() {
        val state = _uiState.value
        val digits = state.customerWhatsapp.filter { it.isDigit() }
        when {
            state.customerName.trim().length < 2 ->
                showToast("Escribe tu nombre para que el negocio sepa quién pide")
            digits.length !in 10..15 ->
                showToast("Escribe un número de WhatsApp válido")
            state.fulfillment == "delivery" && state.deliveryAddress.trim().length < 5 ->
                showToast("Escribe la dirección de entrega")
            else -> _uiState.update { it.copy(showOrderPreviewSheet = true) }
        }
    }

    fun closeOrderPreviewSheet() {
        _uiState.update { it.copy(showOrderPreviewSheet = false) }
    }

    // Guarda el pedido en Django, obtiene su folio y devuelve el
    // mensaje listo para abrir WhatsApp con ese mismo folio.
    fun confirmAndBuildOrderWhatsApp(
        onReady: (Restaurant, String) -> Unit,
    ) {
        val state = _uiState.value
        val restaurant = state.cartRestaurant ?: return
        val items = state.cartItems
        if (items.isEmpty() || state.isSendingOrder) return

        _uiState.update { it.copy(isSendingOrder = true) }
        viewModelScope.launch {
            ApiService.trackEvent(restaurant.id, "whatsapp_click")
            val orderId = ApiService.createOrder(
                restaurantId = restaurant.id,
                items = items,
                customerName = state.customerName,
                customerWhatsapp = state.customerWhatsapp,
                fulfillment = state.fulfillment,
                deliveryAddress = state.deliveryAddress,
                note = state.orderNote,
            )
            if (orderId == null) {
                _uiState.update {
                    it.copy(
                        isSendingOrder = false,
                        toastMessage = "No se pudo guardar el pedido. Revisa tu conexión e inténtalo otra vez.",
                    )
                }
                return@launch
            }

            val total = state.cartTotalPrice
            val message = FormatUtils.buildOrderMessage(
                restaurant = restaurant,
                items = items,
                total = total,
                note = state.orderNote,
                customerName = state.customerName,
                orderId = orderId,
                fulfillment = state.fulfillment,
                deliveryAddress = state.deliveryAddress,
            )
            val record = OrderRecord(
                id = orderId.toLong(),
                restaurantId = restaurant.id,
                restaurantName = restaurant.name,
                coverPhoto = restaurant.coverPhoto,
                itemsSummary = items.joinToString(", ") { "${it.quantity}× ${it.item.name}" },
                total = total,
                createdAtMillis = System.currentTimeMillis(),
            )
            val updatedOrders = listOf(record) + state.orders
            storage.saveOrders(updatedOrders)
            _uiState.update {
                it.copy(
                    orders = updatedOrders,
                    cartQuantities = emptyMap(),
                    cartRestaurantId = null,
                    orderNote = "",
                    isSendingOrder = false,
                    lastOrderedRestaurantName = restaurant.name,
                    showOrderPreviewSheet = false,
                    screen = ClientScreen.EXITO,
                )
            }
            onReady(restaurant, message)
        }
    }

    fun showToast(message: String) {
        _uiState.update { it.copy(toastMessage = message) }
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }
}
