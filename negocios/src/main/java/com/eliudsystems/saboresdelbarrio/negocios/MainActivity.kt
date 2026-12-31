package com.eliudsystems.saboresdelbarrio.negocios

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.eliudsystems.saboresdelbarrio.negocios.notifications.OrderNotificationManager
import com.eliudsystems.saboresdelbarrio.negocios.ui.NegociosApp
import com.eliudsystems.saboresdelbarrio.negocios.ui.theme.SaboresNegociosTheme

data class NotificationOpenRequest(
    val orderId: Int?,
    val receivedAt: Long = System.nanoTime(),
)

class MainActivity : ComponentActivity() {
    private var notificationOpenRequest by mutableStateOf<NotificationOpenRequest?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        notificationOpenRequest = intent.toNotificationOpenRequest()
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.WHITE, Color.WHITE),
        )
        setContent {
            SaboresNegociosTheme {
                NegociosApp(
                    notificationOpenRequest = notificationOpenRequest,
                    onNotificationOpenRequestHandled = {
                        notificationOpenRequest = null
                    },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        notificationOpenRequest = intent.toNotificationOpenRequest()
    }

    private fun Intent?.toNotificationOpenRequest(): NotificationOpenRequest? {
        if (this?.getBooleanExtra(OrderNotificationManager.EXTRA_OPEN_ORDERS, false) != true) {
            return null
        }
        val orderId = getIntExtra(OrderNotificationManager.EXTRA_ORDER_ID, 0)
            .takeIf { it > 0 }
        return NotificationOpenRequest(orderId = orderId)
    }
}
