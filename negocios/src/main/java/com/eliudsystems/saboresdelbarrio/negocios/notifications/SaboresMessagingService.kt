package com.eliudsystems.saboresdelbarrio.negocios.notifications

import android.util.Log
import com.eliudsystems.saboresdelbarrio.negocios.data.NotificationPreferencesStorage
import com.eliudsystems.saboresdelbarrio.negocios.data.SessionStorage
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class SaboresMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        DeviceTokenRegistrar.savePendingToken(this, token)

        val session = SessionStorage(this).loadSession()
        if (session != null) {
            DeviceTokenRegistrar.sync(this, session.token, token)
        }

        Log.i(TAG, "Nuevo token FCM recibido")
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        val data = remoteMessage.data
        if (data["type"] != "new_order") return

        val preferences = NotificationPreferencesStorage(this).load()
        OrderNotificationManager.showOrderNotification(
            context = this,
            orderId = data["order_id"]?.toIntOrNull() ?: 0,
            customerName = data["customer_name"].orEmpty(),
            total = data["total"].orEmpty(),
            fulfillment = data["fulfillment"].orEmpty(),
            preferences = preferences,
        )
    }

    private companion object {
        const val TAG = "SaboresMessaging"
    }
}
