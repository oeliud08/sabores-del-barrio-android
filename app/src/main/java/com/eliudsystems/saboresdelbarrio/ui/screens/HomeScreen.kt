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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eliudsystems.saboresdelbarrio.data.Restaurant
import com.eliudsystems.saboresdelbarrio.ui.AppIcons
import com.eliudsystems.saboresdelbarrio.ui.SaboresUiState
import com.eliudsystems.saboresdelbarrio.ui.components.EmptyStateCard
import com.eliudsystems.saboresdelbarrio.ui.components.LoadingSkeletonCard
import com.eliudsystems.saboresdelbarrio.ui.components.RestaurantCard
import com.eliudsystems.saboresdelbarrio.ui.components.SaboresLogo
import com.eliudsystems.saboresdelbarrio.ui.theme.AppBackground
import com.eliudsystems.saboresdelbarrio.ui.theme.BrandAmber
import com.eliudsystems.saboresdelbarrio.ui.theme.BrandGreen
import com.eliudsystems.saboresdelbarrio.ui.theme.BrandOrange
import com.eliudsystems.saboresdelbarrio.ui.theme.CardWhite
import com.eliudsystems.saboresdelbarrio.ui.theme.InkDark
import com.eliudsystems.saboresdelbarrio.ui.theme.LineSand
import com.eliudsystems.saboresdelbarrio.ui.theme.MintText
import com.eliudsystems.saboresdelbarrio.ui.theme.MutedInk
import com.eliudsystems.saboresdelbarrio.ui.theme.SubtleInk
import com.eliudsystems.saboresdelbarrio.ui.theme.WhatsAppGreen

// C1 · Inicio · Catálogo (exacto al prototipo UI/UX).
@Composable
fun HomeScreen(
    state: SaboresUiState,
    onSearchChange: (String) -> Unit,
    onCategorySelected: (String) -> Unit,
    onToggleOnlyOpen: () -> Unit,
    onClearFilters: () -> Unit,
    onRetry: () -> Unit,
    onOpenRestaurant: (Restaurant) -> Unit,
    onToggleFavorite: (Int) -> Unit,
    onWhatsAppClick: (Restaurant) -> Unit,
    onRequestLocation: () -> Unit = {},
) {
    val filtered = state.filteredRestaurants
    val focusManager = LocalFocusManager.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        // Encabezado verde con círculos decorativos, logo, ubicación y buscador
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 26.dp, bottomEnd = 26.dp))
                    .background(BrandGreen),
            ) {
                // Círculos decorativos sutiles (::before y ::after de .app-head en tu HTML)
                Box(
                    modifier = Modifier
                        .size(170.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = 52.dp, y = (-52).dp)
                        .clip(CircleShape)
                        .background(BrandOrange.copy(alpha = 0.22f)),
                )
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .align(Alignment.BottomEnd)
                        .offset(x = (-26).dp, y = 66.dp)
                        .clip(CircleShape)
                        .background(WhatsAppGreen.copy(alpha = 0.16f)),
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 18.dp)
                        .padding(top = 12.dp, bottom = 18.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top,
                    ) {
                        SaboresLogo()
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            // Pill "Sin registro" del prototipo
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.13f))
                                    .border(1.dp, Color.White.copy(alpha = 0.28f), CircleShape)
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                            ) {
                                Text(
                                    text = "Sin registro",
                                    color = CardWhite,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            // Botón rápido de recarga
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.13f))
                                    .clickable(onClick = onRetry),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = AppIcons.Refresh,
                                    contentDescription = "Actualizar catálogo",
                                    tint = CardWhite,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(onClick = onRequestLocation)
                            .padding(vertical = 3.dp, horizontal = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = AppIcons.Pin,
                            contentDescription = "Activar ubicación GPS",
                            tint = if (state.hasGpsLocation) WhatsAppGreen else MintText,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(color = CardWhite, fontWeight = FontWeight.Bold)) {
                                    append(state.zoneLabel)
                                }
                                append(
                                    if (state.hasGpsLocation) " · GPS activo"
                                    else " · Toca para usar GPS",
                                )
                            },
                            color = MintText,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }

                    Spacer(Modifier.height(14.dp))

                    Text(
                        text = buildAnnotatedString {
                            append("¿Qué hay de ")
                            withStyle(SpanStyle(color = BrandAmber)) {
                                append("cenar")
                            }
                            append(" hoy?")
                        },
                        color = CardWhite,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        lineHeight = 28.sp,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Pedidos directos sin comisiones · Apoya el comercio local",
                        color = MintText,
                        fontSize = 12.5.sp,
                    )

                    Spacer(Modifier.height(14.dp))

                    // Buscador blanco con sombra suave
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .shadow(10.dp, RoundedCornerShape(15.dp))
                            .clip(RoundedCornerShape(15.dp))
                            .background(CardWhite)
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(9.dp),
                    ) {
                        Icon(
                            imageVector = AppIcons.Search,
                            contentDescription = null,
                            tint = SubtleInk,
                            modifier = Modifier.size(20.dp),
                        )
                        Box(modifier = Modifier.weight(1f)) {
                            if (state.searchQuery.isEmpty()) {
                                Text(
                                    text = "Buscar tacos, alitas, quesadillas…",
                                    color = Color(0xFF9AA39C),
                                    fontSize = 14.5.sp,
                                )
                            }
                            BasicTextField(
                                value = state.searchQuery,
                                onValueChange = onSearchChange,
                                singleLine = true,
                                textStyle = TextStyle(
                                    color = InkDark,
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.Medium,
                                ),
                                cursorBrush = SolidColor(BrandGreen),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        if (state.searchQuery.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .clickable { onSearchChange("") },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = AppIcons.Close,
                                    contentDescription = "Limpiar búsqueda",
                                    tint = MutedInk,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Pills horizontales de categorías + filtro "Abiertos"
        item {
            LazyRow(
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(state.categories) { category ->
                    FilterPillChip(
                        label = category,
                        selected = state.selectedCategory == category,
                        showGreenDot = false,
                        onClick = { onCategorySelected(category) },
                    )
                }
                item {
                    FilterPillChip(
                        label = "Abiertos",
                        selected = state.onlyOpen,
                        showGreenDot = true,
                        onClick = onToggleOnlyOpen,
                    )
                }
            }
        }

        // Título de sección
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Text(
                    text = if (state.selectedCategory == "Todos") {
                        "Todos los negocios de la comunidad"
                    } else {
                        "${state.selectedCategory} cerca de ti"
                    },
                    color = InkDark,
                    fontSize = 18.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                )
                if (!state.isLoading && state.errorMessage == null) {
                    Text(
                        text = "${filtered.size} negocio${if (filtered.size == 1) "" else "s"}",
                        color = MutedInk,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }

        // Estado de carga / error / lista / vacío
        when {
            state.isLoading -> {
                items(2) {
                    Box(modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp)) {
                        LoadingSkeletonCard()
                    }
                }
            }

            state.errorMessage != null -> {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(text = "📡", fontSize = 42.sp)
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "No pudimos cargar el catálogo",
                            color = InkDark,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = state.errorMessage,
                            color = MutedInk,
                            fontSize = 13.sp,
                        )
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = onRetry,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                        ) {
                            Text("Intentar de nuevo", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }

            filtered.isEmpty() -> {
                item {
                    EmptyStateCard(
                        emoji = "🔍",
                        title = "Nada por aquí… todavía",
                        description = "No encontramos negocios con ese antojo. Prueba con otra palabra o quita los filtros.",
                        buttonText = "Quitar filtros",
                        outlined = true,
                        onButtonClick = onClearFilters,
                    )
                }
            }

            else -> {
                items(filtered, key = { it.id }) { restaurant ->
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
}

@Composable
private fun FilterPillChip(
    label: String,
    selected: Boolean,
    showGreenDot: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .clip(CircleShape)
            .clickable(onClick = onClick),
        shape = CircleShape,
        color = if (selected) InkDark else CardWhite,
        border = BorderStroke(1.5.dp, if (selected) InkDark else LineSand),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 15.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (showGreenDot) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(WhatsAppGreen),
                )
            }
            Text(
                text = label,
                color = if (selected) CardWhite else InkDark,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}
