package com.eliudsystems.saboresdelbarrio.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eliudsystems.saboresdelbarrio.data.MenuItem
import com.eliudsystems.saboresdelbarrio.ui.AppIcons
import com.eliudsystems.saboresdelbarrio.ui.SaboresUiState
import com.eliudsystems.saboresdelbarrio.ui.components.EmptyStateCard
import com.eliudsystems.saboresdelbarrio.ui.components.QuantityStepper
import com.eliudsystems.saboresdelbarrio.ui.theme.AppBackground
import com.eliudsystems.saboresdelbarrio.ui.theme.BodyInk
import com.eliudsystems.saboresdelbarrio.ui.theme.BrandGreen2
import com.eliudsystems.saboresdelbarrio.ui.theme.CardWhite
import com.eliudsystems.saboresdelbarrio.ui.theme.InkDark
import com.eliudsystems.saboresdelbarrio.ui.theme.LineSand
import com.eliudsystems.saboresdelbarrio.ui.theme.MutedInk
import com.eliudsystems.saboresdelbarrio.ui.theme.SoftGreen
import com.eliudsystems.saboresdelbarrio.ui.theme.WhatsAppDark
import com.eliudsystems.saboresdelbarrio.ui.theme.WhatsAppGreen
import com.eliudsystems.saboresdelbarrio.util.FormatUtils

// C3 · Tu pedido (revisión de cantidades, nota opcional, total y botón de WhatsApp).
@Composable
fun CartScreen(
    state: SaboresUiState,
    onBack: () -> Unit,
    onBrowseRestaurants: () -> Unit,
    onQuantityChange: (Int, MenuItem, Int) -> Unit,
    onNoteChange: (String) -> Unit,
    onCustomerNameChange: (String) -> Unit,
    onCustomerWhatsappChange: (String) -> Unit,
    onFulfillmentChange: (String) -> Unit,
    onDeliveryAddressChange: (String) -> Unit,
    onSendOrderClick: () -> Unit,
) {
    val restaurant = state.cartRestaurant
    val items = state.cartItems

    if (restaurant == null || items.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(AppBackground)
                .statusBarsPadding()
                .padding(18.dp),
        ) {
            BackCircleButton(onClick = onBack)
            Spacer(Modifier.height(24.dp))
            EmptyStateCard(
                emoji = "🧺",
                title = "Tu pedido está vacío",
                description = "Elige un negocio y agrega platillos con el botón +. Aquí revisas todo antes de enviarlo por WhatsApp.",
                buttonText = "Ver negocios abiertos",
                onButtonClick = onBrowseRestaurants,
            )
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .statusBarsPadding(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column {
                BackCircleButton(onClick = onBack)
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "Tu pedido",
                    color = InkDark,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = buildAnnotatedString {
                        append("En ")
                        withStyle(SpanStyle(color = InkDark, fontWeight = FontWeight.Bold)) {
                            append(restaurant.name)
                        }
                        append(" · Se envía por WhatsApp, pagas directo al negocio.")
                    },
                    color = MutedInk,
                    fontSize = 13.5.sp,
                    lineHeight = 20.sp,
                )
            }
        }

        items(items, key = { it.item.id }) { cartItem ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = CardWhite,
                border = BorderStroke(1.dp, LineSand),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                        Text(
                            text = cartItem.item.name,
                            color = InkDark,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = "${FormatUtils.money(cartItem.item.price)} c/u",
                            color = MutedInk,
                            fontSize = 12.5.sp,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = FormatUtils.money(cartItem.lineTotal),
                            color = InkDark,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                    QuantityStepper(
                        quantity = cartItem.quantity,
                        onDecrement = { onQuantityChange(restaurant.id, cartItem.item, -1) },
                        onIncrement = { onQuantityChange(restaurant.id, cartItem.item, +1) },
                    )
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Spacer(Modifier.height(4.dp))
                FormField(
                    label = "Nota para el negocio (opcional)",
                    value = state.orderNote,
                    placeholder = "Ej. Sin cebolla, salsa aparte…",
                    onValueChange = onNoteChange,
                )
                Text(
                    text = "¿Quién pide?",
                    color = InkDark,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
                Text(
                    text = "Sin cuenta ni contraseña. Solo para este pedido.",
                    color = MutedInk,
                    fontSize = 12.5.sp,
                )
                FormField(
                    label = "Tu nombre",
                    value = state.customerName,
                    placeholder = "Ej. Eliud",
                    onValueChange = onCustomerNameChange,
                )
                FormField(
                    label = "Tu WhatsApp",
                    value = state.customerWhatsapp,
                    placeholder = "222 123 4567",
                    onValueChange = onCustomerWhatsappChange,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                ) {
                    listOf(
                        "pickup" to "Recoger en tienda",
                        "delivery" to "Entrega a domicilio",
                    ).forEach { (value, label) ->
                        val selected = state.fulfillment == value
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onFulfillmentChange(value) },
                            shape = RoundedCornerShape(13.dp),
                            color = if (selected) WhatsAppDark else CardWhite,
                            border = BorderStroke(1.dp, if (selected) WhatsAppDark else LineSand),
                        ) {
                            Text(
                                text = label,
                                color = if (selected) CardWhite else InkDark,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 13.dp),
                            )
                        }
                    }
                }
                if (state.fulfillment == "delivery") {
                    FormField(
                        label = "Dirección de entrega",
                        value = state.deliveryAddress,
                        placeholder = "Calle, número y referencia",
                        onValueChange = onDeliveryAddressChange,
                    )
                }
            }
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = CardWhite,
                border = BorderStroke(1.dp, LineSand),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Subtotal", color = BodyInk, fontSize = 14.sp)
                        Text(
                            FormatUtils.money(state.cartTotalPrice),
                            color = BodyInk,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    if (restaurant.deliveryInfo.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("Envío", color = BodyInk, fontSize = 14.sp)
                            Text(
                                restaurant.deliveryInfo,
                                color = WhatsAppDark,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    HorizontalDivider(color = LineSand)
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            "Total estimado",
                            color = InkDark,
                            fontSize = 16.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            FormatUtils.money(state.cartTotalPrice),
                            color = InkDark,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
            }
        }

        item {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Button(
                    onClick = onSendOrderClick,
                    shape = RoundedCornerShape(15.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WhatsAppGreen,
                        contentColor = CardWhite,
                    ),
                    contentPadding = PaddingValues(vertical = 16.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(
                        imageVector = AppIcons.WhatsApp,
                        contentDescription = null,
                        modifier = Modifier.size(19.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Enviar pedido por WhatsApp",
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Sin comisiones · El negocio recibe el 100% de tu pago",
                    color = MutedInk,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

// Pantalla de éxito tras abrir WhatsApp (.success-wrap del prototipo).
@Composable
fun OrderSuccessScreen(
    restaurantName: String,
    onViewOrders: () -> Unit,
    onContinueExploring: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(88.dp)
                .clip(CircleShape)
                .background(SoftGreen),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = AppIcons.Check,
                contentDescription = "Pedido enviado",
                tint = WhatsAppDark,
                modifier = Modifier.size(44.dp),
            )
        }
        Spacer(Modifier.height(20.dp))
        Text(
            text = "¡Pedido enviado!",
            color = InkDark,
            fontSize = 27.sp,
            fontWeight = FontWeight.ExtraBold,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = buildAnnotatedString {
                append("Tu pedido va en camino por WhatsApp a ")
                withStyle(SpanStyle(color = InkDark, fontWeight = FontWeight.Bold)) {
                    append(restaurantName)
                }
                append(". El negocio te confirma por ahí mismo.")
            },
            color = MutedInk,
            fontSize = 14.sp,
            lineHeight = 21.sp,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(26.dp))
        Button(
            onClick = onViewOrders,
            shape = RoundedCornerShape(15.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BrandGreen2),
            contentPadding = PaddingValues(vertical = 16.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Ver mis pedidos", fontSize = 15.5.sp, fontWeight = FontWeight.ExtraBold)
        }
        Spacer(Modifier.height(10.dp))
        OutlinedButton(
            onClick = onContinueExploring,
            shape = RoundedCornerShape(15.dp),
            border = BorderStroke(1.5.dp, LineSand),
            contentPadding = PaddingValues(vertical = 14.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                "Seguir explorando",
                color = InkDark,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.ExtraBold,
            )
        }
    }
}

@Composable
private fun BackCircleButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(CardWhite)
            .border(1.dp, LineSand, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = AppIcons.Back,
            contentDescription = "Volver",
            tint = InkDark,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun FormField(
    label: String,
    value: String,
    placeholder: String,
    onValueChange: (String) -> Unit,
) {
    Column {
        Text(
            text = label,
            color = InkDark,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.ExtraBold,
        )
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder, color = MutedInk.copy(alpha = 0.7f)) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = CardWhite,
                unfocusedContainerColor = CardWhite,
                focusedBorderColor = BrandGreen2,
                unfocusedBorderColor = LineSand,
                focusedTextColor = InkDark,
                unfocusedTextColor = InkDark,
            ),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
