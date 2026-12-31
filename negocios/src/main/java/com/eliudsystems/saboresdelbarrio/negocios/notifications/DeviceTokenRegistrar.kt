package com.eliudsystems.saboresdelbarrio.negocios.notifications

import android.content.Context
import android.util.Log
import com.eliudsystems.saboresdelbarrio.negocios.data.OwnerApiService
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object DeviceTokenRegistrar {

    private const val TAG = "DeviceTokenRegistrar"
    private const val PREFS_NAME = "sabores_negocios_firebase"
    private const val KEY_PENDING_FCM_TOKEN = "pending_fcm_token"

    fun sync(
        context: Context,
        sessionToken: String,
        knownFcmToken: String? = null,
    ) {
        if (knownFcmToken != null) {
            savePendingToken(context, knownFcmToken)
            register(sessionToken, knownFcmToken)
            return
        }

        FirebaseMessaging.getInstance().token
            .addOnCompleteListener { task ->
                if (!task.isSuccessful) {
                    Log.w(TAG, "No se pudo obtener el token FCM", task.exception)
                    return@addOnCompleteListener
                }

                val fcmToken = task.result
                savePendingToken(context, fcmToken)
                register(sessionToken, fcmToken)
            }
    }

    fun unregister(context: Context, sessionToken: String) {
        val pendingToken = context
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_PENDING_FCM_TOKEN, null)

        if (!pendingToken.isNullOrBlank()) {
            unregister(sessionToken, pendingToken)
            return
        }

        FirebaseMessaging.getInstance().token
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    unregister(sessionToken, task.result)
                } else {
                    Log.w(TAG, "No se pudo obtener el token FCM para desactivarlo", task.exception)
                }
            }
    }

    fun savePendingToken(context: Context, fcmToken: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_PENDING_FCM_TOKEN, fcmToken)
            .apply()
    }

    private fun register(sessionToken: String, fcmToken: String) {
        CoroutineScope(Dispatchers.IO).launch {
            runCatching {
                OwnerApiService.registerDeviceToken(sessionToken, fcmToken)
            }.onSuccess {
                Log.i(TAG, "Teléfono registrado para notificaciones")
            }.onFailure { error ->
                Log.w(TAG, "No se pudo registrar el teléfono", error)
            }
        }
    }

    private fun unregister(sessionToken: String, fcmToken: String) {
        CoroutineScope(Dispatchers.IO).launch {
            runCatching {
                OwnerApiService.unregisterDeviceToken(sessionToken, fcmToken)
            }.onSuccess {
                Log.i(TAG, "Teléfono desactivado para notificaciones")
            }.onFailure { error ->
                Log.w(TAG, "No se pudo desactivar el teléfono", error)
            }
        }
    }
}
