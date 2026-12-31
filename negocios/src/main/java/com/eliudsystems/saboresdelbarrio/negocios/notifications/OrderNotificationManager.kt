package com.eliudsystems.saboresdelbarrio.negocios.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.eliudsystems.saboresdelbarrio.negocios.MainActivity
import com.eliudsystems.saboresdelbarrio.negocios.R
import com.eliudsystems.saboresdelbarrio.negocios.data.NotificationPreferences

object OrderNotificationManager {

    private const val TEST_NOTIFICATION_ID = 1001

    const val EXTRA_OPEN_ORDERS = "open_orders"
    const val EXTRA_ORDER_ID = "order_id"

    fun showTestNotification(
        context: Context,
        preferences: NotificationPreferences,
    ): Boolean {
        val title: String
        val body: String
        if (preferences.showDetailsEnabled) {
            title = "Nuevo pedido de prueba #0000"
            body = "Cliente de prueba · $0 · Entrega a domicilio"
        } else {
            title = "Tienes un pedido nuevo"
            body = "Abre Sabores Negocios para verlo."
        }

        return showNotification(
            context = context,
            notificationId = TEST_NOTIFICATION_ID,
            title = title,
            body = body,
            preferences = preferences,
            orderId = null,
        )
    }

    fun showOrderNotification(
        context: Context,
        orderId: Int,
        customerName: String,
        total: String,
        fulfillment: String,
        preferences: NotificationPreferences,
    ): Boolean {
        val title: String
        val body: String
        if (preferences.showDetailsEnabled) {
            title = "Nuevo pedido #$orderId"
            body = listOf(customerName, total, fulfillment)
                .filter { it.isNotBlank() }
                .joinToString(" · ")
        } else {
            title = "Tienes un pedido nuevo"
            body = "Abre Sabores Negocios para verlo."
        }

        return showNotification(
            context = context,
            notificationId = 2000 + orderId,
            title = title,
            body = body,
            preferences = preferences,
            orderId = orderId,
        )
    }

    private fun showNotification(
        context: Context,
        notificationId: Int,
        title: String,
        body: String,
        preferences: NotificationPreferences,
        orderId: Int?,
    ): Boolean {
        if (!preferences.newOrdersEnabled) return false

        val channelId = createChannel(context, preferences)
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_OPEN_ORDERS, true)
            orderId?.let { putExtra(EXTRA_ORDER_ID, it) }
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notification_sabores)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setColor(0xFF0A5C3F.toInt())

        appLogoBitmap(context)?.let { builder.setLargeIcon(it) }

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            if (preferences.soundEnabled) {
                builder.setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION))
            }
            if (preferences.vibrationEnabled) {
                builder.setVibrate(longArrayOf(0, 250, 150, 250))
            }
        }

        return try {
            NotificationManagerCompat.from(context).notify(notificationId, builder.build())
            true
        } catch (_: SecurityException) {
            false
        }
    }

    private fun createChannel(
        context: Context,
        preferences: NotificationPreferences,
    ): String {
        val channelId = when {
            preferences.soundEnabled && preferences.vibrationEnabled ->
                "new_orders_sound_vibration"
            preferences.soundEnabled -> "new_orders_sound"
            preferences.vibrationEnabled -> "new_orders_vibration"
            else -> "new_orders_silent"
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Pedidos nuevos",
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description = "Avisos cuando un restaurante recibe un pedido nuevo."
                enableVibration(preferences.vibrationEnabled)
                if (preferences.vibrationEnabled) {
                    vibrationPattern = longArrayOf(0, 250, 150, 250)
                }
                if (preferences.soundEnabled) {
                    val sound = RingtoneManager.getDefaultUri(
                        RingtoneManager.TYPE_NOTIFICATION,
                    )
                    val audioAttributes = AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                    setSound(sound, audioAttributes)
                } else {
                    setSound(null, null)
                }
            }
            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }

        return channelId
    }

    private fun appLogoBitmap(context: Context): Bitmap? {
        val drawable = ContextCompat.getDrawable(context, R.mipmap.ic_launcher) ?: return null
        val bitmap = Bitmap.createBitmap(192, 192, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap
    }
}
