package com.eliudsystems.saboresdelbarrio.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.eliudsystems.saboresdelbarrio.data.MenuItem
import com.eliudsystems.saboresdelbarrio.data.Restaurant
import com.eliudsystems.saboresdelbarrio.ui.AppIcons
import com.eliudsystems.saboresdelbarrio.ui.components.CartSummaryBar
import com.eliudsystems.saboresdelbarrio.ui.components.OpenStatusChip
import com.eliudsystems.saboresdelbarrio.ui.components.QuantityStepper
import com.eliudsystems.saboresdelbarrio.ui.theme.AppBackground
import com.eliudsystems.saboresdelbarrio.ui.theme.BodyInk
import com.eliudsystems.saboresdelbarrio.ui.theme.BrandGreen
import com.eliudsystems.saboresdelbarrio.ui.theme.BrandGreen2
import com.eliudsystems.saboresdelbarrio.ui.theme.BrandOrange
import com.eliudsystems.saboresdelbarrio.ui.theme.CardWhite
import com.eliudsystems.saboresdelbarrio.ui.theme.DisabledGray
import com.eliudsystems.saboresdelbarrio.ui.theme.HeartRed
import com.eliudsystems.saboresdelbarrio.ui.theme.InkDark
import com.eliudsystems.saboresdelbarrio.ui.theme.LineSand
import com.eliudsystems.saboresdelbarrio.ui.theme.MutedInk
import com.eliudsystems.saboresdelbarrio.ui.theme.SoftGreen
import com.eliudsystems.saboresdelbarrio.ui.theme.SoftSand
import com.eliudsystems.saboresdelbarrio.ui.theme.SoldOutBg
import com.eliudsystems.saboresdelbarrio.ui.theme.SoldOutText
import com.eliudsystems.saboresdelbarrio.ui.theme.SubtleInk
import com.eliudsystems.saboresdelbarrio.util.FormatUtils

// C2 · Menú del negocio (portada con carrusel, ficha, lista de platillos y barra oscura de pedido).
@Composable
fun RestaurantDetailScreen(
    restaurant: Restaurant,
    isFavorite: Boolean,
    cartRestaurantId: Int?,
    cartQuantities: Map<Int, Int>,
    cartTotalCount: Int,
    cartTotalPrice: Double,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onQuantityChange: (MenuItem, Int) -> Unit,
    onOpenCart: () -> Unit,
) {
    val openHours = FormatUtils.formatTime(restaurant.opensAt)
    val closeHours = FormatUtils.formatTime(restaurant.closesAt)
    val showCartBar = cartRestaurantId == restaurant.id && cartTotalCount > 0
    var zoomedDish by remember { mutableStateOf<MenuItem?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = if (showCartBar) 104.dp else 28.dp),
        ) {
            // Portada con carrusel de fotos (si tiene varias)
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(262.dp)
                        .background(SoftSand),
                ) {
                    if (restaurant.photos.isNotEmpty()) {
                        val pagerState = rememberPagerState(pageCount = { restaurant.photos.size })
                        HorizontalPager(
                            state = pagerState,
                            modifier = Modifier.fillMaxSize(),
                        ) { page ->
                            AsyncImage(
                                model = restaurant.photos[page],
                                contentDescription = restaurant.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                        if (restaurant.photos.size > 1) {
                            Row(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 36.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                repeat(restaurant.photos.size) { index ->
                                    Box(
                                        modifier = Modifier
                                            .size(if (pagerState.currentPage == index) 8.dp else 6.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (pagerState.currentPage == index) CardWhite
                                                else CardWhite.copy(alpha = 0.5f),
                                            ),
                                    )
                                }
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(BrandGreen.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(FormatUtils.categoryEmoji(restaurant.category), fontSize = 62.sp)
                        }
                    }

                    // Botones superiores flotantes
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .shadow(6.dp, CircleShape)
                                .clip(CircleShape)
                                .background(CardWhite.copy(alpha = 0.95f))
                                .clickable(onClick = onBack),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = AppIcons.Back,
                                contentDescription = "Volver",
                                tint = InkDark,
                                modifier = Modifier.size(20.dp),
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OpenStatusChip(
                                text = if (restaurant.isOpen) "Abierto · cierra $closeHours" else "Cerrado",
                                isOpen = restaurant.isOpen,
                            )
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .shadow(6.dp, CircleShape)
                                    .clip(CircleShape)
                                    .background(CardWhite.copy(alpha = 0.95f))
                                    .clickable(onClick = onToggleFavorite),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = if (isFavorite) AppIcons.HeartFilled else AppIcons.HeartOutline,
                                    contentDescription = "Favorito",
                                    tint = if (isFavorite) HeartRed else SubtleInk,
                                    modifier = Modifier.size(19.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Hoja crema que sube -26dp sobre la foto (.detail-sheet del prototipo)
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset(y = (-26).dp)
                        .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
                        .background(AppBackground)
                        .padding(horizontal = 18.dp)
                        .padding(top = 20.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = restaurant.category.uppercase(),
                            color = BrandOrange,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp,
                        )
                        if (restaurant.days.isNotBlank()) {
                            Text(
                                text = restaurant.days,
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
                        fontSize = 27.sp,
                        fontWeight = FontWeight.ExtraBold,
                        lineHeight = 30.sp,
                    )

                    if (restaurant.description.isNotBlank()) {
                        Spacer(Modifier.height(5.dp))
                        Text(
                            text = restaurant.description,
                            color = BodyInk,
                            fontSize = 13.5.sp,
                            lineHeight = 20.sp,
                        )
                    }

                    if (restaurant.address.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = AppIcons.Pin,
                                contentDescription = null,
                                tint = BrandOrange,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = restaurant.address,
                                color = MutedInk,
                                fontSize = 12.5.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    // Cuadrícula de 3 tarjetas informativas (.info-grid del prototipo)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        DetailInfoTile(
                            value = "$openHours – $closeHours",
                            label = "Horario de hoy",
                            modifier = Modifier.weight(1f),
                        )
                        DetailInfoTile(
                            value = restaurant.deliveryInfo.ifBlank { "Consultar" },
                            label = "Entrega",
                            modifier = Modifier.weight(1f),
                        )
                        DetailInfoTile(
                            value = restaurant.paymentMethods
                                .split(",")
                                .firstOrNull()
                                ?.trim()
                                .orEmpty()
                                .ifBlank { "Efectivo" },
                            label = restaurant.paymentMethods.ifBlank { "Pago" },
                            modifier = Modifier.weight(1f),
                        )
                    }

                    Spacer(Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        Text(
                            text = "Menú",
                            color = InkDark,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = "Toca + para armar tu pedido",
                            color = MutedInk,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }

            if (restaurant.menuItems.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .offset(y = (-16).dp)
                            .padding(horizontal = 18.dp, vertical = 18.dp),
                    ) {
                        Text(
                            text = "Este negocio aún no ha cargado platillos en su menú.",
                            color = MutedInk,
                            fontSize = 13.5.sp,
                        )
                    }
                }
            } else {
                items(restaurant.menuItems, key = { it.id }) { item ->
                    val qty = if (cartRestaurantId == restaurant.id) cartQuantities[item.id] ?: 0 else 0
                    Box(
                        modifier = Modifier
                            .offset(y = (-14).dp)
                            .padding(horizontal = 18.dp, vertical = 5.5.dp),
                    ) {
                        MenuItemRow(
                            item = item,
                            categoryFallback = restaurant.category,
                            quantity = qty,
                            onPhotoClick = { if (item.imageUrl != null) zoomedDish = item },
                            onIncrement = { onQuantityChange(item, +1) },
                            onDecrement = { onQuantityChange(item, -1) },
                        )
                    }
                }
            }
        }

        // Barra flotante oscura de carrito (.cart-bar)
        if (showCartBar) {
            CartSummaryBar(
                itemCount = cartTotalCount,
                restaurantName = restaurant.name,
                totalPrice = cartTotalPrice,
                onClick = onOpenCart,
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }

    // Vista grande de la foto del platillo (equivalente al lightbox de RestaurantDetail.jsx)
    zoomedDish?.let { dish ->
        Dialog(
            onDismissRequest = { zoomedDish = null },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.88f))
                    .clickable { zoomedDish = null }
                    .padding(22.dp),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = CardWhite,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = false) {},
                ) {
                    Column {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            AsyncImage(
                                model = dish.imageUrl,
                                contentDescription = dish.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(320.dp)
                                    .background(SoftSand),
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(12.dp)
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.65f))
                                    .clickable { zoomedDish = null },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = AppIcons.Close,
                                    contentDescription = "Cerrar foto",
                                    tint = CardWhite,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = dish.name,
                                    color = InkDark,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.weight(1f).padding(end = 10.dp),
                                )
                                Text(
                                    text = FormatUtils.money(dish.price),
                                    color = BrandGreen2,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }
                            if (dish.description.isNotBlank()) {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = dish.description,
                                    color = BodyInk,
                                    fontSize = 13.5.sp,
                                    lineHeight = 20.sp,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailInfoTile(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = CardWhite,
        border = BorderStroke(1.dp, LineSand),
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = value,
                color = InkDark,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                color = MutedInk,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun MenuItemRow(
    item: MenuItem,
    categoryFallback: String,
    quantity: Int,
    onPhotoClick: () -> Unit,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (item.unavailable) 0.72f else 1f),
        shape = RoundedCornerShape(18.dp),
        color = CardWhite,
        border = BorderStroke(1.dp, LineSand),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (item.imageUrl != null) {
                AsyncImage(
                    model = item.imageUrl,
                    contentDescription = "Ver foto grande de ${item.name}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(66.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(SoftSand)
                        .clickable(onClick = onPhotoClick),
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(66.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(SoftSand),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = FormatUtils.categoryEmoji(categoryFallback),
                        fontSize = 26.sp,
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = item.name,
                        color = InkDark,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (item.unavailable) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(SoldOutBg)
                                .padding(horizontal = 7.dp, vertical = 2.dp),
                        ) {
                            Text(
                                text = "AGOTADO",
                                color = SoldOutText,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    } else if (item.isDailySpecial) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(SoftGreen)
                                .padding(horizontal = 7.dp, vertical = 2.dp),
                        ) {
                            Text(
                                text = "HOY",
                                color = BrandGreen2,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }
                }
                if (item.description.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = item.description,
                        color = MutedInk,
                        fontSize = 12.5.sp,
                        lineHeight = 17.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.height(5.dp))
                Text(
                    text = FormatUtils.money(item.price),
                    color = InkDark,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
            }

            when {
                item.unavailable -> {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(DisabledGray),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = AppIcons.Add,
                            contentDescription = "Agotado",
                            tint = CardWhite,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                quantity > 0 -> {
                    QuantityStepper(
                        quantity = quantity,
                        onDecrement = onDecrement,
                        onIncrement = onIncrement,
                    )
                }

                else -> {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .shadow(6.dp, CircleShape)
                            .clip(CircleShape)
                            .background(BrandGreen2)
                            .clickable(onClick = onIncrement),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = AppIcons.Add,
                            contentDescription = "Agregar ${item.name}",
                            tint = CardWhite,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}
