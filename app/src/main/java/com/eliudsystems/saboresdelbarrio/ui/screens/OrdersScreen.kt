package com.eliudsystems.saboresdelbarrio.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eliudsystems.saboresdelbarrio.data.OrderRecord
import com.eliudsystems.saboresdelbarrio.ui.SaboresUiState
import com.eliudsystems.saboresdelbarrio.ui.components.EmptyStateCard
import com.eliudsystems.saboresdelbarrio.ui.theme.AppBackground
import com.eliudsystems.saboresdelbarrio.ui.theme.BodyInk
import com.eliudsystems.saboresdelbarrio.ui.theme.CardWhite
import com.eliudsystems.saboresdelbarrio.ui.theme.InkDark
import com.eliudsystems.saboresdelbarrio.ui.theme.LineSand
import com.eliudsystems.saboresdelbarrio.ui.theme.MutedInk
import com.eliudsystems.saboresdelbarrio.ui.theme.SoftGreen
import com.eliudsystems.saboresdelbarrio.util.FormatUtils

// C6 · Mis pedidos (historial local de pedidos enviados por WhatsApp).
@Composable
fun OrdersScreen(
    state: SaboresUiState,
    onExploreClick: () -> Unit,
    onRepeatRestaurant: (Int) -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .statusBarsPadding(),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .padding(top = 20.dp, bottom = 12.dp),
            ) {
                Text(
                    text = "Mis pedidos",
                    color = InkDark,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Lo que has pedido por WhatsApp desde la app.",
                    color = MutedInk,
                    fontSize = 13.5.sp,
                )
            }
        }

        if (state.orders.isEmpty()) {
            item {
                EmptyStateCard(
                    emoji = "🧾",
                    title = "Sin pedidos todavía",
                    description = "Cuando envíes tu primer pedido por WhatsApp, quedará guardado aquí para repetirlo en dos toques.",
                    buttonText = "Ver negocios abiertos",
                    onButtonClick = onExploreClick,
                )
            }
        } else {
            items(state.orders, key = { it.id }) { order ->
                OrderHistoryCard(
                    order = order,
                    onRepeat = { onRepeatRestaurant(order.restaurantId) },
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp),
                )
            }
            item {
                OutlinedButton(
                    onClick = onExploreClick,
                    shape = RoundedCornerShape(15.dp),
                    border = BorderStroke(1.5.dp, LineSand),
                    contentPadding = PaddingValues(vertical = 14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                ) {
                    Text(
                        text = "Pedir algo más",
                        color = InkDark,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun OrderHistoryCard(
    order: OrderRecord,
    onRepeat: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(19.dp),
        color = CardWhite,
        border = BorderStroke(1.dp, LineSand),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = order.restaurantName,
                    color = InkDark,
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                )
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(SoftGreen)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                ) {
                    Text(
                        text = "Enviado",
                        color = Color(0xFF14532D),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = order.itemsSummary,
                color = BodyInk,
                fontSize = 13.sp,
                lineHeight = 19.sp,
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = FormatUtils.formatRelativeTime(order.createdAtMillis),
                        color = MutedInk,
                        fontSize = 12.sp,
                    )
                    Text(
                        text = FormatUtils.money(order.total),
                        color = InkDark,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
                OutlinedButton(
                    onClick = onRepeat,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, LineSand),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                ) {
                    Text(
                        text = "Repetir pedido",
                        color = InkDark,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
        }
    }
}
