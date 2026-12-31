package com.eliudsystems.saboresdelbarrio.negocios.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import android.net.Uri
import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.core.content.ContextCompat
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.coroutines.resume
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import coil.compose.AsyncImage
import com.eliudsystems.saboresdelbarrio.negocios.R
import com.eliudsystems.saboresdelbarrio.negocios.data.OwnerOrder
import com.eliudsystems.saboresdelbarrio.negocios.ui.NegociosIcons
import com.eliudsystems.saboresdelbarrio.negocios.ui.NegociosUiState
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.AppBackground
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.BrandGreen2
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.BrandOrange
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.CardWhite
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.DangerRed
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.InkDark
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.LineSand
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.MutedInk
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.SoftGreen
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.SoftSand
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.WhatsAppDark

// N5 · Pedidos reales + actividad de WhatsApp.
// El pedido se guarda en Django y también se abre en WhatsApp.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivityScreen(
    state: NegociosUiState,
    onRefresh: () -> Unit,
    onUpdateOrderStatus: (Int, String, (OwnerOrder) -> Unit) -> Unit,
) {
    val stats = state.stats
    val activeOrders = state.orders.filter {
        it.status in setOf("new", "preparing", "ready")
    }
    val finishedOrders = state.orders.filter {
        it.status in setOf("delivered", "cancelled")
    }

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
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Pedidos", color = InkDark, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold)
            Text(
                "Llegan aquí y también a tu WhatsApp. Sin comisiones.",
                color = MutedInk,
                fontSize = 13.5.sp,
                lineHeight = 20.sp,
            )

            if (activeOrders.isEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(19.dp),
                    color = CardWhite,
                    border = BorderStroke(1.dp, LineSand),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Text(
                            "Sin pedidos activos",
                            color = InkDark,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            "Cuando un vecino arme un pedido, aparecerá aquí para aceptarlo y prepararlo.",
                            color = MutedInk,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                        )
                    }
                }
            } else {
                activeOrders.forEach { order ->
                    OrderCard(
                        order = order,
                        isUpdating = state.updatingOrderId == order.id,
                        isHighlighted = state.highlightedOrderId == order.id,
                        onUpdateOrderStatus = onUpdateOrderStatus,
                    )
                }
            }

            if (finishedOrders.isNotEmpty()) {
                Text(
                    "Historial reciente",
                    color = InkDark,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
                finishedOrders.take(10).forEach { order ->
                    OrderCard(
                        order = order,
                        isUpdating = state.updatingOrderId == order.id,
                        isHighlighted = state.highlightedOrderId == order.id,
                        onUpdateOrderStatus = onUpdateOrderStatus,
                    )
                }
            }

            Text(
                "Actividad de los últimos ${stats.days} días",
                color = InkDark,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
            )
            ActivityRowCard(
                emoji = "🧾",
                title = "Pedidos armados enviados",
                value = stats.orderIntents.toString(),
                description = "Clientes que seleccionaron platillos y abrieron tu WhatsApp con el pedido listo.",
            )
            ActivityRowCard(
                emoji = "💬",
                title = "Clics directos a WhatsApp",
                value = stats.whatsappClicks.toString(),
                description = "Total de toques a tus botones de WhatsApp desde el catálogo.",
            )
            ActivityRowCard(
                emoji = "👀",
                title = "Vistas de tu menú",
                value = stats.detailViews.toString(),
                description = "Vecinos que entraron a revisar tus precios, horario y platillos.",
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(19.dp),
                color = SoftGreen,
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        imageVector = NegociosIcons.WhatsApp,
                        contentDescription = null,
                        tint = WhatsAppDark,
                        modifier = Modifier.size(28.dp),
                    )
                    Column {
                        Text(
                            "Sin comisiones ni intermediarios",
                            color = InkDark,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            "El pago sigue siendo directo con tu negocio. Sabores no cobra por pedido.",
                            color = MutedInk,
                            fontSize = 12.5.sp,
                            lineHeight = 18.sp,
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = onRefresh,
                shape = RoundedCornerShape(15.dp),
                border = BorderStroke(1.5.dp, LineSand),
                contentPadding = PaddingValues(vertical = 14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Actualizar pedidos", color = InkDark, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

private fun openCustomerWhatsApp(
    context: Context,
    order: OwnerOrder,
    message: String,
) {
    val digits = order.customerWhatsapp.filter { it.isDigit() }
    val phone = if (digits.length == 10) "52$digits" else digits
    context.startActivity(
        Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://wa.me/$phone?text=${Uri.encode(message)}"),
        ),
    )
}

private fun formatOrderDateTime(raw: String): String {
    return runCatching {
        OffsetDateTime.parse(raw)
            .atZoneSameInstant(ZoneId.systemDefault())
            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
    }.getOrDefault(raw.replace("T", " ").take(16))
}

@Composable
private fun OrderCard(
    order: OwnerOrder,
    isUpdating: Boolean,
    isHighlighted: Boolean = false,
    onUpdateOrderStatus: (Int, String, (OwnerOrder) -> Unit) -> Unit,
) {
    val nextStatus = when (order.status) {
        "new" -> "preparing" to "Aceptar pedido"
        "preparing" -> "ready" to "Marcar listo"
        "ready" -> "delivered" to "Marcar entregado"
        else -> null
    }
    val statusColor = when (order.status) {
        "new" -> BrandOrange
        "preparing" -> Color(0xFFB77900)
        "ready", "delivered" -> BrandGreen2
        else -> DangerRed
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(19.dp),
        color = if (isHighlighted) Color(0xFFFFF1E6) else CardWhite,
        border = BorderStroke(
            when {
                isHighlighted -> 3.dp
                order.status == "new" -> 2.dp
                else -> 1.dp
            },
            if (isHighlighted || order.status == "new") BrandOrange else LineSand,
        ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    if (isHighlighted) {
                        Text(
                            "PEDIDO DE LA NOTIFICACIÓN",
                            color = BrandOrange,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                    Text(
                        "PEDIDO #${order.id}",
                        color = BrandOrange,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        order.customerName.ifBlank { "Cliente de Sabores" },
                        color = InkDark,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
                Text(
                    formatOrderDateTime(order.createdAt),
                    color = MutedInk,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                )
            }

            order.items.forEach { item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        "${item.quantity} × ${item.name}",
                        color = InkDark,
                        fontSize = 13.5.sp,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        "$${"%.2f".format(Locale.US, item.lineTotal)}",
                        color = MutedInk,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            if (order.customerWhatsapp.isNotBlank()) {
                Text(
                    "WhatsApp: ${order.customerWhatsapp}",
                    color = MutedInk,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Text(
                if (order.fulfillment == "delivery") {
                    "Entrega a domicilio: ${order.deliveryAddress}"
                } else {
                    "Recoger en tienda"
                },
                color = MutedInk,
                fontSize = 12.5.sp,
                lineHeight = 18.sp,
            )
            if (order.note.isNotBlank()) {
                Text(
                    "Nota: ${order.note}",
                    color = MutedInk,
                    fontSize = 12.5.sp,
                    lineHeight = 18.sp,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    order.statusLabel,
                    color = statusColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .background(statusColor.copy(alpha = 0.12f))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                )
                Text(
                    "$${"%.2f".format(Locale.US, order.total)}",
                    color = BrandGreen2,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
            }

            if (order.customerWhatsapp.isNotBlank() && order.status !in setOf("delivered", "cancelled")) {
                val context = LocalContext.current
                OutlinedButton(
                    onClick = {
                        openCustomerWhatsApp(
                            context,
                            order,
                            "Hola ${order.customerName}, soy de tu pedido Sabores #${order.id}.",
                        )
                    },
                    shape = RoundedCornerShape(13.dp),
                    border = BorderStroke(1.dp, WhatsAppDark),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        "WhatsApp del cliente",
                        color = WhatsAppDark,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }

            if (nextStatus != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                ) {
                    val context = LocalContext.current
                    Button(
                        onClick = {
                            onUpdateOrderStatus(order.id, nextStatus.first) { updated ->
                                val message = when (updated.status) {
                                    "preparing" ->
                                        "Hola ${updated.customerName}, tu pedido Sabores #${updated.id} fue aceptado y ya lo estamos preparando."
                                    "ready" ->
                                        "Hola ${updated.customerName}, tu pedido Sabores #${updated.id} está listo."
                                    "delivered" ->
                                        "Hola ${updated.customerName}, tu pedido Sabores #${updated.id} fue entregado. Gracias por tu preferencia."
                                    else -> null
                                }
                                if (message != null && updated.customerWhatsapp.isNotBlank()) {
                                    openCustomerWhatsApp(context, updated, message)
                                }
                            }
                        },
                        enabled = !isUpdating,
                        shape = RoundedCornerShape(13.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (order.status == "new") WhatsAppDark else BrandOrange,
                            contentColor = CardWhite,
                        ),
                        modifier = Modifier.weight(1.4f),
                    ) {
                        Text(
                            if (isUpdating) "Guardando…" else nextStatus.second,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                    OutlinedButton(
                        onClick = { onUpdateOrderStatus(order.id, "cancelled") {} },
                        enabled = !isUpdating,
                        shape = RoundedCornerShape(13.dp),
                        border = BorderStroke(1.dp, LineSand),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Cancelar", color = DangerRed, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun ActivityRowCard(
    emoji: String,
    title: String,
    value: String,
    description: String,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(19.dp),
        color = CardWhite,
        border = BorderStroke(1.dp, LineSand),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(SoftSand),
                contentAlignment = Alignment.Center,
            ) {
                Text(emoji, fontSize = 24.sp)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = InkDark, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                Text(description, color = MutedInk, fontSize = 12.sp, lineHeight = 17.sp)
            }
            Text(value, color = BrandGreen2, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}

// N6 · Mi negocio (editar ficha del restaurante y cerrar sesión)
@Composable
fun AccountScreen(
    state: NegociosUiState,
    onSave: (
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
    ) -> Unit,
    onUploadPhoto: (Uri) -> Unit,
    onDeletePhoto: (Int) -> Unit,
    onSetCoverPhoto: (Int) -> Unit,
    onLogout: () -> Unit,
) {
    val restaurant = state.restaurant
    var name by remember(restaurant?.id) { mutableStateOf(restaurant?.name.orEmpty()) }
    var description by remember(restaurant?.id) { mutableStateOf(restaurant?.description.orEmpty()) }
    var category by remember(restaurant?.id) { mutableStateOf(restaurant?.category.orEmpty()) }
    var address by remember(restaurant?.id) { mutableStateOf(restaurant?.address.orEmpty()) }
    var latitude by remember(restaurant?.id) { mutableStateOf(restaurant?.latitude) }
    var longitude by remember(restaurant?.id) { mutableStateOf(restaurant?.longitude) }
    var locationLabel by remember(restaurant?.id) { mutableStateOf(restaurant?.locationLabel.orEmpty()) }
    var locationStatus by remember(restaurant?.id) { mutableStateOf("") }
    var isGettingLocation by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    fun getLocation() {
        if (restaurant?.isOpen == true) {
            locationStatus = "Cierra tu tienda para cambiar la ubicación."
            return
        }
        scope.launch {
            isGettingLocation = true
            locationStatus = "Obteniendo ubicación…"
            val result = getBusinessLocation(context)
            isGettingLocation = false
            if (result == null) {
                locationStatus = "No se pudo obtener. Activa el GPS e inténtalo otra vez."
            } else {
                latitude = result.latitude
                longitude = result.longitude
                if (result.address.isNotBlank()) address = result.address
                if (result.label.isNotBlank()) locationLabel = result.label
                locationStatus = "Ubicación obtenida. Pulsa Guardar cambios."
            }
        }
    }
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { permissions ->
        if (permissions.values.any { it }) {
            getLocation()
        } else {
            locationStatus = "Permiso de ubicación denegado."
        }
    }
    var whatsapp by remember(restaurant?.id) { mutableStateOf(restaurant?.whatsapp.orEmpty()) }
    var opensAt by remember(restaurant?.id) {
        mutableStateOf(
            restaurant?.opensAt?.take(5).orEmpty()
        )
    }
    var closesAt by remember(restaurant?.id) {
        mutableStateOf(
            restaurant?.closesAt?.take(5).orEmpty()
        )
    }
    var days by remember(restaurant?.id) { mutableStateOf(restaurant?.days.orEmpty()) }
    var deliveryInfo by remember(restaurant?.id) { mutableStateOf(normalizeBizDelivery(restaurant?.deliveryInfo.orEmpty())) }
    var paymentMethods by remember(restaurant?.id) { mutableStateOf(restaurant?.paymentMethods.orEmpty()) }
    var pendingPhotoUri by remember(restaurant?.id) { mutableStateOf<Uri?>(null) }
    var pendingCoverPhotoId by remember { mutableStateOf<Int?>(null) }
    var pendingDeletePhotoId by remember { mutableStateOf<Int?>(null) }
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) pendingPhotoUri = uri
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Mi negocio", color = InkDark, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold)
        Text(
            "Así apareces en la app Cliente. Edita lo que necesites.",
            color = MutedInk,
            fontSize = 13.5.sp,
        )

        if (restaurant != null) {
            Text(
                "Fotos del negocio (${restaurant.photoFiles.size}/3)",
                color = InkDark,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
            )
            Text(
                "Toca una foto para hacerla portada. Toca el bote para eliminarla.",
                color = MutedInk,
                fontSize = 12.5.sp,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                restaurant.photoFiles.sortedBy { it.position }.forEachIndexed { index, photo ->
                    Box(
                        modifier = Modifier
                            .width(132.dp)
                            .height(96.dp),
                    ) {
                        AsyncImage(
                            model = photo.imageUrl,
                            contentDescription = "Foto ${index + 1} de ${restaurant.name}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(16.dp))
                                .background(SoftSand)
                                .clickable(enabled = index > 0 && !state.isPhotoBusy) {
                                    pendingCoverPhotoId = photo.id
                                },
                        )
                        if (index == 0) {
                            Text(
                                "PORTADA",
                                color = CardWhite,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(7.dp)
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(BrandGreen2)
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(6.dp)
                                .size(34.dp)
                                .clip(RoundedCornerShape(99.dp))
                                .background(CardWhite.copy(alpha = 0.94f))
                                .clickable(enabled = !state.isPhotoBusy) {
                                    pendingDeletePhotoId = photo.id
                                },
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_delete),
                                contentDescription = "Eliminar foto",
                                tint = DangerRed,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
                if (restaurant.photoFiles.size < 3) {
                    OutlinedButton(
                        onClick = {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                            )
                        },
                        enabled = !state.isPhotoBusy,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.5.dp, BrandGreen2),
                        modifier = Modifier
                            .width(132.dp)
                            .height(96.dp),
                    ) {
                        if (state.isPhotoBusy) {
                            CircularProgressIndicator(
                                color = BrandGreen2,
                                modifier = Modifier.size(24.dp),
                            )
                        } else {
                            Text(
                                "+ Elegir foto",
                                color = BrandGreen2,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }

            if (pendingCoverPhotoId != null) {
                AlertDialog(
                    onDismissRequest = { pendingCoverPhotoId = null },
                    title = { Text("¿Hacer esta foto portada?") },
                    text = {
                        Text("Esta foto se mostrará primero en la app Cliente.")
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                pendingCoverPhotoId?.let(onSetCoverPhoto)
                                pendingCoverPhotoId = null
                            },
                        ) {
                            Text("Sí, hacer portada")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { pendingCoverPhotoId = null }) {
                            Text("Cancelar")
                        }
                    },
                )
            }
            if (pendingDeletePhotoId != null) {
                AlertDialog(
                    onDismissRequest = { pendingDeletePhotoId = null },
                    title = { Text("¿Eliminar esta foto?") },
                    text = {
                        Text("La foto se borrará de tu negocio. Esta acción no se puede deshacer.")
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                pendingDeletePhotoId?.let(onDeletePhoto)
                                pendingDeletePhotoId = null
                            },
                        ) {
                            Text("Sí, eliminar", color = DangerRed)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { pendingDeletePhotoId = null }) {
                            Text("Cancelar")
                        }
                    },
                )
            }
            if (pendingPhotoUri != null) {
                Text(
                    "Vista previa",
                    color = InkDark,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
                AsyncImage(
                    model = pendingPhotoUri,
                    contentDescription = "Vista previa de la foto seleccionada",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(SoftSand),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Button(
                        onClick = {
                            pendingPhotoUri?.let(onUploadPhoto)
                            pendingPhotoUri = null
                        },
                        enabled = !state.isPhotoBusy,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandGreen2),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Subir esta foto", fontWeight = FontWeight.ExtraBold)
                    }
                    OutlinedButton(
                        onClick = { pendingPhotoUri = null },
                        enabled = !state.isPhotoBusy,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, LineSand),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Cancelar", color = InkDark, fontWeight = FontWeight.Bold)
                    }
                }
            }
            if (state.isPhotoBusy) {
                Text(
                    "Procesando foto…",
                    color = MutedInk,
                    fontSize = 12.5.sp,
                )
            }
        }

        if (restaurant != null) {
            BizInputField("Nombre del negocio", name, "Nombre", onValueChange = { name = it })
            BizInputField(
                "Categoría",
                category,
                "Tacos, Antojitos…",
                onValueChange = { category = it })
            BizInputField(
                "Descripción",
                description,
                "Describe tu menú",
                singleLine = false,
                onValueChange = { description = it })
            BizInputField("Dirección", address, "Calle y colonia", onValueChange = { address = it })
            OutlinedButton(
                onClick = {
                    if (hasLocationPermission(context)) {
                        getLocation()
                    } else {
                        locationPermissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION,
                            ),
                        )
                    }
                },
                enabled = !isGettingLocation && !state.isBusy,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.5.dp, BrandGreen2),
                contentPadding = PaddingValues(vertical = 13.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (isGettingLocation) {
                    CircularProgressIndicator(color = BrandGreen2, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                }
                Text(
                    if (isGettingLocation) "Obteniendo ubicación…" else "◎ Obtener mi ubicación",
                    color = BrandGreen2,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
            if (locationStatus.isNotBlank()) {
                Text(locationStatus, color = MutedInk, fontSize = 12.5.sp)
            }
            if (latitude != null && longitude != null) {
                Text(
                    "GPS seleccionado: ${"%.6f".format(Locale.US, latitude)}, ${"%.6f".format(Locale.US, longitude)}",
                    color = MutedInk,
                    fontSize = 12.sp,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BizTimeField(
                    label = "Abre",
                    value = opensAt,
                    onValueChange = { opensAt = it },
                    modifier = Modifier.weight(1f),
                )
                BizTimeField(
                    label = "Cierra",
                    value = closesAt,
                    onValueChange = { closesAt = it },
                    modifier = Modifier.weight(1f),
                )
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
            BizInputField(
                "WhatsApp de pedidos",
                whatsapp,
                "55 1234 5678",
                keyboardType = KeyboardType.Phone,
                onValueChange = { whatsapp = it })

            Spacer(Modifier.height(4.dp))
            Button(
                onClick = { onSave(name, description, category, address, latitude, longitude, locationLabel, whatsapp, opensAt, closesAt, days, deliveryInfo, paymentMethods) },
                enabled = !state.isBusy && days.isNotBlank() && deliveryInfo.isNotBlank() && paymentMethods.isNotBlank(),
                shape = RoundedCornerShape(15.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandGreen2),
                contentPadding = PaddingValues(vertical = 16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Guardar cambios", fontSize = 15.5.sp, fontWeight = FontWeight.ExtraBold)
            }
        }

        OutlinedButton(
            onClick = onLogout,
            shape = RoundedCornerShape(15.dp),
            border = BorderStroke(1.5.dp, LineSand),
            contentPadding = PaddingValues(vertical = 14.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                "Cerrar sesión",
                color = DangerRed,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }

        Text(
            text = "Sesión iniciada como ${state.username}",
            color = MutedInk,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

private data class BusinessLocation(
    val latitude: Double,
    val longitude: Double,
    val address: String,
    val label: String,
)

private fun hasLocationPermission(context: Context): Boolean {
    val fine = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_FINE_LOCATION,
    ) == PackageManager.PERMISSION_GRANTED
    val coarse = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_COARSE_LOCATION,
    ) == PackageManager.PERMISSION_GRANTED
    return fine || coarse
}

@SuppressLint("MissingPermission")
private suspend fun getBusinessLocation(context: Context): BusinessLocation? {
    if (!hasLocationPermission(context)) return null
    val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        ?: return null
    val location = currentLocation(manager) ?: lastKnownLocation(manager) ?: return null
    val geoAddress = reverseGeocode(context, location.latitude, location.longitude)
    val street = listOfNotNull(
        geoAddress?.thoroughfare,
        geoAddress?.subThoroughfare,
    ).joinToString(" ").trim()
    val zone = geoAddress?.subLocality ?: geoAddress?.locality
    val city = geoAddress?.locality ?: geoAddress?.adminArea
    val fullAddress = listOf(street, zone, city)
        .filter { !it.isNullOrBlank() }
        .distinct()
        .joinToString(", ")
    val label = when {
        !zone.isNullOrBlank() && !city.isNullOrBlank() && zone != city -> "$zone, $city"
        !zone.isNullOrBlank() -> zone
        !city.isNullOrBlank() -> city
        else -> ""
    }
    return BusinessLocation(
        latitude = location.latitude,
        longitude = location.longitude,
        address = fullAddress,
        label = label,
    )
}

@SuppressLint("MissingPermission")
private suspend fun currentLocation(manager: LocationManager): Location? =
    suspendCancellableCoroutine { cont ->
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            cont.resume(null)
            return@suspendCancellableCoroutine
        }
        val provider = when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                manager.isProviderEnabled(LocationManager.FUSED_PROVIDER) ->
                LocationManager.FUSED_PROVIDER
            manager.isProviderEnabled(LocationManager.GPS_PROVIDER) ->
                LocationManager.GPS_PROVIDER
            manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) ->
                LocationManager.NETWORK_PROVIDER
            else -> null
        }
        if (provider == null) {
            cont.resume(null)
            return@suspendCancellableCoroutine
        }
        runCatching {
            manager.getCurrentLocation(
                provider,
                null,
                { command -> command.run() },
            ) { location ->
                if (cont.isActive) cont.resume(location)
            }
        }.onFailure {
            if (cont.isActive) cont.resume(null)
        }
    }

@SuppressLint("MissingPermission")
private fun lastKnownLocation(manager: LocationManager): Location? {
    val providers = listOf(
        LocationManager.FUSED_PROVIDER,
        LocationManager.GPS_PROVIDER,
        LocationManager.NETWORK_PROVIDER,
        LocationManager.PASSIVE_PROVIDER,
    )
    return providers
        .mapNotNull { provider ->
            runCatching { manager.getLastKnownLocation(provider) }.getOrNull()
        }
        .minByOrNull { it.accuracy }
}

@Suppress("DEPRECATION")
private suspend fun reverseGeocode(
    context: Context,
    latitude: Double,
    longitude: Double,
): android.location.Address? {
    val locale = Locale.Builder().setLanguage("es").setRegion("MX").build()
    val geocoder = Geocoder(context, locale)
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        suspendCancellableCoroutine { cont ->
            runCatching {
                geocoder.getFromLocation(latitude, longitude, 1) { addresses ->
                    if (cont.isActive) cont.resume(addresses.firstOrNull())
                }
            }.onFailure {
                if (cont.isActive) cont.resume(null)
            }
        }
    } else {
        withContext(Dispatchers.IO) {
            runCatching {
                geocoder.getFromLocation(latitude, longitude, 1)?.firstOrNull()
            }.getOrNull()
        }
    }
}
