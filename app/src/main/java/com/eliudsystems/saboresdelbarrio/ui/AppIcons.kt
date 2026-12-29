package com.eliudsystems.saboresdelbarrio.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

// Íconos vectoriales ligeros dibujados a partir de los SVG de tu prototipo HTML.
// Así no dependemos de la librería gigante de material-icons-extended y la app queda muy liviana.
object AppIcons {

    val Home: ImageVector by lazy {
        strokeIcon("Home") {
            moveTo(3f, 10.5f); lineTo(12f, 3f); lineTo(21f, 10.5f)
            moveTo(5f, 9.5f); lineTo(5f, 21f); lineTo(19f, 21f); lineTo(19f, 9.5f)
            moveTo(9.5f, 21f); lineTo(9.5f, 15f); lineTo(14.5f, 15f); lineTo(14.5f, 21f)
        }
    }

    val Compass: ImageVector by lazy {
        ImageVector.Builder(
            name = "Compass",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.1f,
            ) {
                moveTo(12f, 2.5f)
                arcTo(9.5f, 9.5f, 0f, true, true, 11.99f, 2.5f)
                close()
            }
            path(fill = SolidColor(Color.Black)) {
                moveTo(15.5f, 8.5f); lineTo(13.5f, 13.5f); lineTo(8.5f, 15.5f); lineTo(10.5f, 10.5f); close()
            }
        }.build()
    }

    val HeartOutline: ImageVector by lazy {
        strokeIcon("HeartOutline") {
            moveTo(12f, 20.5f)
            curveTo(6f, 16.5f, 3f, 13.3f, 3f, 9.6f)
            curveTo(3f, 6.8f, 5.2f, 4.5f, 8f, 4.5f)
            curveTo(9.7f, 4.5f, 11.2f, 5.4f, 12f, 6.7f)
            curveTo(12.8f, 5.4f, 14.3f, 4.5f, 16f, 4.5f)
            curveTo(18.8f, 4.5f, 21f, 6.8f, 21f, 9.6f)
            curveTo(21f, 13.3f, 18f, 16.5f, 12f, 20.5f)
            close()
        }
    }

    val HeartFilled: ImageVector by lazy {
        fillIcon("HeartFilled") {
            moveTo(12f, 20.5f)
            curveTo(6f, 16.5f, 3f, 13.3f, 3f, 9.6f)
            curveTo(3f, 6.8f, 5.2f, 4.5f, 8f, 4.5f)
            curveTo(9.7f, 4.5f, 11.2f, 5.4f, 12f, 6.7f)
            curveTo(12.8f, 5.4f, 14.3f, 4.5f, 16f, 4.5f)
            curveTo(18.8f, 4.5f, 21f, 6.8f, 21f, 9.6f)
            curveTo(21f, 13.3f, 18f, 16.5f, 12f, 20.5f)
            close()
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

    val Search: ImageVector by lazy {
        strokeIcon("Search", width = 2.4f) {
            moveTo(18f, 11f)
            arcTo(7f, 7f, 0f, true, true, 17.99f, 10.99f)
            close()
            moveTo(20f, 20f); lineTo(16.2f, 16.2f)
        }
    }

    val Pin: ImageVector by lazy {
        fillIcon("Pin", pathFillType = PathFillType.EvenOdd) {
            moveTo(12f, 22f)
            reflectiveCurveTo(19f, 15.9f, 19f, 10f)
            arcTo(7f, 7f, 0f, true, false, 5f, 10f)
            curveTo(5f, 15.9f, 12f, 22f, 12f, 22f)
            close()
            moveTo(12f, 6.5f)
            arcTo(3.5f, 3.5f, 0f, true, true, 11.99f, 6.5f)
            close()
        }
    }

    val Clock: ImageVector by lazy {
        strokeIcon("Clock", width = 2.2f) {
            moveTo(21f, 12f)
            arcTo(9f, 9f, 0f, true, true, 20.99f, 11.99f)
            close()
            moveTo(12f, 7f); lineTo(12f, 12f); lineTo(15.5f, 14f)
        }
    }

    val Back: ImageVector by lazy {
        strokeIcon("Back", width = 2.6f) {
            moveTo(15f, 5f); lineTo(8f, 12f); lineTo(15f, 19f)
        }
    }

    val Check: ImageVector by lazy {
        strokeIcon("Check", width = 2.6f) {
            moveTo(4.5f, 12.5f); lineTo(9.5f, 17.5f); lineTo(19.5f, 6.5f)
        }
    }

    val Close: ImageVector by lazy {
        strokeIcon("Close", width = 2.4f) {
            moveTo(6f, 6f); lineTo(18f, 18f)
            moveTo(18f, 6f); lineTo(6f, 18f)
        }
    }

    val Add: ImageVector by lazy {
        strokeIcon("Add", width = 2.6f) {
            moveTo(12f, 5f); lineTo(12f, 19f)
            moveTo(5f, 12f); lineTo(19f, 12f)
        }
    }

    val Remove: ImageVector by lazy {
        strokeIcon("Remove", width = 2.6f) {
            moveTo(5f, 12f); lineTo(19f, 12f)
        }
    }

    val WhatsApp: ImageVector by lazy {
        fillIcon("WhatsApp") {
            moveTo(12f, 2f)
            arcTo(10f, 10f, 0f, false, false, 3.4f, 17.1f)
            lineTo(2f, 22f)
            lineTo(7f, 20.7f)
            arcTo(10f, 10f, 0f, true, false, 12f, 2f)
            close()
            moveTo(17.2f, 16.2f)
            curveTo(17f, 16.8f, 15.9f, 17.4f, 15.4f, 17.4f)
            curveTo(14.9f, 17.5f, 14.4f, 17.6f, 12f, 16.7f)
            curveTo(9.1f, 15.5f, 7.3f, 12.6f, 7.1f, 12.4f)
            curveTo(7f, 12.2f, 6f, 10.9f, 6f, 9.5f)
            reflectiveCurveTo(6.7f, 7.5f, 7f, 7.2f)
            curveTo(7.2f, 6.9f, 7.5f, 6.9f, 7.7f, 6.9f)
            lineTo(8.2f, 6.9f)
            curveTo(8.4f, 6.9f, 8.6f, 6.9f, 8.8f, 7.4f)
            lineTo(9.7f, 9.5f)
            curveTo(9.8f, 9.7f, 9.8f, 9.9f, 9.7f, 10.1f)
            lineTo(9.3f, 10.7f)
            lineTo(8.9f, 11.2f)
            curveTo(8.8f, 11.3f, 8.6f, 11.5f, 8.8f, 11.8f)
            curveTo(9f, 12.1f, 9.6f, 13.1f, 10.5f, 13.9f)
            curveTo(11.7f, 15f, 12.7f, 15.3f, 13f, 15.5f)
            curveTo(13.3f, 15.6f, 13.5f, 15.6f, 13.7f, 15.4f)
            lineTo(14.7f, 14.2f)
            curveTo(14.9f, 13.9f, 15.1f, 14f, 15.4f, 14.1f)
            lineTo(17.5f, 15.1f)
            curveTo(17.8f, 15.3f, 18f, 15.4f, 18.1f, 15.5f)
            curveTo(18.1f, 15.6f, 18.1f, 16.2f, 17.2f, 16.2f)
            close()
        }
    }

    val Refresh: ImageVector by lazy {
        strokeIcon("Refresh", width = 2.2f) {
            moveTo(20f, 12f)
            arcTo(8f, 8f, 0f, true, true, 17.6f, 6.3f)
            moveTo(20f, 4f); lineTo(20f, 8.5f); lineTo(15.5f, 8.5f)
        }
    }

    private fun strokeIcon(
        name: String,
        width: Float = 2.1f,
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
        strokeLineWidth = width,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
        pathBuilder = block,
    ).build()

    private fun fillIcon(
        name: String,
        pathFillType: PathFillType = PathFillType.NonZero,
        block: androidx.compose.ui.graphics.vector.PathBuilder.() -> Unit,
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).path(
        fill = SolidColor(Color.Black),
        pathFillType = pathFillType,
        pathBuilder = block,
    ).build()
}
