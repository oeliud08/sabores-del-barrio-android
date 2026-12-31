package com.eliudsystems.saboresdelbarrio.negocios.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.eliudsystems.saboresdelbarrio.negocios.NotificationOpenRequest
import com.eliudsystems.saboresdelbarrio.negocios.ui.screens.AccountScreen
import com.eliudsystems.saboresdelbarrio.negocios.ui.screens.ActivityScreen
import com.eliudsystems.saboresdelbarrio.negocios.ui.screens.DashboardScreen
import com.eliudsystems.saboresdelbarrio.negocios.ui.screens.LoginScreen
import com.eliudsystems.saboresdelbarrio.negocios.ui.screens.MenuScreen
import com.eliudsystems.saboresdelbarrio.negocios.ui.screens.RegisterScreen
import com.eliudsystems.saboresdelbarrio.negocios.ui.screens.SettingsScreen
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.AppBackground
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.BrandGreen2
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.BrandOrange
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.CardWhite
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.InkDark
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.LineSand
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.SubtleInk
import kotlinx.coroutines.delay

@Composable
fun NegociosApp(
    notificationOpenRequest: NotificationOpenRequest? = null,
    onNotificationOpenRequestHandled: () -> Unit = {},
    vm: NegociosViewModel = viewModel(),
) {
    val state by vm.uiState.collectAsState()

    LaunchedEffect(notificationOpenRequest) {
        val request = notificationOpenRequest ?: return@LaunchedEffect
        vm.openOrdersFromNotification(request.orderId)
        onNotificationOpenRequestHandled()
    }

    LaunchedEffect(state.toastMessage) {
        if (state.toastMessage != null) {
            delay(2_600)
            vm.clearToast()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(AppBackground)) {
        if (!state.isLoggedIn) {
            when (state.screen) {
                BizScreen.REGISTRO -> RegisterScreen(
                    state = state,
                    onRegister = vm::register,
                    onGoToLogin = { vm.navigateTo(BizScreen.LOGIN) },
                )
                else -> LoginScreen(
                    state = state,
                    onLogin = vm::login,
                    onResendVerification = vm::resendVerification,
                    onRequestPasswordReset = vm::requestPasswordReset,
                    onGoToRegister = { vm.navigateTo(BizScreen.REGISTRO) },
                )
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                Box(modifier = Modifier.weight(1f)) {
                    when (state.screen) {
                        BizScreen.PANEL -> DashboardScreen(
                            state = state,
                            onToggleOpen = vm::toggleStoreOpen,
                            onRefresh = { vm.loadOwnerData(showToast = true) },
                            onNavigate = vm::navigateTo,
                            onCreateRestaurant = vm::createRestaurant,
                        )
                        BizScreen.MENU -> MenuScreen(
                            state = state,
                            onToggleSoldOut = vm::toggleDishSoldOut,
                            onAddDish = vm::addDish,
                            onUpdateDish = vm::updateDish,
                            onDeleteDish = vm::deleteDish,
                            onUploadDishPhoto = vm::uploadDishPhoto,
                            onDeleteDishPhoto = vm::deleteDishPhoto,
                            onImportMenu = vm::importMenuItems,
                        )
                        BizScreen.PEDIDOS -> ActivityScreen(
                            state = state,
                            onRefresh = { vm.loadOwnerData(showToast = true) },
                            onUpdateOrderStatus = vm::updateOrderStatus,
                        )
                        BizScreen.CUENTA -> AccountScreen(
                            state = state,
                            onSave = vm::updateRestaurant,
                            onUploadPhoto = vm::uploadRestaurantPhoto,
                            onDeletePhoto = vm::deleteRestaurantPhoto,
                            onSetCoverPhoto = vm::setRestaurantCoverPhoto,
                            onLogout = vm::logout,
                        )
                        BizScreen.SETTINGS -> SettingsScreen(

                        )
                        else -> DashboardScreen(
                            state = state,
                            onToggleOpen = vm::toggleStoreOpen,
                            onRefresh = { vm.loadOwnerData(showToast = true) },
                            onNavigate = vm::navigateTo,
                            onCreateRestaurant = vm::createRestaurant,
                        )

                    }
                }

                if (state.restaurant != null) {
                    BizBottomNavBar(
                        active = state.screen,
                        onSelect = vm::navigateTo,
                    )
                }
            }
        }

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
}

@Composable
private fun BizBottomNavBar(active: BizScreen, onSelect: (BizScreen) -> Unit) {
    val tabs = listOf(
        Triple(BizScreen.PANEL, "Panel", Icons.Default.BarChart),
        Triple(BizScreen.MENU, "Menú", Icons.Default.RestaurantMenu),
        Triple(BizScreen.PEDIDOS, "Pedidos", Icons.AutoMirrored.Filled.ReceiptLong),
        Triple(BizScreen.CUENTA, "Mi negocio", Icons.Default.Storefront),
        Triple(BizScreen.SETTINGS, "Settings", Icons.Default.Settings),
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(CardWhite.copy(alpha = 0.97f))
            .navigationBarsPadding(),
    ) {
        HorizontalDivider(color = LineSand, thickness = 1.dp)
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            tabs.forEach { (tab, label, icon) ->
                val selected = active == tab
                val color = if (selected) BrandGreen2 else SubtleInk
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onSelect(tab) }
                        .padding(bottom = 8.dp),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    if (selected) {
                        Box(
                            modifier = Modifier
                                .width(34.dp)
                                .height(3.5.dp)
                                .clip(RoundedCornerShape(bottomStart = 99.dp, bottomEnd = 99.dp))
                                .background(BrandOrange),
                        )
                    }
                    Column(
                        modifier = Modifier.padding(top = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Icon(icon, contentDescription = label, tint = color, modifier = Modifier.size(23.dp))
                        Text(label, color = color, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }
            }
        }
    }
}
