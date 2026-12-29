package com.eliudsystems.saboresdelbarrio.negocios.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import coil.compose.AsyncImage
import com.eliudsystems.saboresdelbarrio.negocios.ui.NegociosIcons
import com.eliudsystems.saboresdelbarrio.negocios.ui.NegociosUiState
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.AppBackground
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.BrandGreen2
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.CardWhite
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.DangerRed
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.InkDark
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.LineSand
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.MutedInk
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.SoftGreen
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.SoftSand
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.WhatsAppDark

// N5 · Pedidos / Actividad real de WhatsApp (datos reales de /api/restaurants/my/stats/).
// Sin datos falsos: el backend guarda contadores anónimos porque la venta se cierra en WhatsApp.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivityScreen(
    state: NegociosUiState,
    onRefresh: () -> Unit,
) {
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
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Pedidos", color = InkDark, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold)
            Text(
                "Los pedidos llegan directo a tu WhatsApp. Aquí ves la actividad real de los últimos ${stats.days} días.",
                color = MutedInk,
                fontSize = 13.5.sp,
                lineHeight = 20.sp,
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
                            "Sabores del Barrio no almacena datos personales de tus clientes ni cobra por pedido.",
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
                Text("Actualizar contadores", color = InkDark, fontWeight = FontWeight.ExtraBold)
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
    var deliveryInfo by remember(restaurant?.id) { mutableStateOf(restaurant?.deliveryInfo.orEmpty()) }
    var paymentMethods by remember(restaurant?.id) { mutableStateOf(restaurant?.paymentMethods.orEmpty()) }
    var pendingPhotoUri by remember(restaurant?.id) { mutableStateOf<Uri?>(null) }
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
                "Toca Portada en la foto que quieras mostrar primero.",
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
                    Column(
                        modifier = Modifier.width(132.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Box {
                            AsyncImage(
                                model = photo.imageUrl,
                                contentDescription = "Foto ${index + 1} de ${restaurant.name}",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .width(132.dp)
                                    .height(96.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(SoftSand),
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
                        }
                        if (index > 0) {
                            TextButton(
                                onClick = { onSetCoverPhoto(photo.id) },
                                enabled = !state.isPhotoBusy,
                                contentPadding = PaddingValues(0.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(36.dp),
                                ) {
                                Text(
                                    "★ Portada",
                                    color = BrandGreen2,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    )
                            }
                        } else {
                            Spacer(Modifier.height(36.dp))
                        }
                        TextButton(
                            onClick = { onDeletePhoto(photo.id) },
                            enabled = !state.isPhotoBusy,
                            contentPadding = PaddingValues(0.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(36.dp)
                        ) {
                            Text(
                                "Eliminar",
                                color = DangerRed,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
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
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BizInputField(
                    "Abre (HH:MM)",
                    opensAt,
                    "17:00",
                    onValueChange = { opensAt = it },
                    modifier = Modifier.weight(1f)
                )
                BizInputField(
                    "Cierra (HH:MM)",
                    closesAt,
                    "23:00",
                    onValueChange = { closesAt = it },
                    modifier = Modifier.weight(1f)
                )
            }
            BizInputField("Días", days, "Vie, Sáb, Dom", onValueChange = { days = it })
            BizInputField(
                "Entrega",
                deliveryInfo,
                "Envío gratis en colonia",
                onValueChange = { deliveryInfo = it })
            BizInputField(
                "Métodos de pago",
                paymentMethods,
                "Efectivo, Transferencia",
                onValueChange = { paymentMethods = it })
            BizInputField(
                "WhatsApp de pedidos",
                whatsapp,
                "55 1234 5678",
                keyboardType = KeyboardType.Phone,
                onValueChange = { whatsapp = it })

            Spacer(Modifier.height(4.dp))
            Button(
                onClick = {
                    onSave(
                        name,
                        description,
                        category,
                        address,
                        whatsapp,
                        opensAt,
                        closesAt,
                        days,
                        deliveryInfo,
                        paymentMethods
                    )
                },
                enabled = !state.isBusy,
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
