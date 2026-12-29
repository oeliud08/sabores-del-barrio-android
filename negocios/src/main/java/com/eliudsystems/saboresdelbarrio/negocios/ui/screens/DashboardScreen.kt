package com.eliudsystems.saboresdelbarrio.negocios.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eliudsystems.saboresdelbarrio.negocios.ui.BizScreen
import com.eliudsystems.saboresdelbarrio.negocios.ui.NegociosIcons
import com.eliudsystems.saboresdelbarrio.negocios.ui.NegociosUiState
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.AppBackground
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.BrandGreen
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.BrandOrange
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.CardWhite
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.InkDark
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.LineSand
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.MintText
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.MutedInk
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.SoftAmberBg
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.SoftAmberInk
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.SoftBlueBg
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.SoftBlueInk
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.SoftGreen
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.SoftOrangeBg
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.SoftOrangeInk
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.WhatsAppDark
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.WhatsAppGreen

// N3 · Panel principal del dueño (interruptor abierto/cerrado, métricas reales y accesos rápidos).
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    state: NegociosUiState,
    onToggleOpen: (Boolean) -> Unit,
    onRefresh: () -> Unit,
    onNavigate: (BizScreen) -> Unit,
    onCreateRestaurant: (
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
    ) -> Unit,
) {
    if (state.isLoadingData && state.restaurant == null) {
        Box(
            modifier = Modifier.fillMaxSize().background(AppBackground),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator(color = BrandOrange)
        }
        return
    }

    if (state.needsRestaurantSetup || state.restaurant == null) {
        CreateRestaurantSetupScreen(
            isBusy = state.isBusy,
            onCreate = onCreateRestaurant,
        )
        return
    }

    val restaurant = state.restaurant
    val stats = state.stats

    PullToRefreshBox(
        isRefreshing = state.isLoadingData,
        onRefresh = onRefresh,
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
        // Encabezado verde
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 26.dp, bottomEnd = 26.dp))
                .background(BrandGreen)
                .statusBarsPadding()
                .padding(horizontal = 18.dp)
                .padding(top = 14.dp, bottom = 32.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Hola de nuevo 👋",
                        color = MintText,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = restaurant.name,
                        color = CardWhite,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.ExtraBold,
                        lineHeight = 29.sp,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = listOf(restaurant.locationLabel, restaurant.category)
                            .filter { it.isNotBlank() }
                            .joinToString(" · "),
                        color = MintText,
                        fontSize = 12.5.sp,
                    )
                }
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.14f))
                        .clickable(onClick = onRefresh),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = NegociosIcons.Refresh,
                        contentDescription = "Actualizar panel",
                        tint = CardWhite,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }

        // Interruptor flotante "Tienda abierta / cerrada"
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = (-16).dp)
                .padding(horizontal = 18.dp)
                .shadow(8.dp, RoundedCornerShape(18.dp), ambientColor = Color(0x183C2D14)),
            shape = RoundedCornerShape(18.dp),
            color = CardWhite,
            border = BorderStroke(1.dp, LineSand),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = if (restaurant.isOpen) "Tienda abierta" else "Tienda cerrada",
                        color = InkDark,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = if (restaurant.isOpen) "Los vecinos te ven y pueden pedir"
                        else "Apareces como cerrado en la app Cliente",
                        color = MutedInk,
                        fontSize = 12.5.sp,
                    )
                }
                Switch(
                    checked = restaurant.isOpen,
                    onCheckedChange = onToggleOpen,
                    colors = SwitchDefaults.colors(
                        checkedTrackColor = WhatsAppGreen,
                        checkedThumbColor = CardWhite,
                        uncheckedTrackColor = Color(0xFFCFD6CF),
                        uncheckedThumbColor = CardWhite,
                    ),
                )
            }
        }

        // 3 métricas reales (últimos 7 días de Django)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            StatCard(
                label = "Vistas (${stats.days} días)",
                value = stats.detailViews.toString(),
                caption = "Fichas abiertas",
                modifier = Modifier.weight(1f),
            )
            StatCard(
                label = "Pedidos armados",
                value = stats.orderIntents.toString(),
                caption = "Vía WhatsApp",
                modifier = Modifier.weight(1f),
            )
            StatCard(
                label = "Clics WhatsApp",
                value = stats.whatsappClicks.toString(),
                caption = "Contactos",
                modifier = Modifier.weight(1f),
            )
        }

        // Platillo más pedido (si hay datos reales)
        Spacer(Modifier.height(14.dp))
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
            shape = RoundedCornerShape(19.dp),
            color = CardWhite,
            border = BorderStroke(1.dp, LineSand),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Platillo estrella (${stats.days} días)",
                    color = InkDark,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
                Spacer(Modifier.height(6.dp))
                val top = stats.topDish
                if (top != null) {
                    Text(
                        text = "${top.name} · ${top.quantity} pedidos",
                        color = WhatsAppDark,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = "Es el platillo que más arman tus vecinos antes de enviarte WhatsApp.",
                        color = MutedInk,
                        fontSize = 12.5.sp,
                    )
                } else {
                    Text(
                        text = "Aún no hay pedidos armados en los últimos ${stats.days} días.",
                        color = MutedInk,
                        fontSize = 13.sp,
                    )
                }
            }
        }

        // Accesos rápidos (.quick del prototipo)
        Text(
            text = "Accesos rápidos",
            color = InkDark,
            fontSize = 19.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
        )

        val soldOutCount = restaurant.menuItems.count { it.isSoldOut }
        Column(
            modifier = Modifier.padding(horizontal = 18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickActionTile(
                    icon = NegociosIcons.MenuList,
                    iconBg = SoftOrangeBg,
                    iconTint = SoftOrangeInk,
                    title = "Mi menú",
                    subtitle = "${restaurant.menuItems.size} platillos" +
                        if (soldOutCount > 0) " · $soldOutCount agotado(s)" else "",
                    onClick = { onNavigate(BizScreen.MENU) },
                    modifier = Modifier.weight(1f),
                )
                QuickActionTile(
                    icon = NegociosIcons.Receipt,
                    iconBg = SoftGreen,
                    iconTint = WhatsAppDark,
                    title = "Pedidos",
                    subtitle = "${stats.orderIntents} armados (${stats.days}d)",
                    onClick = { onNavigate(BizScreen.PEDIDOS) },
                    modifier = Modifier.weight(1f),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickActionTile(
                    icon = NegociosIcons.Store,
                    iconBg = SoftBlueBg,
                    iconTint = SoftBlueInk,
                    title = "Mi negocio",
                    subtitle = "Horario, envío y datos",
                    onClick = { onNavigate(BizScreen.CUENTA) },
                    modifier = Modifier.weight(1f),
                )
                QuickActionTile(
                    icon = NegociosIcons.Refresh,
                    iconBg = SoftAmberBg,
                    iconTint = SoftAmberInk,
                    title = "Actualizar",
                    subtitle = "Sincronizar con servidor",
                    onClick = onRefresh,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}
}

@Composable
private fun CreateRestaurantSetupScreen(
    isBusy: Boolean,
    onCreate: (String, String, String, String, String, String, String, String, String, String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Tacos") }
    var description by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var whatsapp by remember { mutableStateOf("") }
    var opensAt by remember { mutableStateOf("17:00") }
    var closesAt by remember { mutableStateOf("23:00") }
    var days by remember { mutableStateOf("Vie, Sáb, Dom") }
    var deliveryInfo by remember { mutableStateOf("Gratis en la colonia") }
    var paymentMethods by remember { mutableStateOf("Efectivo, Transferencia") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Da de alta tu negocio", color = InkDark, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
        Text(
            "Solo falta llenar la ficha de tu negocio para que tus vecinos empiecen a verte.",
            color = MutedInk,
            fontSize = 13.5.sp,
        )
        BizInputField("Nombre del negocio *", name, "Ej. Tacos El Güero", onValueChange = { name = it })
        BizInputField("Categoría *", category, "Ej. Tacos, Antojitos, Alitas", onValueChange = { category = it })
        BizInputField("Descripción", description, "Qué vendes y qué te hace especial", onValueChange = { description = it })
        BizInputField("Dirección *", address, "Calle, colonia, municipio", onValueChange = { address = it })
        BizInputField("WhatsApp de pedidos *", whatsapp, "55 1234 5678", keyboardType = KeyboardType.Phone, onValueChange = { whatsapp = it })
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            BizTimeField("Abre", opensAt, onValueChange = { opensAt = it }, modifier = Modifier.weight(1f))
            BizTimeField("Cierra", closesAt, onValueChange = { closesAt = it }, modifier = Modifier.weight(1f))
        }
        BizOptionSelector(
            label = "Días abiertos",
            options = BizDayOptions,
            value = days,
            onValueChange = { days = it },
        )
        BizOptionSelector(
            label = "Entrega",
            options = BizDeliveryOptions,
            value = deliveryInfo,
            onValueChange = { deliveryInfo = it },
        )
        BizOptionSelector(
            label = "Métodos de pago",
            options = BizPaymentOptions,
            value = paymentMethods,
            onValueChange = { paymentMethods = it },
        )
        Spacer(Modifier.height(6.dp))
        Button(
            onClick = { onCreate(name, description, category, address, whatsapp, opensAt, closesAt, days, deliveryInfo, paymentMethods) },
            enabled = !isBusy && days.isNotBlank() && deliveryInfo.isNotBlank() && paymentMethods.isNotBlank(),
            shape = RoundedCornerShape(15.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
            contentPadding = PaddingValues(vertical = 16.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Publicar mi negocio", fontSize = 15.5.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, caption: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(17.dp),
        color = CardWhite,
        border = BorderStroke(1.dp, LineSand),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, color = MutedInk, fontSize = 11.sp, fontWeight = FontWeight.Bold, lineHeight = 14.sp)
            Text(value, color = InkDark, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
            Text(caption, color = WhatsAppDark, fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
private fun QuickActionTile(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.clip(RoundedCornerShape(17.dp)).clickable(onClick = onClick),
        shape = RoundedCornerShape(17.dp),
        color = CardWhite,
        border = BorderStroke(1.dp, LineSand),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Box(
                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(iconBg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.height(9.dp))
            Text(title, color = InkDark, fontSize = 14.5.sp, fontWeight = FontWeight.ExtraBold)
            Text(subtitle, color = MutedInk, fontSize = 12.sp, lineHeight = 16.sp)
        }
    }
}
