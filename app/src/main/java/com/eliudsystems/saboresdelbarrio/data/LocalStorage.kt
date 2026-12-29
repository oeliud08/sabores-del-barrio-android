package com.eliudsystems.saboresdelbarrio.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

// Guarda favoritos e historial de pedidos en el celular sin pedir login.
// SharedPreferences es el equivalente en Android a 'localStorage' del navegador.
class LocalStorage(context: Context) {

    private val prefs = context.getSharedPreferences("sabores_del_barrio_prefs", Context.MODE_PRIVATE)

    fun loadFavoriteIds(): Set<Int> {
        val raw = prefs.getStringSet(KEY_FAVORITES, emptySet()) ?: emptySet()
        return raw.mapNotNull { it.toIntOrNull() }.toSet()
    }

    fun saveFavoriteIds(ids: Set<Int>) {
        prefs.edit()
            .putStringSet(KEY_FAVORITES, ids.map { it.toString() }.toSet())
            .apply()
    }

    fun loadOrders(): List<OrderRecord> {
        val raw = prefs.getString(KEY_ORDERS, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val cover = if (obj.isNull("coverPhoto")) null
                    else obj.optString("coverPhoto").ifBlank { null }
                    add(
                        OrderRecord(
                            id = obj.optLong("id"),
                            restaurantId = obj.optInt("restaurantId"),
                            restaurantName = obj.optString("restaurantName"),
                            coverPhoto = cover,
                            itemsSummary = obj.optString("itemsSummary"),
                            total = obj.optDouble("total", 0.0),
                            createdAtMillis = obj.optLong("createdAtMillis"),
                        ),
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveOrders(orders: List<OrderRecord>) {
        val array = JSONArray()
        // Guardamos máximo los últimos 30 pedidos para mantenerlo liviano.
        orders.take(30).forEach { order ->
            array.put(
                JSONObject().apply {
                    put("id", order.id)
                    put("restaurantId", order.restaurantId)
                    put("restaurantName", order.restaurantName)
                    put("coverPhoto", order.coverPhoto ?: JSONObject.NULL)
                    put("itemsSummary", order.itemsSummary)
                    put("total", order.total)
                    put("createdAtMillis", order.createdAtMillis)
                },
            )
        }
        prefs.edit().putString(KEY_ORDERS, array.toString()).apply()
    }

    fun loadGuestProfile(): GuestProfile {
        val raw = prefs.getString(KEY_GUEST, null) ?: return GuestProfile()
        return runCatching {
            val obj = JSONObject(raw)
            GuestProfile(
                name = obj.optString("name"),
                whatsapp = obj.optString("whatsapp"),
                fulfillment = obj.optString("fulfillment", "pickup"),
                address = obj.optString("address"),
            )
        }.getOrDefault(GuestProfile())
    }

    fun saveGuestProfile(profile: GuestProfile) {
        val obj = JSONObject().apply {
            put("name", profile.name)
            put("whatsapp", profile.whatsapp)
            put("fulfillment", profile.fulfillment)
            put("address", profile.address)
        }
        prefs.edit().putString(KEY_GUEST, obj.toString()).apply()
    }

    private companion object {
        const val KEY_FAVORITES = "favorite_restaurant_ids"
        const val KEY_ORDERS = "order_history_json"
        const val KEY_GUEST = "guest_profile_json"
    }
}
