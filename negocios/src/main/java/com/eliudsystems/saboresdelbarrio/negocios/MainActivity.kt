package com.eliudsystems.saboresdelbarrio.negocios

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.eliudsystems.saboresdelbarrio.negocios.ui.NegociosApp
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.SaboresNegociosTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.WHITE, Color.WHITE),
        )
        setContent {
            SaboresNegociosTheme {
                NegociosApp()
            }
        }
    }
}
