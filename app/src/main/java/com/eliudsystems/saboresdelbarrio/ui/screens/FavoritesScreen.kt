package com.eliudsystems.saboresdelbarrio.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eliudsystems.saboresdelbarrio.data.Restaurant
import com.eliudsystems.saboresdelbarrio.ui.SaboresUiState
import com.eliudsystems.saboresdelbarrio.ui.components.EmptyStateCard
import com.eliudsystems.saboresdelbarrio.ui.components.RestaurantCard
import com.eliudsystems.saboresdelbarrio.ui.theme.AppBackground
import com.eliudsystems.saboresdelbarrio.ui.theme.InkDark
import com.eliudsystems.saboresdelbarrio.ui.theme.MutedInk

// C5 · Favoritos (negocios guardados localmente en el teléfono, sin cuenta).
@Composable
fun FavoritesScreen(
    state: SaboresUiState,
    onExploreClick: () -> Unit,
    onOpenRestaurant: (Restaurant) -> Unit,
    onToggleFavorite: (Int) -> Unit,
    onWhatsAppClick: (Restaurant) -> Unit,
) {
    val favorites = state.favoriteRestaurants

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
                    .padding(top = 20.dp, bottom = 10.dp),
            ) {
                Text(
                    text = "Favoritos",
                    color = InkDark,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Tus negocios de confianza, a un toque.",
                    color = MutedInk,
                    fontSize = 13.5.sp,
                )
            }
        }

        if (favorites.isEmpty()) {
            item {
                EmptyStateCard(
                    emoji = "🤍",
                    title = "Aún no tienes favoritos",
                    description = "Toca el corazón en cualquier negocio y aparecerá aquí para pedir más rápido la próxima vez.",
                    buttonText = "Explorar negocios",
                    onButtonClick = onExploreClick,
                )
            }
        } else {
            items(favorites, key = { it.id }) { restaurant ->
                Box(modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp)) {
                    RestaurantCard(
                        restaurant = restaurant,
                        isFavorite = true,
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
