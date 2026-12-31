package com.eliudsystems.saboresdelbarrio.negocios.ui

import android.app.Application
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.eliudsystems.saboresdelbarrio.negocios.data.ApiException
import com.eliudsystems.saboresdelbarrio.negocios.data.ImportedDishDraft
import com.eliudsystems.saboresdelbarrio.negocios.data.MenuImportResult
import com.eliudsystems.saboresdelbarrio.negocios.data.OwnerApiService
import com.eliudsystems.saboresdelbarrio.negocios.data.OwnerMenuItem
import com.eliudsystems.saboresdelbarrio.negocios.data.OwnerOrder
import com.eliudsystems.saboresdelbarrio.negocios.data.OwnerRestaurant
import com.eliudsystems.saboresdelbarrio.negocios.data.OwnerStats
import com.eliudsystems.saboresdelbarrio.negocios.data.SessionStorage
import com.eliudsystems.saboresdelbarrio.negocios.notifications.DeviceTokenRegistrar
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch

// Pantallas de App Negocios (N1..N6 del prototipo UI/UX).
enum class BizScreen {
    LOGIN,      // N1 · Iniciar sesión
    REGISTRO,   // N2 · Registro del negocio
    PANEL,      // N3 · Panel principal
    MENU,       // N4 · Mi menú
    PEDIDOS,    // N5 · Actividad / Pedidos por WhatsApp
    CUENTA,     // N6 · Mi negocio

    SETTINGS,   // N7 · Configuración - notificaciones
}

data class NegociosUiState(
    val screen: BizScreen = BizScreen.LOGIN,
    val isLoggedIn: Boolean = false,
    val username: String = "",
    val token: String? = null,
    val isBusy: Boolean = false,
    val isPhotoBusy: Boolean = false,
    val isLoadingData: Boolean = false,
    val restaurant: OwnerRestaurant? = null,
    val needsRestaurantSetup: Boolean = false, // true cuando /restaurants/my/ devuelve 404
    val stats: OwnerStats = OwnerStats(),
    val orders: List<OwnerOrder> = emptyList(),
    val highlightedOrderId: Int? = null,
    val pendingNotificationOrderId: Int? = null,
    val hasPendingNotificationOpen: Boolean = false,
    val updatingOrderId: Int? = null,
    val authError: String? = null,
    val unverifiedEmail: String? = null,       // para mostrar botón "Reenviar enlace"
    val registerSuccessMessage: String? = null,
    val authNotice: String? = null,
    val toastMessage: String? = null,
)

class NegociosViewModel(application: Application) : AndroidViewModel(application) {

    private val storage = SessionStorage(application)

    private val _uiState = MutableStateFlow(NegociosUiState())
    val uiState: StateFlow<NegociosUiState> = _uiState.asStateFlow()

    init {
        val saved = storage.loadSession()
        if (saved != null) {
            _uiState.update {
                it.copy(
                    isLoggedIn = true,
                    username = saved.username,
                    token = saved.token,
                    screen = BizScreen.PANEL,
                )
            }
            DeviceTokenRegistrar.sync(getApplication(), saved.token)
            loadOwnerData()
        }
    }

    fun navigateTo(screen: BizScreen) {
        _uiState.update {
            it.copy(
                screen = screen,
                highlightedOrderId = if (screen == BizScreen.PEDIDOS) {
                    it.highlightedOrderId
                } else {
                    null
                },
                authError = null,
                authNotice = null,
                registerSuccessMessage = null,
            )
        }
    }

    fun openOrdersFromNotification(orderId: Int?) {
        if (!_uiState.value.isLoggedIn) {
            _uiState.update {
                it.copy(
                    hasPendingNotificationOpen = true,
                    pendingNotificationOrderId = orderId,
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                screen = BizScreen.PEDIDOS,
                highlightedOrderId = orderId,
                hasPendingNotificationOpen = false,
                pendingNotificationOrderId = null,
                authError = null,
                authNotice = null,
                registerSuccessMessage = null,
            )
        }
        loadOwnerData()
    }

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.update { it.copy(authError = "Escribe tu correo y contraseña.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, authError = null, unverifiedEmail = null) }
            runCatching {
                OwnerApiService.login(email, password)
            }.onSuccess { session ->
                storage.saveSession(session.username, session.token)
                _uiState.update {
                    it.copy(
                        isBusy = false,
                        isLoggedIn = true,
                        username = session.username,
                        token = session.token,
                        screen = if (it.hasPendingNotificationOpen) {
                            BizScreen.PEDIDOS
                        } else {
                            BizScreen.PANEL
                        },
                        highlightedOrderId = it.pendingNotificationOrderId,
                        hasPendingNotificationOpen = false,
                        pendingNotificationOrderId = null,
                        toastMessage = "Bienvenido, ${session.username}",
                    )
                }
                DeviceTokenRegistrar.sync(getApplication(), session.token)
                loadOwnerData()
            }.onFailure { err ->
                val apiErr = err as? ApiException
                _uiState.update {
                    it.copy(
                        isBusy = false,
                        authError = err.message ?: "No se pudo iniciar sesión.",
                        unverifiedEmail = if (apiErr?.code == "email_not_verified") email.trim() else null,
                    )
                }
            }
        }
    }

    fun register(username: String, email: String, password: String) {
        if (username.isBlank() || email.isBlank() || password.length < 8) {
            _uiState.update {
                it.copy(authError = "Completa usuario (sin espacios), correo y contraseña de mínimo 8 caracteres.")
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, authError = null, registerSuccessMessage = null) }
            runCatching {
                OwnerApiService.register(username, email, password)
            }.onSuccess { message ->
                _uiState.update {
                    it.copy(
                        isBusy = false,
                        registerSuccessMessage = message,
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isBusy = false,
                        authError = err.message ?: "No se pudo crear la cuenta.",
                    )
                }
            }
        }
    }

    fun requestPasswordReset(email: String) {
        if (email.isBlank()) {
            _uiState.update {
                it.copy(authError = "Escribe el correo de tu negocio para recuperar tu contraseña.")
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, authError = null, authNotice = null) }
            runCatching {
                OwnerApiService.requestPasswordReset(email)
            }.onSuccess { message ->
                _uiState.update { it.copy(isBusy = false, authNotice = message) }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isBusy = false,
                        authError = err.message ?: "No se pudo enviar el enlace de recuperación.",
                    )
                }
            }
        }
    }

    fun resendVerification(email: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            runCatching {
                OwnerApiService.resendVerification(email)
            }.onSuccess { message ->
                _uiState.update { it.copy(isBusy = false, toastMessage = message) }
            }.onFailure { err ->
                _uiState.update { it.copy(isBusy = false, toastMessage = err.message ?: "No se pudo reenviar el correo.") }
            }
        }
    }

    fun logout() {
        _uiState.value.token?.let { sessionToken ->
            DeviceTokenRegistrar.unregister(getApplication(), sessionToken)
        }
        storage.clearSession()
        _uiState.value = NegociosUiState(
            screen = BizScreen.LOGIN,
            toastMessage = "Sesión cerrada",
        )
    }

    fun loadOwnerData(showToast: Boolean = false) {
        val token = _uiState.value.token ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingData = true) }
            runCatching {
                OwnerApiService.getMyRestaurant(token)
            }.onSuccess { restaurant ->
                val stats = runCatching { OwnerApiService.getMyStats(token) }.getOrDefault(OwnerStats())
                val orders = runCatching { OwnerApiService.getMyOrders(token) }
                    .getOrDefault(_uiState.value.orders)
                _uiState.update {
                    it.copy(
                        isLoadingData = false,
                        restaurant = restaurant,
                        needsRestaurantSetup = false,
                        stats = stats,
                        orders = orders,
                        toastMessage = if (showToast) "Actualizado" else it.toastMessage,
                    )
                }
            }.onFailure { err ->
                val apiErr = err as? ApiException
                when (apiErr?.statusCode) {
                    404 -> _uiState.update {
                        it.copy(
                            isLoadingData = false,
                            restaurant = null,
                            needsRestaurantSetup = true,
                        )
                    }
                    401 -> logout()
                    else -> _uiState.update {
                        it.copy(
                            isLoadingData = false,
                            toastMessage = err.message ?: "Error al cargar tu negocio",
                        )
                    }
                }
            }
        }
    }

    fun updateOrderStatus(
        orderId: Int,
        status: String,
        onSuccess: (OwnerOrder) -> Unit = {},
    ) {
        val token = _uiState.value.token ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(updatingOrderId = orderId) }
            runCatching {
                OwnerApiService.updateOrderStatus(token, orderId, status)
            }.onSuccess { updated ->
                _uiState.update { state ->
                    state.copy(
                        updatingOrderId = null,
                        highlightedOrderId = if (state.highlightedOrderId == updated.id) {
                            null
                        } else {
                            state.highlightedOrderId
                        },
                        orders = state.orders.map { order ->
                            if (order.id == updated.id) updated else order
                        },
                        toastMessage = "Pedido #${updated.id}: ${updated.statusLabel}",
                    )
                }
                onSuccess(updated)
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        updatingOrderId = null,
                        toastMessage = err.message ?: "No se pudo actualizar el pedido",
                    )
                }
            }
        }
    }

    fun toggleStoreOpen(open: Boolean) {
        val token = _uiState.value.token ?: return
        val current = _uiState.value.restaurant ?: return
        // Actualización optimista para que el switch se sienta instantáneo.
        _uiState.update { it.copy(restaurant = current.copy(isOpen = open)) }
        viewModelScope.launch {
            runCatching {
                OwnerApiService.setRestaurantOpen(token, open)
            }.onSuccess { updated ->
                _uiState.update {
                    it.copy(
                        restaurant = updated,
                        toastMessage = if (open) "Tienda abierta: ya te ven los vecinos"
                        else "Tienda cerrada en la app Cliente",
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        restaurant = current,
                        toastMessage = err.message ?: "No se pudo cambiar el estado",
                    )
                }
            }
        }
    }

    fun createRestaurant(
        name: String,
        description: String,
        category: String,
        address: String,
        whatsapp: String,
        opensAt: String,
        closesAt: String,
        days: String,
        deliveryInfo: String,
        paymentMethods: String,
    ) {
        val token = _uiState.value.token ?: return
        if (name.isBlank() || whatsapp.isBlank() || address.isBlank()) {
            showToast("Completa nombre, dirección y WhatsApp")
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            runCatching {
                OwnerApiService.createMyRestaurant(
                    token = token,
                    name = name,
                    description = description,
                    category = category,
                    address = address,
                    whatsapp = whatsapp,
                    opensAt = normalizeTime(opensAt),
                    closesAt = normalizeTime(closesAt),
                    days = days.ifBlank { "Lun – Dom" },
                    deliveryInfo = deliveryInfo,
                    paymentMethods = paymentMethods.ifBlank { "Efectivo" },
                )
            }.onSuccess { created ->
                _uiState.update {
                    it.copy(
                        isBusy = false,
                        restaurant = created,
                        needsRestaurantSetup = false,
                        screen = BizScreen.PANEL,
                        toastMessage = "¡Negocio publicado en Sabores del Barrio!",
                    )
                }
            }.onFailure { err ->
                _uiState.update { it.copy(isBusy = false, toastMessage = err.message ?: "Error al crear negocio") }
            }
        }
    }

    fun updateRestaurant(
        name: String,
        description: String,
        category: String,
        address: String,
        latitude: Double?,
        longitude: Double?,
        locationLabel: String,
        whatsapp: String,
        opensAt: String,
        closesAt: String,
        days: String,
        deliveryInfo: String,
        paymentMethods: String,
    ) {
        val token = _uiState.value.token ?: return
        val current = _uiState.value.restaurant ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            runCatching {
                OwnerApiService.updateMyRestaurant(
                    token = token,
                    name = name,
                    description = description,
                    category = category,
                    address = address,
                    latitude = latitude,
                    longitude = longitude,
                    locationLabel = locationLabel,
                    whatsapp = whatsapp,
                    opensAt = normalizeTime(opensAt),
                    closesAt = normalizeTime(closesAt),
                    days = days,
                    deliveryInfo = deliveryInfo,
                    paymentMethods = paymentMethods,
                    isOpen = current.isOpen,
                )
            }.onSuccess { updated ->
                _uiState.update {
                    it.copy(
                        isBusy = false,
                        restaurant = updated,
                        toastMessage = "Cambios guardados",
                    )
                }
            }.onFailure { err ->
                _uiState.update { it.copy(isBusy = false, toastMessage = err.message ?: "No se pudieron guardar los cambios") }
            }
        }
    }

    fun toggleDishSoldOut(item: OwnerMenuItem) {
        val token = _uiState.value.token ?: return
        val current = _uiState.value.restaurant ?: return
        val newSoldOut = !item.isSoldOut
        viewModelScope.launch {
            runCatching {
                OwnerApiService.setMenuItemSoldOut(token, item.id, newSoldOut)
            }.onSuccess { updatedItem ->
                val newItems = current.menuItems.map { if (it.id == updatedItem.id) updatedItem else it }
                _uiState.update {
                    it.copy(
                        restaurant = current.copy(menuItems = newItems),
                        toastMessage = if (newSoldOut) "Marcado como agotado" else "Disponible de nuevo",
                    )
                }
            }.onFailure { err ->
                showToast(err.message ?: "No se pudo actualizar el platillo")
            }
        }
    }

    fun addDish(name: String, description: String, priceText: String, isDailySpecial: Boolean, photoUri: Uri? = null) {
        val token = _uiState.value.token ?: return
        val current = _uiState.value.restaurant ?: return
        val price = priceText.replace(",", ".").toDoubleOrNull()
        if (name.isBlank() || price == null || price <= 0.0) {
            showToast("Escribe un nombre y precio válidos")
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            runCatching {
                val created = OwnerApiService.createMenuItem(token, name, description, price, isDailySpecial)
                if (photoUri == null) {
                    created to null
                } else {
                    runCatching { uploadDishPhotoInternal(token, created.id, photoUri) }
                        .fold(
                            onSuccess = { updated -> updated to null },
                            onFailure = { err -> created to (err.message ?: "No se pudo subir la foto") },
                        )
                }
            }.onSuccess { (created, photoError) ->
                _uiState.update {
                    it.copy(
                        isBusy = false,
                        restaurant = current.copy(menuItems = current.menuItems + created),
                        toastMessage = if (photoError == null) {
                            "“${created.name}” agregado a tu menú"
                        } else {
                            "Platillo agregado, pero la foto falló: $photoError"
                        },
                    )
                }
            }.onFailure { err ->
                _uiState.update { it.copy(isBusy = false, toastMessage = err.message ?: "No se pudo agregar") }
            }
        }
    }

    fun importMenuItems(
        drafts: List<ImportedDishDraft>,
        onResult: (MenuImportResult?) -> Unit,
    ) {
        val token = _uiState.value.token ?: return
        val current = _uiState.value.restaurant ?: return
        val selected = drafts.filter { it.selected }
        val invalid = selected.firstOrNull {
            it.name.trim().length < 2 ||
                it.priceText.replace(",", ".").toDoubleOrNull()?.let { price -> price <= 0.0 } != false
        }
        if (selected.isEmpty() || invalid != null) {
            showToast("Revisa nombres y precios antes de importar")
            onResult(null)
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            runCatching {
                OwnerApiService.importMenuItems(token, selected)
            }.onSuccess { result ->
                val knownIds = current.menuItems.map { it.id }.toSet()
                val appended = result.items.filterNot { it.id in knownIds }
                _uiState.update {
                    it.copy(
                        isBusy = false,
                        restaurant = current.copy(menuItems = current.menuItems + appended),
                        toastMessage = "${result.createdCount} platillos importados",
                    )
                }
                onResult(result)
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isBusy = false,
                        toastMessage = err.message ?: "No se pudo importar el menú",
                    )
                }
                onResult(null)
            }
        }
    }

    fun updateDish(
        item: OwnerMenuItem,
        name: String,
        description: String,
        priceText: String,
        isDailySpecial: Boolean,
        isSoldOut: Boolean,
    ) {
        val token = _uiState.value.token ?: return
        val current = _uiState.value.restaurant ?: return
        val price = priceText.replace(",", ".").toDoubleOrNull()
        if (name.isBlank() || price == null || price <= 0.0) {
            showToast("Escribe un nombre y precio válidos")
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            runCatching {
                OwnerApiService.updateMenuItem(token, item.id, name, description, price, isDailySpecial, isSoldOut)
            }.onSuccess { updated ->
                val list = current.menuItems.map { if (it.id == updated.id) updated else it }
                _uiState.update {
                    it.copy(
                        isBusy = false,
                        restaurant = current.copy(menuItems = list),
                        toastMessage = "Platillo actualizado",
                    )
                }
            }.onFailure { err ->
                _uiState.update { it.copy(isBusy = false, toastMessage = err.message ?: "No se pudo editar") }
            }
        }
    }

    fun deleteDish(item: OwnerMenuItem) {
        val token = _uiState.value.token ?: return
        val current = _uiState.value.restaurant ?: return
        viewModelScope.launch {
            runCatching {
                OwnerApiService.deleteMenuItem(token, item.id)
            }.onSuccess {
                _uiState.update {
                    it.copy(
                        restaurant = current.copy(menuItems = current.menuItems.filterNot { d -> d.id == item.id }),
                        toastMessage = "Platillo eliminado",
                    )
                }
            }.onFailure { err ->
                showToast(err.message ?: "No se pudo eliminar")
            }
        }
    }


    fun uploadRestaurantPhoto(uri: Uri) {
        val token = _uiState.value.token ?: return
        val current = _uiState.value.restaurant ?: return
        if (current.photoFiles.size >= 3) {
            showToast("Máximo 3 fotos por negocio")
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isPhotoBusy = true) }
            runCatching {
                val image = readImage(uri)
                OwnerApiService.uploadRestaurantPhoto(token, image.bytes, image.mimeType, image.fileName)
                OwnerApiService.getMyRestaurant(token)
            }.onSuccess { updated ->
                _uiState.update {
                    it.copy(
                        isPhotoBusy = false,
                        restaurant = updated,
                        toastMessage = "Foto del negocio subida",
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isPhotoBusy = false,
                        toastMessage = err.message ?: "No se pudo subir la foto",
                    )
                }
            }
        }
    }

    fun deleteRestaurantPhoto(photoId: Int) {
        val token = _uiState.value.token ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isPhotoBusy = true) }
            runCatching {
                OwnerApiService.deleteRestaurantPhoto(token, photoId)
                OwnerApiService.getMyRestaurant(token)
            }.onSuccess { updated ->
                _uiState.update {
                    it.copy(
                        isPhotoBusy = false,
                        restaurant = updated,
                        toastMessage = "Foto eliminada",
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isPhotoBusy = false,
                        toastMessage = err.message ?: "No se pudo eliminar la foto",
                    )
                }
            }
        }
    }


    fun setRestaurantCoverPhoto(photoId: Int) {
        val token = _uiState.value.token ?: return
        val previous = _uiState.value.restaurant ?: return
        val selected = previous.photoFiles.firstOrNull { it.id == photoId } ?: return

        val reordered = (listOf(selected) + previous.photoFiles.filter { it.id != photoId })
            .mapIndexed { index, photo -> photo.copy(position = index) }

        // La etiqueta PORTADA se mueve de inmediato en pantalla.
        _uiState.update {
            it.copy(
                isPhotoBusy = true,
                restaurant = previous.copy(
                    photoFiles = reordered,
                    photos = reordered.map { photo -> photo.imageUrl },
                ),
            )
        }

        viewModelScope.launch {
            runCatching {
                OwnerApiService.setRestaurantCoverPhoto(token, photoId)
                OwnerApiService.getMyRestaurant(token)
            }.onSuccess { updated ->
                _uiState.update {
                    it.copy(
                        isPhotoBusy = false,
                        restaurant = updated,
                        toastMessage = "Portada actualizada",
                    )
                }
            }.onFailure { err ->
                // Si Django falla, regresa el orden anterior y muestra el error.
                _uiState.update {
                    it.copy(
                        isPhotoBusy = false,
                        restaurant = previous,
                        toastMessage = err.message ?: "No se pudo cambiar la portada",
                    )
                }
            }
        }
    }

    fun uploadDishPhoto(item: OwnerMenuItem, uri: Uri) {
        val token = _uiState.value.token ?: return
        val current = _uiState.value.restaurant ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isPhotoBusy = true) }
            runCatching {
                uploadDishPhotoInternal(token, item.id, uri)
            }.onSuccess { updated ->
                _uiState.update {
                    it.copy(
                        isPhotoBusy = false,
                        restaurant = current.copy(
                            menuItems = current.menuItems.map { dish ->
                                if (dish.id == updated.id) updated else dish
                            },
                        ),
                        toastMessage = "Foto de “${updated.name}” actualizada",
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isPhotoBusy = false,
                        toastMessage = err.message ?: "No se pudo subir la foto",
                    )
                }
            }
        }
    }

    fun deleteDishPhoto(item: OwnerMenuItem) {
        val token = _uiState.value.token ?: return
        val current = _uiState.value.restaurant ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isPhotoBusy = true) }
            runCatching {
                OwnerApiService.deleteMenuItemPhoto(token, item.id)
            }.onSuccess {
                _uiState.update {
                    it.copy(
                        isPhotoBusy = false,
                        restaurant = current.copy(
                            menuItems = current.menuItems.map { dish ->
                                if (dish.id == item.id) dish.copy(imageUrl = null) else dish
                            },
                        ),
                        toastMessage = "Foto del platillo eliminada",
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isPhotoBusy = false,
                        toastMessage = err.message ?: "No se pudo eliminar la foto",
                    )
                }
            }
        }
    }

    private suspend fun uploadDishPhotoInternal(
        token: String,
        itemId: Int,
        uri: Uri,
    ): OwnerMenuItem {
        val image = readImage(uri)
        return OwnerApiService.uploadMenuItemPhoto(
            token = token,
            itemId = itemId,
            imageBytes = image.bytes,
            mimeType = image.mimeType,
            fileName = image.fileName,
        )
    }

    private data class SelectedImage(
        val bytes: ByteArray,
        val mimeType: String,
        val fileName: String,
    )

    private suspend fun readImage(uri: Uri): SelectedImage = withContext(Dispatchers.IO) {
        val resolver = getApplication<Application>().contentResolver
        val mimeType = resolver.getType(uri) ?: "image/jpeg"
        val bytes = resolver.openInputStream(uri)?.use { it.readBytes() }
            ?: throw IllegalStateException("No se pudo leer la imagen seleccionada")
        var fileName: String? = null
        resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (index >= 0) fileName = cursor.getString(index)
            }
        }
        val extension = when (mimeType) {
            "image/png" -> "png"
            "image/webp" -> "webp"
            else -> "jpg"
        }
        SelectedImage(
            bytes = bytes,
            mimeType = mimeType,
            fileName = fileName?.takeIf { it.isNotBlank() } ?: "foto.$extension",
        )
    }

    fun showToast(message: String) {
        _uiState.update { it.copy(toastMessage = message) }
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    private fun normalizeTime(input: String): String {
        val clean = input.trim()
        return if (clean.matches(Regex("^\\d{2}:\\d{2}$"))) "$clean:00" else clean
    }
}
