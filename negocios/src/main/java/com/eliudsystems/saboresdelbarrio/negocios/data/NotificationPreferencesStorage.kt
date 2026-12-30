package com.eliudsystems.saboresdelbarrio.negocios.data

import android.content.Context

data class NotificationPreferences(
    val newOrdersEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val showDetailsEnabled: Boolean = true,
)

// Preferencias locales de este teléfono. No se comparten entre restaurantes
// ni se borran al cerrar sesión.
class NotificationPreferencesStorage(context: Context) {

    private val prefs = context.getSharedPreferences(
        "sabores_negocios_notifications",
        Context.MODE_PRIVATE,
    )

    fun load(): NotificationPreferences {
        return NotificationPreferences(
            newOrdersEnabled = prefs.getBoolean(KEY_NEW_ORDERS, true),
            soundEnabled = prefs.getBoolean(KEY_SOUND, true),
            vibrationEnabled = prefs.getBoolean(KEY_VIBRATION, true),
            showDetailsEnabled = prefs.getBoolean(KEY_SHOW_DETAILS, true),
        )
    }

    fun setNewOrdersEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_NEW_ORDERS, enabled).commit()
    }

    fun setSoundEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SOUND, enabled).commit()
    }

    fun setVibrationEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_VIBRATION, enabled).commit()
    }

    fun setShowDetailsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SHOW_DETAILS, enabled).commit()
    }

    private companion object {
        const val KEY_NEW_ORDERS = "new_orders_enabled"
        const val KEY_SOUND = "sound_enabled"
        const val KEY_VIBRATION = "vibration_enabled"
        const val KEY_SHOW_DETAILS = "show_details_enabled"
    }
}