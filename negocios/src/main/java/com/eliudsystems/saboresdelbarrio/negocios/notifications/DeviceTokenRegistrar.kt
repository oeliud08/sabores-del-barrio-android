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

    fun sync(
        context: Context,
        sessionToken: String,
        knownFcmToken: String? = null,
    ) {
        if (knownFcmToken != null) {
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
}