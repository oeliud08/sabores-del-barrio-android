package com.eliudsystems.saboresdelbarrio.ui.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.eliudsystems.saboresdelbarrio.domain.model.Restaurant
import com.eliudsystems.saboresdelbarrio.ui.theme.SaboresBackground
import com.eliudsystems.saboresdelbarrio.ui.theme.SaboresGreen
import com.eliudsystems.saboresdelbarrio.ui.theme.SaboresOrange
import com.eliudsystems.saboresdelbarrio.ui.theme.WhatsAppGreen
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

private val sampleRestaurants = listOf(
    Restaurant(1, "Antojitos Doña Mary", "Antojitos", "Chanclas, pelonas, tostadas y chalupas hechas al momento.", true, "Envío gratis en colonia"),
    Restaurant(2, "Tacos El Güero", "Tacos", "Pastor de trompo, bistec y campechanos con salsas de la casa.", true, "Envío $15 · Gratis desde $150"),
    Restaurant(3, "Alitas La Esquina", "Alitas", "Alitas y boneless búfalo, BBQ y mango habanero.", true, "Envío gratis en colonia"),
    Restaurant(4, "Cemitas La Poblana", "Cemitas", "Cemita de milanesa con quesillo, pápalo y chipotle.", true, "Envío $20 en colonia"),
    Restaurant(5, "Pozole Doña Lucha", "Pozole", "Pozole rojo de puerco y blanco de pollo. Solo fines de semana.", false, "Envío gratis en colonia"),
    Restaurant(6, "Burger Barrio", "Hamburguesas", "Hamburguesas al carbón con pan brioche y papas a la francesa.", true, "Envío $15 · Gratis desde $200")
)
private val categories = listOf(
    "Todos", "Antojitos", "Tacos", "Alitas",
    "Cemitas", "Pozole", "Hamburguesas"
)
@Composable
fun CatalogScreen(onRestaurantClick: (Restaurant) -> Unit) {
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Todos") }
    var onlyOpen by remember { mutableStateOf(false) }

    val filteredRestaurants = sampleRestaurants.filter { restaurant ->
        val matchesQuery = restaurant.name.contains(query, ignoreCase = true) ||
                restaurant.category.contains(query, ignoreCase = true) ||
                restaurant.description.contains(query, ignoreCase = true)
        val matchesCategory = selectedCategory == "Todos" ||
                restaurant.category == selectedCategory
        val matchesOpen = !onlyOpen || restaurant.isOpen
        matchesQuery && matchesCategory && matchesOpen
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        CatalogHeader()
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Buscar tacos, alitas, pelonas...") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { category ->
                FilterChip(
                    selected = selectedCategory == category,
                    onClick = { selectedCategory = category },
                    label = { Text(category) }
                )
            }
            FilterChip(
                selected = onlyOpen,
                onClick = { onlyOpen = !onlyOpen },
                label = { Text("Abiertos ahora") }
            )
        }
        if (filteredRestaurants.isEmpty()) {
            Text(
                text = "No encontramos negocios con ese filtro.",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(16.dp)
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredRestaurants, key = { it.id }) { restaurant ->
                    RestaurantCard(restaurant, onClick = { onRestaurantClick(restaurant) })
                }
            }
        }
    }
}

@Composable
private fun CatalogHeader() {
    Surface(color = SaboresGreen, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "Sabores del Barrio",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = SaboresBackground
            )
            Text(
                text = "Real Castilla · Pedidos por WhatsApp",
                style = MaterialTheme.typography.bodyMedium,
                color = SaboresBackground
            )
        }
    }
}

@Composable
private fun RestaurantCard(restaurant: Restaurant, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = restaurant.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = if (restaurant.isOpen) "Abierto" else "Cerrado",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (restaurant.isOpen) WhatsAppGreen else SaboresOrange
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = restaurant.category,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = restaurant.description,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = restaurant.deliveryText,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}