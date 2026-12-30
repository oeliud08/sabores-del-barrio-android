package com.eliudsystems.saboresdelbarrio.negocios.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

// Íconos ligeros para la barra inferior y acciones rápidas de App Negocios.
object NegociosIcons {

    val Chart: ImageVector by lazy {
        strokeIcon("Chart") {
            moveTo(4f, 20f); lineTo(4f, 10f)
            moveTo(10f, 20f); lineTo(10f, 4f)
            moveTo(16f, 20f); lineTo(16f, 12f)
            moveTo(22f, 20f); lineTo(2f, 20f)
        }
    }

    val MenuList: ImageVector by lazy {
        strokeIcon("MenuList") {
            moveTo(8f, 6f); lineTo(21f, 6f)
            moveTo(8f, 12f); lineTo(21f, 12f)
            moveTo(8f, 18f); lineTo(21f, 18f)
            moveTo(4f, 6f); lineTo(4.01f, 6f)
            moveTo(4f, 12f); lineTo(4.01f, 12f)
            moveTo(4f, 18f); lineTo(4.01f, 18f)
        }
    }

    val Receipt: ImageVector by lazy {
        strokeIcon("Receipt") {
            moveTo(6f, 3f); lineTo(18f, 3f); lineTo(18f, 21f)
            lineTo(16f, 19.4f); lineTo(14f, 21f); lineTo(12f, 19.4f)
            lineTo(10f, 21f); lineTo(8f, 19.4f); lineTo(6f, 21f); close()
            moveTo(9f, 8f); lineTo(15f, 8f)
            moveTo(9f, 12f); lineTo(15f, 12f)
        }
    }

    val Store: ImageVector by lazy {
        strokeIcon("Store") {
            moveTo(4f, 10f); lineTo(4f, 20f); lineTo(20f, 20f); lineTo(20f, 10f)
            moveTo(3f, 6.5f); lineTo(4.6f, 3f); lineTo(19.4f, 3f); lineTo(21f, 6.5f)
            lineTo(3f, 6.5f)
            moveTo(9.5f, 20f); lineTo(9.5f, 15f); lineTo(14.5f, 15f); lineTo(14.5f, 20f)
        }
    }

    val Settings: ImageVector by lazy {
        strokeIcon("Settings") {
            moveTo(12f, 9f)
            arcTo(3f, 3f, 0f, true, true, 12f, 15f)
            arcTo(3f, 3f, 0f, true, true, 12f, 9f)

            moveTo(12f, 3f); lineTo(12f, 5.5f)
            moveTo(12f, 18.5f); lineTo(12f, 21f)
            moveTo(3f, 12f); lineTo(5.5f, 12f)
            moveTo(18.5f, 12f); lineTo(21f, 12f)

            moveTo(5.6f, 5.6f); lineTo(7.4f, 7.4f)
            moveTo(16.6f, 16.6f); lineTo(18.4f, 18.4f)
            moveTo(18.4f, 5.6f); lineTo(16.6f, 7.4f)
            moveTo(7.4f, 16.6f); lineTo(5.6f, 18.4f)
        }
    }

    val Refresh: ImageVector by lazy {
        strokeIcon("Refresh") {
            moveTo(20f, 12f)
            arcTo(8f, 8f, 0f, true, true, 17.6f, 6.3f)
            moveTo(20f, 4f); lineTo(20f, 8.5f); lineTo(15.5f, 8.5f)
        }
    }

    val WhatsApp: ImageVector by lazy {
        ImageVector.Builder(
            name = "WhatsApp",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).path(fill = SolidColor(Color.Black)) {
            moveTo(12f, 2f)
            arcTo(10f, 10f, 0f, false, false, 3.4f, 17.1f)
            lineTo(2f, 22f)
            lineTo(7f, 20.7f)
            arcTo(10f, 10f, 0f, true, false, 12f, 2f)
            close()
        }.build()
    }

    private fun strokeIcon(
        name: String,
        block: androidx.compose.ui.graphics.vector.PathBuilder.() -> Unit,
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).path(
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2.1f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
        pathBuilder = block,
    ).build()
}
