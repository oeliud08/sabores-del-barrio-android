package com.eliudsystems.saboresdelbarrio.ui

import android.Manifest
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.eliudsystems.saboresdelbarrio.ui.components.BottomNavBar
import com.eliudsystems.saboresdelbarrio.ui.components.WhatsAppPreviewSheet
import com.eliudsystems.saboresdelbarrio.ui.screens.CartScreen
import com.eliudsystems.saboresdelbarrio.ui.screens.ExploreScreen
import com.eliudsystems.saboresdelbarrio.ui.screens.FavoritesScreen
import com.eliudsystems.saboresdelbarrio.ui.screens.HomeScreen
import com.eliudsystems.saboresdelbarrio.ui.screens.OrderSuccessScreen
import com.eliudsystems.saboresdelbarrio.ui.screens.OrdersScreen
import com.eliudsystems.saboresdelbarrio.ui.screens.RestaurantDetailScreen
import com.eliudsystems.saboresdelbarrio.ui.theme.AppBackground
import com.eliudsystems.saboresdelbarrio.ui.theme.CardWhite
import com.eliudsystems.saboresdelbarrio.ui.theme.InkDark
import com.eliudsystems.saboresdelbarrio.util.FormatUtils
import com.eliudsystems.saboresdelbarrio.util.LocationHelper
import kotlinx.coroutines.delay

// Composable raíz que conecta el ViewModel, todas las pantallas (C1..C6),
// la barra inferior y las hojas de vista previa de WhatsApp.
@Composable
fun SaboresApp(vm: SaboresViewModel = viewModel()) {
    val state by vm.uiState.collectAsState()
    val context = LocalContext.current

    // Solicitud de permiso de ubicación en tiempo de ejecución (Android 6+).
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            vm.refreshUserLocation(showFeedback = true)
        } else {
            vm.showToast("Permiso de ubicación denegado")
        }
    }

    val requestLocation: () -> Unit = {
        if (LocationHelper.hasLocationPermission(context)) {
            vm.refreshUserLocation(showFeedback = true)
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                ),
            )
        }
    }

    // Manejo nativo del botón "Atrás" de Android.
    BackHandler(enabled = state.screen != ClientScreen.INICIO) {
        when (state.screen) {
            ClientScreen.DETALLE -> vm.goBackFromDetail()
            ClientScreen.CARRITO -> vm.goBackFromCart()
            else -> vm.navigateToTab(ClientScreen.INICIO)
        }
    }

    // Oculta el toast flotante automáticamente después de 2.4 segundos.
    LaunchedEffect(state.toastMessage) {
        if (state.toastMessage != null) {
            delay(2_400)
            vm.clearToast()
        }
    }

    val activeBottomTab = when (state.screen) {
        ClientScreen.EXPLORAR -> ClientScreen.EXPLORAR
        ClientScreen.FAVORITOS -> ClientScreen.FAVORITOS
        ClientScreen.PEDIDOS, ClientScreen.CARRITO, ClientScreen.EXITO -> ClientScreen.PEDIDOS
        ClientScreen.INICIO -> ClientScreen.INICIO
        ClientScreen.DETALLE -> state.previousTab
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.weight(1f)) {
                when (state.screen) {
                    ClientScreen.INICIO -> HomeScreen(
                        state = state,
                        onSearchChange = vm::setSearchQuery,
                        onCategorySelected = vm::setCategory,
                        onToggleOnlyOpen = vm::toggleOnlyOpen,
                        onClearFilters = vm::clearFilters,
                        onRetry = { vm.loadRestaurants(showSpinner = true) },
                        onOpenRestaurant = vm::openRestaurant,
                        onToggleFavorite = vm::toggleFavorite,
                        onWhatsAppClick = vm::openDirectWhatsAppSheet,
                        onRequestLocation = requestLocation,
                    )

                    ClientScreen.EXPLORAR -> ExploreScreen(
                        state = state,
                        onCategoryClick = { category ->
                            vm.setCategory(category)
                            vm.navigateToTab(ClientScreen.INICIO)
                        },
                        onOpenRestaurant = vm::openRestaurant,
                        onToggleFavorite = vm::toggleFavorite,
                        onWhatsAppClick = vm::openDirectWhatsAppSheet,
                    )

                    ClientScreen.FAVORITOS -> FavoritesScreen(
                        state = state,
                        onExploreClick = { vm.navigateToTab(ClientScreen.INICIO) },
                        onOpenRestaurant = vm::openRestaurant,
                        onToggleFavorite = vm::toggleFavorite,
                        onWhatsAppClick = vm::openDirectWhatsAppSheet,
                    )

                    ClientScreen.PEDIDOS -> OrdersScreen(
                        state = state,
                        onExploreClick = { vm.navigateToTab(ClientScreen.INICIO) },
                        onRepeatRestaurant = vm::openRestaurantById,
                    )

                    ClientScreen.DETALLE -> {
                        val restaurant = state.selectedRestaurant
                        if (restaurant != null) {
                            RestaurantDetailScreen(
                                restaurant = restaurant,
                                isFavorite = restaurant.id in state.favoriteIds,
                                cartRestaurantId = state.cartRestaurantId,
                                cartQuantities = state.cartQuantities,
                                cartTotalCount = state.cartTotalCount,
                                cartTotalPrice = state.cartTotalPrice,
                                onBack = vm::goBackFromDetail,
                                onToggleFavorite = { vm.toggleFavorite(restaurant.id) },
                                onQuantityChange = { item, delta ->
                                    vm.updateItemQuantity(restaurant.id, item, delta)
                                },
                                onOpenCart = vm::openCart,
                            )
                        } else {
                            vm.navigateToTab(ClientScreen.INICIO)
                        }
                    }

                    ClientScreen.CARRITO -> CartScreen(
                        state = state,
                        onBack = vm::goBackFromCart,
                        onBrowseRestaurants = { vm.navigateToTab(ClientScreen.INICIO) },
                        onQuantityChange = vm::updateItemQuantity,
                        onNoteChange = vm::setOrderNote,
                        onCustomerNameChange = vm::setCustomerName,
                        onCustomerWhatsappChange = vm::setCustomerWhatsapp,
                        onFulfillmentChange = vm::setFulfillment,
                        onDeliveryAddressChange = vm::setDeliveryAddress,
                        onSendOrderClick = vm::openOrderPreviewSheet,
                    )

                    ClientScreen.EXITO -> OrderSuccessScreen(
                        restaurantName = state.lastOrderedRestaurantName ?: "el negocio",
                        onViewOrders = { vm.navigateToTab(ClientScreen.PEDIDOS) },
                        onContinueExploring = { vm.navigateToTab(ClientScreen.INICIO) },
                    )
                }
            }

            BottomNavBar(
                activeTab = activeBottomTab,
                ordersCount = state.orders.size,
                onTabSelected = vm::navigateToTab,
            )
        }

        // Toast oscuro tipo pill (igual a .toast del prototipo)
        AnimatedVisibility(
            visible = state.toastMessage != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 86.dp, start = 24.dp, end = 24.dp),
        ) {
            Box(
                modifier = Modifier
                    .shadow(12.dp, CircleShape)
                    .clip(CircleShape)
                    .background(InkDark)
                    .padding(horizontal = 18.dp, vertical = 12.dp),
            ) {
                Text(
                    text = state.toastMessage.orEmpty(),
                    color = CardWhite,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }

    // Hoja inferior: "WhatsApp directo" desde cualquier tarjeta de negocio
    state.directWhatsAppRestaurant?.let { restaurant ->
        val message = FormatUtils.buildDirectMessage(restaurant)
        WhatsAppPreviewSheet(
            title = "WhatsApp directo",
            subtitle = "Sin armar pedido: escribes directo al negocio, como hoy. O arma tu pedido en la app y llega ya ordenado.",
            previewMessage = message,
            primaryButtonText = "Escribir por WhatsApp",
            secondaryButtonText = "Mejor armo mi pedido",
            onPrimaryClick = {
                vm.trackDirectWhatsAppClick(restaurant)
                val opened = FormatUtils.openWhatsApp(context, restaurant.whatsapp, message)
                if (!opened) vm.showToast("No se pudo abrir WhatsApp en este dispositivo")
            },
            onSecondaryClick = {
                vm.closeDirectWhatsAppSheet()
                vm.openRestaurant(restaurant)
            },
            onDismiss = vm::closeDirectWhatsAppSheet,
        )
    }

    // Hoja inferior: "Así llega tu pedido" antes de abrir WhatsApp con el carrito
    if (state.showOrderPreviewSheet) {
        val restaurant = state.cartRestaurant
        if (restaurant != null && state.cartItems.isNotEmpty()) {
            val preview = FormatUtils.buildOrderMessage(
                restaurant = restaurant,
                items = state.cartItems,
                total = state.cartTotalPrice,
                note = state.orderNote,
                customerName = state.customerName,
                fulfillment = state.fulfillment,
                deliveryAddress = state.deliveryAddress,
            )
            WhatsAppPreviewSheet(
                title = "Así llega tu pedido",
                subtitle = "Este mensaje se abre en WhatsApp, listo para enviar. El negocio lo recibe ordenado, con cantidades y total.",
                previewMessage = preview,
                primaryButtonText = if (state.isSendingOrder) "Guardando pedido…" else "Abrir WhatsApp y enviar",
                secondaryButtonText = "Seguir editando",
                onPrimaryClick = {
                    vm.confirmAndBuildOrderWhatsApp { target, msg ->
                        val opened = FormatUtils.openWhatsApp(context, target.whatsapp, msg)
                        if (!opened) vm.showToast("Pedido guardado · No se pudo abrir WhatsApp")
                    }
                },
                onSecondaryClick = vm::closeOrderPreviewSheet,
                onDismiss = vm::closeOrderPreviewSheet,
            )
        }
    }
}
