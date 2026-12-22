package com.eliudsystems.saboresdelbarrio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.eliudsystems.saboresdelbarrio.ui.catalog.CatalogScreen
import com.eliudsystems.saboresdelbarrio.ui.theme.SaboresdelBarrioTheme
import com.eliudsystems.saboresdelbarrio.ui.catalog.CatalogScreen
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.eliudsystems.saboresdelbarrio.domain.model.Restaurant
import com.eliudsystems.saboresdelbarrio.ui.detail.DetailScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SaboresdelBarrioTheme {
                var selectedRestaurant by remember {
                    mutableStateOf<Restaurant?>(null)
                }
                val restaurant = selectedRestaurant
                if (restaurant == null) {
                    CatalogScreen(onRestaurantClick = { selectedRestaurant = it })
                } else {
                    DetailScreen(
                        restaurant = restaurant,
                        onBack = { selectedRestaurant = null }
                    )
                }
            }
        }
    }
}
