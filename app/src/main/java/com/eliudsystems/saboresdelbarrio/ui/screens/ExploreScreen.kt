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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eliudsystems.saboresdelbarrio.data.Restaurant
import com.eliudsystems.saboresdelbarrio.ui.SaboresUiState
import com.eliudsystems.saboresdelbarrio.ui.components.EmptyStateCard
import com.eliudsystems.saboresdelbarrio.ui.components.RestaurantCard
import com.eliudsystems.saboresdelbarrio.ui.theme.AppBackground
import com.eliudsystems.saboresdelbarrio.ui.theme.BrandGreen2
import com.eliudsystems.saboresdelbarrio.ui.theme.CardWhite
import com.eliudsystems.saboresdelbarrio.ui.theme.InkDark
import com.eliudsystems.saboresdelbarrio.ui.theme.LineSand
import com.eliudsystems.saboresdelbarrio.ui.theme.MutedInk
import com.eliudsystems.saboresdelbarrio.ui.theme.SoftGreen
import com.eliudsystems.saboresdelbarrio.util.FormatUtils

// C4 · Explorar (cuadrícula de categorías grandes + negocios abiertos ahora).
@Composable
fun ExploreScreen(
    state: SaboresUiState,
    onCategoryClick: (String) -> Unit,
    onOpenRestaurant: (Restaurant) -> Unit,
    onToggleFavorite: (Int) -> Unit,
    onWhatsAppClick: (Restaurant) -> Unit,
) {
    val realCategories = state.categories.filter { it != "Todos" }
    val openNow = state.restaurants.filter { it.isOpen }
    val highlighted = if (openNow.isNotEmpty()) openNow else state.restaurants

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
                    .padding(top = 20.dp, bottom = 14.dp),
            ) {
                Text(
                    text = "Explorar",
                    color = InkDark,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "¿Qué se te antoja hoy, vecino?",
                    color = MutedInk,
                    fontSize = 13.5.sp,
                )
            }
        }

        if (realCategories.isNotEmpty()) {
            // Cuadrícula de 3 columnas (.cat-grid del prototipo)
            val rows = realCategories.chunked(3)
            items(rows) { rowCategories ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    rowCategories.forEach { category ->
                        val count = state.restaurants.count { it.category == category }
                        CategoryTile(
                            category = category,
                            count = count,
                            selected = state.selectedCategory == category,
                            onClick = { onCategoryClick(category) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    repeat(3 - rowCategories.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 18.dp, top = 22.dp, bottom = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Text(
                    text = if (openNow.isNotEmpty()) "Abiertos ahora" else "Negocios del barrio",
                    color = InkDark,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
                Text(
                    text = "${highlighted.size} negocio${if (highlighted.size == 1) "" else "s"}",
                    color = MutedInk,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }

        if (highlighted.isEmpty()) {
            item {
                EmptyStateCard(
                    emoji = "🍽️",
                    title = "Cargando antojos",
                    description = "Cuando se conecten los negocios del barrio aparecerán aquí.",
                )
            }
        } else {
            items(highlighted.take(5), key = { it.id }) { restaurant ->
                Box(modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp)) {
                    RestaurantCard(
                        restaurant = restaurant,
                        isFavorite = restaurant.id in state.favoriteIds,
                        distanceKm = state.distanceKmFor(restaurant),
                        onOpenMenu = { onOpenRestaurant(restaurant) },
                        onToggleFavorite = { onToggleFavorite(restaurant.id) },
                        onWhatsAppClick = { onWhatsAppClick(restaurant) },
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryTile(
    category: String,
    count: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = if (selected) SoftGreen else CardWhite,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) BrandGreen2 else LineSand),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(text = FormatUtils.categoryEmoji(category), fontSize = 27.sp)
            Spacer(Modifier.height(6.dp))
            Text(
                text = category,
                color = InkDark,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "$count negocio${if (count == 1) "" else "s"}",
                color = MutedInk,
                fontSize = 11.sp,
                maxLines = 1,
            )
        }
    }
}
