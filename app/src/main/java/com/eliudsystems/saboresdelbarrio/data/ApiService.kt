package com.eliudsystems.saboresdelbarrio.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

// Cliente HTTP sencillo que consume tu MISMO backend Django que ya usa la web.
// No necesita librerías pesadas: usa HttpURLConnection + org.json incluidos en Android.
object ApiService {

    private const val BASE_URL = "https://saboresdelbarrio.pythonanywhere.com/api"

    // 'suspend fun' = función asíncrona (como 'async function' en JS).
    // Se ejecuta en Dispatchers.IO para no congelar la pantalla mientras descarga datos.
    suspend fun fetchRestaurants(): List<Restaurant> = withContext(Dispatchers.IO) {
        val url = URL("$BASE_URL/restaurants/")
        val connection = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 12_000
            readTimeout = 12_000
            setRequestProperty("Accept", "application/json")
        }

        try {
            val code = connection.responseCode
            if (code !in 200..299) {
                throw IllegalStateException("El servidor respondió con código $code")
            }
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            parseRestaurants(JSONArray(body))
        } finally {
            connection.disconnect()
        }
    }

    // Registra eventos anónimos para el Panel del restaurante (igual que en React):
    // "detail_view", "whatsapp_click" o "order_intent".
    // Si falla el internet, no bloquea el pedido del usuario.
    suspend fun trackEvent(
        restaurantId: Int,
        eventType: String,
        items: List<CartItem> = emptyList(),
    ) = withContext(Dispatchers.IO) {
        runCatching {
            val url = URL("$BASE_URL/restaurants/$restaurantId/events/")
            val payload = JSONObject().apply {
                put("type", eventType)
                if (items.isNotEmpty()) {
                    val itemsArray = JSONArray()
                    items.forEach { cartItem ->
                        itemsArray.put(
                            JSONObject().apply {
                                put("menu_item_id", cartItem.item.id)
                                put("quantity", cartItem.quantity)
                            },
                        )
                    }
                    put("items", itemsArray)
                }
            }
            val connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                connectTimeout = 8_000
                readTimeout = 8_000
                setRequestProperty("Content-Type", "application/json")
            }
            try {
                connection.outputStream.bufferedWriter().use { writer ->
                    writer.write(payload.toString())
                }
                connection.responseCode // Dispara la petición
            } finally {
                connection.disconnect()
            }
        }
    }

    // Crea el pedido real en Django justo antes de abrir WhatsApp.
    // Así el restaurante lo recibe en WhatsApp y también en Pedidos.
    suspend fun createOrder(
        restaurantId: Int,
        items: List<CartItem>,
        customerName: String,
        customerWhatsapp: String,
        fulfillment: String,
        deliveryAddress: String,
        note: String,
    ): Int? = withContext(Dispatchers.IO) {
        runCatching {
            val payload = JSONObject().apply {
                put("source", "android")
                put("customer_name", customerName.trim())
                put("customer_whatsapp", customerWhatsapp.trim())
                put("fulfillment", fulfillment)
                put("delivery_address", deliveryAddress.trim())
                put("note", note.trim())
                put(
                    "items",
                    JSONArray().apply {
                        items.forEach { cartItem ->
                            put(
                                JSONObject().apply {
                                    put("menu_item_id", cartItem.item.id)
                                    put("quantity", cartItem.quantity)
                                },
                            )
                        }
                    },
                )
            }
            val connection = (
                URL("$BASE_URL/restaurants/$restaurantId/orders/")
                    .openConnection() as HttpURLConnection
                ).apply {
                requestMethod = "POST"
                doOutput = true
                connectTimeout = 8_000
                readTimeout = 8_000
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Accept", "application/json")
            }
            try {
                connection.outputStream.bufferedWriter().use { writer ->
                    writer.write(payload.toString())
                }
                val code = connection.responseCode
                if (code !in 200..299) return@runCatching null
                val body = connection.inputStream.bufferedReader().use { it.readText() }
                JSONObject(body).optInt("id").takeIf { it > 0 }
            } finally {
                connection.disconnect()
            }
        }.getOrNull()
    }

    // Convierte el JSON del backend en objetos Kotlin seguros.
    private fun parseRestaurants(array: JSONArray): List<Restaurant> {
        val result = mutableListOf<Restaurant>()
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)

            val photosArray = obj.optJSONArray("photos") ?: JSONArray()
            val photos = buildList {
                for (p in 0 until photosArray.length()) {
                    val url = photosArray.optString(p).trim()
                    if (url.isNotEmpty()) add(url)
                }
            }

            val menuArray = obj.optJSONArray("menu_items") ?: JSONArray()
            val menuItems = buildList {
                for (m in 0 until menuArray.length()) {
                    val itemObj = menuArray.getJSONObject(m)
                    val rawImage = if (itemObj.isNull("image")) null
                    else itemObj.optString("image").trim().ifEmpty { null }

                    add(
                        MenuItem(
                            id = itemObj.optInt("id"),
                            name = itemObj.optString("name"),
                            description = itemObj.optString("description"),
                            price = itemObj.optString("price").toDoubleOrNull()
                                ?: itemObj.optDouble("price", 0.0),
                            imageUrl = rawImage,
                            isDailySpecial = itemObj.optBoolean("is_daily_special", false),
                            isAvailable = itemObj.optBoolean("is_available", true),
                            isSoldOut = itemObj.optBoolean("is_sold_out", false),
                        ),
                    )
                }
            }

            result += Restaurant(
                id = obj.optInt("id"),
                name = obj.optString("name"),
                description = obj.optString("description"),
                category = obj.optString("category").ifBlank { "Antojitos" },
                address = obj.optString("address"),
                latitude = if (obj.isNull("latitude")) null else obj.optString("latitude").toDoubleOrNull(),
                longitude = if (obj.isNull("longitude")) null else obj.optString("longitude").toDoubleOrNull(),
                locationLabel = obj.optString("location_label"),
                photos = photos,
                whatsapp = obj.optString("whatsapp"),
                opensAt = obj.optString("opens_at"),
                closesAt = obj.optString("closes_at"),
                days = obj.optString("days"),
                deliveryInfo = obj.optString("delivery_info"),
                paymentMethods = obj.optString("payment_methods"),
                isOpen = obj.optBoolean("is_open", false),
                menuItems = menuItems,
            )
        }
        return result
    }
}
