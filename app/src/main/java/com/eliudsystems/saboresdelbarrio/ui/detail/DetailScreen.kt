package com.eliudsystems.saboresdelbarrio.ui.detail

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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.eliudsystems.saboresdelbarrio.domain.model.MenuItem
import com.eliudsystems.saboresdelbarrio.domain.model.Restaurant
import com.eliudsystems.saboresdelbarrio.ui.theme.SaboresBackground
import com.eliudsystems.saboresdelbarrio.ui.theme.SaboresGreen
import com.eliudsystems.saboresdelbarrio.ui.theme.SaboresOrange
import com.eliudsystems.saboresdelbarrio.ui.theme.WhatsAppGreen

private val sampleMenus: Map<Int, List<MenuItem>> = mapOf(
    1 to listOf(
        MenuItem(1, "Chalupas poblanas (orden de 6)", "Verdes o rojas, con pollo deshebrado y cebolla", 55),
        MenuItem(2, "Pelona de pata", "Pan de agua, pata, lechuga, crema y salsa", 45),
        MenuItem(3, "Chancla de tinga", "Bañada en adobo, con cebolla y aguacate", 50)
    ),
    2 to listOf(
        MenuItem(1, "Taco al pastor", "Con piña, cebolla y cilantro", 18),
        MenuItem(2, "Taco de bistec", "Bistec a la plancha, cebolla asada", 22),
        MenuItem(3, "Campechano", "Pastor + bistec + queso", 28)
    ),
    3 to listOf(
        MenuItem(1, "Alitas búfalo (10 pzas)", "Con apio, zanahoria y ranch", 120),
        MenuItem(2, "Boneless BBQ (12 pzas)", "Bañados en BBQ ahumada", 115),
        MenuItem(3, "Alitas mango habanero (10)", "Dulces y picosas, las de la casa", 125)
    ),
    4 to listOf(
        MenuItem(1, "Cemita de milanesa", "Quesillo, pápalo, chipotle y aguacate", 75),
        MenuItem(2, "Cemita de pata", "Pata, quesillo y rajas", 70),
        MenuItem(3, "Cemita cubana", "Milanesa, jamón, quesillo y huevo", 95)
    ),
    5 to listOf(
        MenuItem(1, "Pozole rojo grande", "Puerco, maíz cacahuazintle, lechuga y rábano", 95),
        MenuItem(2, "Pozole blanco de pollo", "Con aguacate y orégano", 90),
        MenuItem(3, "Tostadas de pata (2)", "Crema, queso y salsa verde", 45)
    ),
    6 to listOf(
        MenuItem(1, "Clásica al carbón", "Carne 150 g, queso, lechuga y jitomate", 85),
        MenuItem(2, "Doble queso y tocino", "Doble carne, tocino crujiente", 130),
        MenuItem(3, "Hawaiana", "Piña asada, jamón y queso", 105)
    )
)

@Composable
fun DetailScreen(restaurant: Restaurant, onBack: () -> Unit) {
    val menu = sampleMenus[restaurant.id].orEmpty()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(color = SaboresGreen, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(20.dp)) {
                TextButton(onClick = onBack) {
                    Text(text = "← Volver", color = SaboresBackground)
                }
                Text(
                    text = restaurant.name,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = SaboresBackground
                )
                Text(
                    text = restaurant.category + " · " + restaurant.deliveryText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SaboresBackground
                )
                Text(
                    text = if (restaurant.isOpen) "Abierto ahora" else "Cerrado",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (restaurant.isOpen) WhatsAppGreen else SaboresOrange
                )
            }
        }
        Text(
            text = "Menú",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        )
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(menu, key = { it.id }) { item ->
                MenuItemCard(item)
            }
        }
    }
}

@Composable
private fun MenuItemCard(item: MenuItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(modifier = Modifier.padding(16.dp)) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = item.description,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Text(
                text = "$" + item.price,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}