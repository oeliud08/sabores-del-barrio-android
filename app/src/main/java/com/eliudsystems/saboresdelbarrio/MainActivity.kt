package com.eliudsystems.saboresdelbarrio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import android.graphics.Color
import com.eliudsystems.saboresdelbarrio.ui.SaboresApp
import com.eliudsystems.saboresdelbarrio.ui.theme.SaboresdelBarrioTheme

// MainActivity es el punto de entrada de una app Android (similar a main.jsx en React).
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Edge-to-edge hace que el fondo llegue detrás de la barra de estado y de navegación.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.WHITE, Color.WHITE),
        )
        setContent {
            SaboresdelBarrioTheme {
                SaboresApp()
            }
        }
    }
}