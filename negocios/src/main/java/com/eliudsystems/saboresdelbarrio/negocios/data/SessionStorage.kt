package com.eliudsystems.saboresdelbarrio.negocios.data

import android.content.Context

// Guarda el Token de autenticación del dueño en SharedPreferences.
// En React hacías localStorage.setItem('sabores_token', token); aquí es el equivalente nativo.
class SessionStorage(context: Context) {

    private val prefs = context.getSharedPreferences("sabores_negocios_session", Context.MODE_PRIVATE)

    fun saveSession(username: String, token: String) {
        prefs.edit()
            .putString(KEY_USERNAME, username)
            .putString(KEY_TOKEN, token)
            .apply()
    }

    fun loadSession(): AuthSession? {
        val token = prefs.getString(KEY_TOKEN, null)?.takeIf { it.isNotBlank() } ?: return null
        val username = prefs.getString(KEY_USERNAME, "").orEmpty()
        return AuthSession(username = username, token = token)
    }

    fun clearSession() {
        prefs.edit().remove(KEY_TOKEN).remove(KEY_USERNAME).apply()
    }

    private companion object {
        const val KEY_TOKEN = "sabores_token"
        const val KEY_USERNAME = "sabores_username"
    }
}
