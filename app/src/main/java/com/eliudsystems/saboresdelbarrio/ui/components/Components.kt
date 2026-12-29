package com.eliudsystems.saboresdelbarrio.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.eliudsystems.saboresdelbarrio.data.Restaurant
import com.eliudsystems.saboresdelbarrio.ui.AppIcons
import com.eliudsystems.saboresdelbarrio.ui.ClientScreen
import com.eliudsystems.saboresdelbarrio.ui.theme.BodyInk
import com.eliudsystems.saboresdelbarrio.ui.theme.BrandGreen
import com.eliudsystems.saboresdelbarrio.ui.theme.BrandGreen2
import com.eliudsystems.saboresdelbarrio.ui.theme.BrandOrange
import com.eliudsystems.saboresdelbarrio.ui.theme.BrandOrange2
import com.eliudsystems.saboresdelbarrio.ui.theme.CardWhite
import com.eliudsystems.saboresdelbarrio.ui.theme.CartSubText
import com.eliudsystems.saboresdelbarrio.ui.theme.ClosedChipBg
import com.eliudsystems.saboresdelbarrio.ui.theme.ClosedChipText
import com.eliudsystems.saboresdelbarrio.ui.theme.ClosedMetaInk
import com.eliudsystems.saboresdelbarrio.ui.theme.HeartRed
import com.eliudsystems.saboresdelbarrio.ui.theme.InkDark
import com.eliudsystems.saboresdelbarrio.ui.theme.LineSand
import com.eliudsystems.saboresdelbarrio.ui.theme.MutedInk
import com.eliudsystems.saboresdelbarrio.ui.theme.OpenChipBg
import com.eliudsystems.saboresdelbarrio.ui.theme.OpenChipText
import com.eliudsystems.saboresdelbarrio.ui.theme.SoftGreen
import com.eliudsystems.saboresdelbarrio.ui.theme.SoftGreenBorder
import com.eliudsystems.saboresdelbarrio.ui.theme.SoftSand
import com.eliudsystems.saboresdelbarrio.ui.theme.SubtleInk
import com.eliudsystems.saboresdelbarrio.ui.theme.TagText
import com.eliudsystems.saboresdelbarrio.ui.theme.WaPreviewText
import com.eliudsystems.saboresdelbarrio.ui.theme.WhatsAppDark
import com.eliudsystems.saboresdelbarrio.ui.theme.WhatsAppGreen
import com.eliudsystems.saboresdelbarrio.util.FormatUtils

// Wordmark exacto del prototipo: "SABORES / del BARRIO"
@Composable
fun SaboresLogo(modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text = "SABORES",
            color = CardWhite,
            fontSize = 25.sp,
            fontWeight = FontWeight.Black,
            lineHeight = 23.sp,
            letterSpacing = (-0.5).sp,
        )
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = BrandOrange2, fontSize = 17.sp, fontWeight = FontWeight.Bold, fontStyle = FontStyle.Italic)) {
                    append("del ")
                }
                withStyle(SpanStyle(color = BrandOrange2, fontSize = 25.sp, fontWeight = FontWeight.Black)) {
                    append("BARRIO")
                }
            },
            lineHeight = 23.sp,
            letterSpacing = (-0.5).sp,
        )
    }
}

// Chip de estado "Abierto ahora" / "Cerrado" sobre fotos.
@Composable
fun OpenStatusChip(
    text: String,
    isOpen: Boolean,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(if (isOpen) OpenChipBg else ClosedChipBg)
            .padding(horizontal = 11.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(if (isOpen) WhatsAppGreen else Color(0xFF999999)),
        )
        Text(
            text = text,
            color = if (isOpen) OpenChipText else ClosedChipText,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.ExtraBold,
        )
    }
}

// Tarjeta de restaurante (igual a .rcard del prototipo HTML).
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RestaurantCard(
    restaurant: Restaurant,
    isFavorite: Boolean,
    distanceKm: Double? = null,
    onOpenMenu: () -> Unit,
    onToggleFavorite: () -> Unit,
    onWhatsAppClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val openHours = FormatUtils.formatTime(restaurant.opensAt)
    val closeHours = FormatUtils.formatTime(restaurant.closesAt)
    val grayMatrix = ColorMatrix().apply { setToSaturation(0.25f) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(22.dp),
                ambientColor = Color(0x183C2D14),
                spotColor = Color(0x183C2D14),
            )
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onOpenMenu),
        shape = RoundedCornerShape(22.dp),
        color = CardWhite,
        border = BorderStroke(1.dp, LineSand),
    ) {
        Column {
            // Portada con chips y corazón de favorito
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
                    .background(SoftSand),
            ) {
                if (restaurant.coverPhoto != null) {
                    AsyncImage(
                        model = restaurant.coverPhoto,
                        contentDescription = restaurant.name,
                        contentScale = ContentScale.Crop,
                        colorFilter = if (restaurant.isOpen) null else ColorFilter.colorMatrix(grayMatrix),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(176.dp)
                            .alpha(if (restaurant.isOpen) 1f else 0.78f),
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(176.dp)
                            .background(BrandGreen.copy(alpha = 0.08f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = FormatUtils.categoryEmoji(restaurant.category),
                            fontSize = 48.sp,
                        )
                    }
                }

                OpenStatusChip(
                    text = if (restaurant.isOpen) "Abierto ahora" else "Cerrado",
                    isOpen = restaurant.isOpen,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                )

                restaurant.priceRangeText?.let { range ->
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                            .clip(CircleShape)
                            .background(CardWhite)
                            .padding(horizontal = 11.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = range,
                            color = InkDark,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }

                // Botón circular de favoritos
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp)
                        .size(40.dp)
                        .shadow(6.dp, CircleShape)
                        .clip(CircleShape)
                        .background(CardWhite.copy(alpha = 0.94f))
                        .clickable(onClick = onToggleFavorite),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (isFavorite) AppIcons.HeartFilled else AppIcons.HeartOutline,
                        contentDescription = if (isFavorite) "Quitar de favoritos" else "Guardar favorito",
                        tint = if (isFavorite) HeartRed else SubtleInk,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            // Cuerpo de la tarjeta
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = restaurant.category.uppercase(),
                        color = BrandOrange,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = AppIcons.Clock,
                            contentDescription = null,
                            tint = MutedInk,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = "$openHours – $closeHours",
                            color = MutedInk,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }

                Spacer(Modifier.height(4.dp))

                Text(
                    text = restaurant.name,
                    color = InkDark,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Spacer(Modifier.height(2.dp))

                Text(
                    text = buildString {
                        append(
                            if (restaurant.isOpen) "Abierto ahora · Cierra $closeHours"
                            else "Cerrado · Abre $openHours",
                        )
                        if (distanceKm != null) {
                            append(" · a ")
                            append(com.eliudsystems.saboresdelbarrio.util.LocationHelper.formatDistance(distanceKm))
                        }
                    },
                    color = if (restaurant.isOpen) WhatsAppDark else ClosedMetaInk,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                )

                if (restaurant.description.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = restaurant.description,
                        color = BodyInk,
                        fontSize = 13.5.sp,
                        lineHeight = 19.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Spacer(Modifier.height(10.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (restaurant.deliveryInfo.isNotBlank()) {
                        InfoTagPill(text = restaurant.deliveryInfo)
                    }
                    if (restaurant.paymentMethods.isNotBlank()) {
                        InfoTagPill(text = restaurant.paymentMethods)
                    }
                }

                Spacer(Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                ) {
                    OutlinedButton(
                        onClick = onOpenMenu,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.5.dp, InkDark),
                        contentPadding = PaddingValues(vertical = 13.dp),
                        modifier = Modifier.width(96.dp),
                    ) {
                        Text(
                            text = "Menú",
                            color = InkDark,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }

                    Button(
                        onClick = onWhatsAppClick,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = WhatsAppGreen,
                            contentColor = CardWhite,
                        ),
                        contentPadding = PaddingValues(vertical = 13.dp, horizontal = 10.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            imageVector = AppIcons.WhatsApp,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(7.dp))
                        Text(
                            text = "Pedir por WhatsApp",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun InfoTagPill(text: String) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(SoftSand)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = "✓",
            color = WhatsAppDark,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Black,
        )
        Text(
            text = text,
            color = TagText,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

// Stepper − cantidad + (usado en el Menú del negocio C2 y en Tu pedido C3).
@Composable
fun QuantityStepper(
    quantity: Int,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(SoftGreen)
            .padding(3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .shadow(2.dp, CircleShape)
                .clip(CircleShape)
                .background(CardWhite)
                .clickable(onClick = onDecrement),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = AppIcons.Remove,
                contentDescription = "Quitar uno",
                tint = BrandGreen2,
                modifier = Modifier.size(16.dp),
            )
        }
        Text(
            text = quantity.toString(),
            color = InkDark,
            fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(26.dp),
        )
        Box(
            modifier = Modifier
                .size(34.dp)
                .shadow(2.dp, CircleShape)
                .clip(CircleShape)
                .background(CardWhite)
                .clickable(onClick = onIncrement),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = AppIcons.Add,
                contentDescription = "Agregar uno",
                tint = BrandGreen2,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

// Barra flotante oscura con el total del carrito (igual a .cart-bar de C2).
@Composable
fun CartSummaryBar(
    itemCount: Int,
    restaurantName: String,
    totalPrice: Double,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .shadow(14.dp, RoundedCornerShape(17.dp))
            .clip(RoundedCornerShape(17.dp))
            .clickable(onClick = onClick),
        color = InkDark,
        shape = RoundedCornerShape(17.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$itemCount platillo${if (itemCount > 1) "s" else ""} · $restaurantName",
                    color = CartSubText,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "Ver mi pedido",
                    color = CardWhite,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(WhatsAppGreen)
                    .padding(horizontal = 13.dp, vertical = 7.dp),
            ) {
                Text(
                    text = FormatUtils.money(totalPrice),
                    color = CardWhite,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }
    }
}

// Barra de navegación inferior con línea naranja en el tab activo (exacta al prototipo).
@Composable
fun BottomNavBar(
    activeTab: ClientScreen,
    ordersCount: Int,
    onTabSelected: (ClientScreen) -> Unit,
) {
    val tabs = listOf(
        Triple(ClientScreen.INICIO, "Inicio", AppIcons.Home),
        Triple(ClientScreen.EXPLORAR, "Explorar", AppIcons.Compass),
        Triple(ClientScreen.FAVORITOS, "Favoritos", AppIcons.HeartOutline),
        Triple(ClientScreen.PEDIDOS, "Pedidos", AppIcons.Receipt),
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(CardWhite.copy(alpha = 0.97f))
            .navigationBarsPadding(),
    ) {
        HorizontalDivider(color = LineSand, thickness = 1.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            tabs.forEach { (tab, label, icon) ->
                val isSelected = activeTab == tab
                BottomNavItem(
                    label = label,
                    icon = icon,
                    isSelected = isSelected,
                    badgeCount = if (tab == ClientScreen.PEDIDOS) ordersCount else 0,
                    onClick = { onTabSelected(tab) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun BottomNavItem(
    label: String,
    icon: ImageVector,
    isSelected: Boolean,
    badgeCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val color = if (isSelected) BrandGreen2 else SubtleInk
    Box(
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(bottom = 8.dp),
        contentAlignment = Alignment.TopCenter,
    ) {
        if (isSelected) {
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
            Box {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = color,
                    modifier = Modifier.size(23.dp),
                )
                if (badgeCount > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 8.dp, y = (-4).dp)
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(BrandOrange),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = if (badgeCount > 9) "9+" else badgeCount.toString(),
                            color = CardWhite,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
            }
            Text(
                text = label,
                color = color,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
        }
    }
}

// Estado vacío reutilizable (búsqueda sin resultados, sin favoritos, carrito vacío, etc.).
@Composable
fun EmptyStateCard(
    emoji: String,
    title: String,
    description: String,
    buttonText: String? = null,
    outlined: Boolean = false,
    onButtonClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 30.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text = emoji, fontSize = 44.sp)
        Spacer(Modifier.height(10.dp))
        Text(
            text = title,
            color = InkDark,
            fontSize = 19.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = description,
            color = MutedInk,
            fontSize = 13.5.sp,
            lineHeight = 20.sp,
            textAlign = TextAlign.Center,
        )
        if (buttonText != null && onButtonClick != null) {
            Spacer(Modifier.height(18.dp))
            if (outlined) {
                OutlinedButton(
                    onClick = onButtonClick,
                    shape = RoundedCornerShape(15.dp),
                    border = BorderStroke(1.5.dp, LineSand),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
                ) {
                    Text(
                        text = buttonText,
                        color = InkDark,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            } else {
                Button(
                    onClick = onButtonClick,
                    shape = RoundedCornerShape(15.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrandGreen2,
                        contentColor = CardWhite,
                    ),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 15.dp),
                ) {
                    Text(
                        text = buttonText,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
        }
    }
}

// Placeholder de carga mientras llegan los restaurantes de Django.
@Composable
fun LoadingSkeletonCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = CardWhite,
        border = BorderStroke(1.dp, LineSand),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .background(SoftSand),
            )
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.35f)
                        .height(12.dp)
                        .clip(CircleShape)
                        .background(SoftSand),
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.72f)
                        .height(20.dp)
                        .clip(CircleShape)
                        .background(SoftSand),
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.92f)
                        .height(14.dp)
                        .clip(CircleShape)
                        .background(SoftSand),
                )
                Spacer(Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(SoftSand),
                )
            }
        }
    }
}

// Hoja inferior reutilizable para previsualizar el mensaje de WhatsApp
// (sirve tanto para "WhatsApp directo" como para "Así llega tu pedido").
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WhatsAppPreviewSheet(
    title: String,
    subtitle: String,
    previewMessage: String,
    primaryButtonText: String,
    secondaryButtonText: String,
    onPrimaryClick: () -> Unit,
    onSecondaryClick: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CardWhite,
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
        ) {
            Text(
                text = title,
                color = InkDark,
                fontSize = 21.sp,
                fontWeight = FontWeight.ExtraBold,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = subtitle,
                color = MutedInk,
                fontSize = 13.5.sp,
                lineHeight = 20.sp,
            )
            Spacer(Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(
                        RoundedCornerShape(
                            topStart = 16.dp,
                            topEnd = 16.dp,
                            bottomEnd = 16.dp,
                            bottomStart = 4.dp,
                        ),
                    )
                    .background(SoftGreen)
                    .border(
                        width = 1.dp,
                        color = SoftGreenBorder,
                        shape = RoundedCornerShape(
                            topStart = 16.dp,
                            topEnd = 16.dp,
                            bottomEnd = 16.dp,
                            bottomStart = 4.dp,
                        ),
                    )
                    .padding(horizontal = 15.dp, vertical = 14.dp),
            ) {
                Text(
                    text = previewMessage,
                    color = WaPreviewText,
                    fontSize = 13.5.sp,
                    lineHeight = 21.sp,
                )
            }
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = onPrimaryClick,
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
                    text = primaryButtonText,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
            Spacer(Modifier.height(9.dp))
            OutlinedButton(
                onClick = onSecondaryClick,
                shape = RoundedCornerShape(15.dp),
                border = BorderStroke(1.5.dp, LineSand),
                contentPadding = PaddingValues(vertical = 14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = secondaryButtonText,
                    color = InkDark,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }
    }
}
