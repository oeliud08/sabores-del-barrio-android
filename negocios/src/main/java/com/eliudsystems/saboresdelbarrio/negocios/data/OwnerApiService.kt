package com.eliudsystems.saboresdelbarrio.negocios.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale
import java.net.HttpURLConnection
import java.net.URL

// Cliente HTTP para los endpoints privados de Django usados por App Negocios.
// Usa el header "Authorization: Token <token>" exactamente igual que frontend-restaurante/src/services/api.js.
object OwnerApiService {

    private const val BASE_URL = "https://saboresdelbarrio.pythonanywhere.com/api"

    suspend fun login(email: String, password: String): AuthSession {
        val body = JSONObject().apply {
            put("email", email.trim().lowercase())
            put("password", password)
        }
        val response = request("POST", "/accounts/login/", body = body)
        val json = JSONObject(response)
        return AuthSession(
            username = json.optString("username"),
            token = json.optString("token"),
        )
    }

    suspend fun register(username: String, email: String, password: String): String {
        val body = JSONObject().apply {
            put("username", username.trim())
            put("email", email.trim().lowercase())
            put("password", password)
        }
        val response = request("POST", "/accounts/register/", body = body)
        return JSONObject(response).optString(
            "message",
            "Cuenta creada. Revisa tu correo para confirmar tu registro.",
        )
    }

    suspend fun requestPasswordReset(email: String): String {
        val body = JSONObject().apply {
            put("email", email.trim())
        }
        val response = request("POST", "/accounts/password-reset/request/", body = body)
        return JSONObject(response).optString(
            "message",
            "Si el correo está registrado, te enviamos un enlace de recuperación.",
        )
    }

    suspend fun resendVerification(email: String): String {
        val body = JSONObject().apply {
            put("email", email.trim().lowercase())
        }
        val response = request("POST", "/accounts/resend-verification/", body = body)
        return JSONObject(response).optString(
            "message",
            "Si el correo está registrado y pendiente de confirmar, te enviamos un nuevo enlace.",
        )
    }

    suspend fun getMyRestaurant(token: String): OwnerRestaurant {
        val response = request("GET", "/restaurants/my/", token = token)
        return parseRestaurant(JSONObject(response))
    }

    suspend fun getMyStats(token: String): OwnerStats {
        val response = request("GET", "/restaurants/my/stats/", token = token)
        val json = JSONObject(response)
        val top = json.optJSONObject("top_dish")?.let {
            TopDish(name = it.optString("name"), quantity = it.optInt("quantity"))
        }
        return OwnerStats(
            days = json.optInt("days", 7),
            detailViews = json.optInt("detail_views", 0),
            whatsappClicks = json.optInt("whatsapp_clicks", 0),
            orderIntents = json.optInt("order_intents", 0),
            topDish = top,
        )
    }

    suspend fun getMyOrders(token: String): List<OwnerOrder> {
        val response = request("GET", "/restaurants/my/orders/", token = token)
        val array = JSONArray(response)
        return buildList {
            for (i in 0 until array.length()) {
                add(parseOrder(array.getJSONObject(i)))
            }
        }
    }

    suspend fun registerDeviceToken(
        sessionToken: String,
        fcmToken: String,
    ) {
        val body = JSONObject().apply {
            put("token", fcmToken)
            put("platform", "android")
        }
        request(
            "POST",
            "/restaurants/my/device-token/",
            token = sessionToken,
            body = body,
        )
    }

    suspend fun unregisterDeviceToken(
        sessionToken: String,
        fcmToken: String,
    ) {
        val body = JSONObject().apply {
            put("token", fcmToken)
        }
        request(
            "DELETE",
            "/restaurants/my/device-token/",
            token = sessionToken,
            body = body,
        )
    }

    suspend fun updateOrderStatus(
        token: String,
        orderId: Int,
        status: String,
    ): OwnerOrder {
        val body = JSONObject().apply { put("status", status) }
        val response = request(
            "PATCH",
            "/restaurants/my/orders/$orderId/",
            token = token,
            body = body,
        )
        return parseOrder(JSONObject(response))
    }

    private fun parseOrder(json: JSONObject): OwnerOrder {
        val itemsArray = json.optJSONArray("items") ?: JSONArray()
        val items = buildList {
            for (i in 0 until itemsArray.length()) {
                val item = itemsArray.getJSONObject(i)
                add(
                    OwnerOrderItem(
                        id = item.optInt("id"),
                        name = item.optString("name"),
                        unitPrice = item.optString("unit_price").toDoubleOrNull()
                            ?: item.optDouble("unit_price", 0.0),
                        quantity = item.optInt("quantity"),
                        lineTotal = item.optString("line_total").toDoubleOrNull()
                            ?: item.optDouble("line_total", 0.0),
                    ),
                )
            }
        }
        return OwnerOrder(
            id = json.optInt("id"),
            customerName = json.optString("customer_name"),
            customerWhatsapp = json.optString("customer_whatsapp"),
            fulfillment = json.optString("fulfillment", "pickup"),
            deliveryAddress = json.optString("delivery_address"),
            note = json.optString("note"),
            status = json.optString("status", "new"),
            statusLabel = json.optString("status_label", "Nuevo"),
            source = json.optString("source"),
            total = json.optString("total").toDoubleOrNull()
                ?: json.optDouble("total", 0.0),
            items = items,
            createdAt = json.optString("created_at"),
        )
    }

    // PATCH solo con is_open para no disparar el candado de ubicación del backend.
    suspend fun setRestaurantOpen(token: String, isOpen: Boolean): OwnerRestaurant {
        val body = JSONObject().apply { put("is_open", isOpen) }
        val response = request("PATCH", "/restaurants/my/", token = token, body = body)
        return parseRestaurant(JSONObject(response))
    }

    suspend fun createMyRestaurant(
        token: String,
        name: String,
        description: String,
        category: String,
        address: String,
        whatsapp: String,
        opensAt: String,
        closesAt: String,
        days: String,
        deliveryInfo: String,
        paymentMethods: String,
    ): OwnerRestaurant {
        val body = JSONObject().apply {
            put("name", name.trim())
            put("description", description.trim())
            put("category", category.trim())
            put("address", address.trim())
            put("whatsapp", whatsapp.trim())
            put("opens_at", opensAt.trim())
            put("closes_at", closesAt.trim())
            put("days", days.trim())
            put("delivery_info", deliveryInfo.trim())
            put("payment_methods", paymentMethods.trim())
            put("is_open", true)
        }
        val response = request("POST", "/restaurants/my/create/", token = token, body = body)
        return parseRestaurant(JSONObject(response))
    }

    suspend fun updateMyRestaurant(
        token: String,
        name: String,
        description: String,
        category: String,
        address: String,
        latitude: Double?,
        longitude: Double?,
        locationLabel: String,
        whatsapp: String,
        opensAt: String,
        closesAt: String,
        days: String,
        deliveryInfo: String,
        paymentMethods: String,
        isOpen: Boolean,
    ): OwnerRestaurant {
        val body = JSONObject().apply {
            put("name", name.trim())
            put("description", description.trim())
            put("category", category.trim())
            put("address", address.trim())
            if (latitude != null) {
                put("latitude", "%.6f".format(Locale.US, latitude).toDouble())
            }
            if (longitude != null) {
                put("longitude", "%.6f".format(Locale.US, longitude).toDouble())
            }
            put("location_label", locationLabel.trim())
            put("whatsapp", whatsapp.trim())
            put("opens_at", opensAt.trim())
            put("closes_at", closesAt.trim())
            put("days", days.trim())
            put("delivery_info", deliveryInfo.trim())
            put("payment_methods", paymentMethods.trim())
            put("is_open", isOpen)
        }
        val response = request("PUT", "/restaurants/my/", token = token, body = body)
        return parseRestaurant(JSONObject(response))
    }

    suspend fun createMenuItem(
        token: String,
        name: String,
        description: String,
        price: Double,
        isDailySpecial: Boolean,
    ): OwnerMenuItem {
        val body = JSONObject().apply {
            put("name", name.trim())
            put("description", description.trim().take(120))
            put("price", String.format(java.util.Locale.US, "%.2f", price))
            put("is_daily_special", isDailySpecial)
            put("is_available", true)
            put("is_sold_out", false)
        }
        val response = request("POST", "/restaurants/my/menu/", token = token, body = body)
        return parseMenuItem(JSONObject(response))
    }

    suspend fun importMenuItems(
        token: String,
        drafts: List<ImportedDishDraft>,
    ): MenuImportResult {
        val items = JSONArray()
        drafts.forEach { draft ->
            items.put(
                JSONObject().apply {
                    put("name", draft.name.trim())
                    put("description", draft.description.trim().take(120))
                    put("price", draft.priceText.replace(",", ".").trim())
                    put("is_daily_special", false)
                },
            )
        }
        val body = JSONObject().apply { put("items", items) }
        val response = request(
            "POST",
            "/restaurants/my/menu/import/",
            token = token,
            body = body,
        )
        val json = JSONObject(response)
        val createdArray = json.optJSONArray("items") ?: JSONArray()
        val created = buildList {
            for (i in 0 until createdArray.length()) {
                add(parseMenuItem(createdArray.getJSONObject(i)))
            }
        }
        return MenuImportResult(
            createdCount = json.optInt("created_count", created.size),
            skippedCount = json.optInt("skipped_count", 0),
            items = created,
        )
    }

    suspend fun setMenuItemSoldOut(
        token: String,
        itemId: Int,
        isSoldOut: Boolean,
    ): OwnerMenuItem {
        val body = JSONObject().apply { put("is_sold_out", isSoldOut) }
        val response = request("PATCH", "/restaurants/my/menu/$itemId/", token = token, body = body)
        return parseMenuItem(JSONObject(response))
    }

    suspend fun updateMenuItem(
        token: String,
        itemId: Int,
        name: String,
        description: String,
        price: Double,
        isDailySpecial: Boolean,
        isSoldOut: Boolean,
    ): OwnerMenuItem {
        val body = JSONObject().apply {
            put("name", name.trim())
            put("description", description.trim().take(120))
            put("price", String.format(java.util.Locale.US, "%.2f", price))
            put("is_daily_special", isDailySpecial)
            put("is_available", true)
            put("is_sold_out", isSoldOut)
        }
        val response = request("PUT", "/restaurants/my/menu/$itemId/", token = token, body = body)
        return parseMenuItem(JSONObject(response))
    }

    suspend fun deleteMenuItem(token: String, itemId: Int) {
        request("DELETE", "/restaurants/my/menu/$itemId/", token = token)
    }


    suspend fun uploadRestaurantPhoto(
        token: String,
        imageBytes: ByteArray,
        mimeType: String,
        fileName: String,
    ): OwnerPhoto {
        val response = requestMultipart(
            path = "/restaurants/my/photos/",
            token = token,
            imageBytes = imageBytes,
            mimeType = mimeType,
            fileName = fileName,
        )
        val json = JSONObject(response)
        return OwnerPhoto(
            id = json.optInt("id"),
            imageUrl = json.optString("image"),
            position = json.optInt("position"),
        )
    }

    suspend fun deleteRestaurantPhoto(token: String, photoId: Int) {
        request("DELETE", "/restaurants/my/photos/$photoId/", token = token)
    }

    suspend fun setRestaurantCoverPhoto(token: String, photoId: Int) {
        request(
            "POST",
            "/restaurants/my/photos/$photoId/cover/",
            token = token,
            body = JSONObject(),
        )
    }

    suspend fun uploadMenuItemPhoto(
        token: String,
        itemId: Int,
        imageBytes: ByteArray,
        mimeType: String,
        fileName: String,
    ): OwnerMenuItem {
        val response = requestMultipart(
            path = "/restaurants/my/menu/$itemId/photo/",
            token = token,
            imageBytes = imageBytes,
            mimeType = mimeType,
            fileName = fileName,
        )
        return parseMenuItem(JSONObject(response))
    }

    suspend fun deleteMenuItemPhoto(token: String, itemId: Int) {
        request("DELETE", "/restaurants/my/menu/$itemId/photo/", token = token)
    }

    private suspend fun requestMultipart(
        path: String,
        token: String,
        imageBytes: ByteArray,
        mimeType: String,
        fileName: String,
    ): String = withContext(Dispatchers.IO) {
        val boundary = "SaboresBoundary${System.currentTimeMillis()}"
        val safeFileName = fileName.replace("\"", "").ifBlank { "foto.jpg" }
        val conn = (URL("$BASE_URL$path").openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 20_000
            readTimeout = 30_000
            doOutput = true
            setRequestProperty("Accept", "application/json")
            setRequestProperty("Authorization", "Token $token")
            setRequestProperty("Content-Type", "multipart/form-data; boundary=$boundary")
        }
        try {
            conn.outputStream.use { out ->
                val header = "--$boundary\r\n" +
                    "Content-Disposition: form-data; name=\"image\"; filename=\"$safeFileName\"\r\n" +
                    "Content-Type: $mimeType\r\n\r\n"
                out.write(header.toByteArray(Charsets.UTF_8))
                out.write(imageBytes)
                out.write("\r\n--$boundary--\r\n".toByteArray(Charsets.UTF_8))
            }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (code !in 200..299) {
                val (msg, errCode) = extractDrfError(text, code)
                throw ApiException(message = msg, statusCode = code, code = errCode)
            }
            text
        } finally {
            conn.disconnect()
        }
    }

    private suspend fun request(
        method: String,
        path: String,
        token: String? = null,
        body: JSONObject? = null,
    ): String = withContext(Dispatchers.IO) {
        val url = URL("$BASE_URL$path")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 12_000
            readTimeout = 12_000
            setRequestProperty("Accept", "application/json")
            if (body != null) {
                setRequestProperty("Content-Type", "application/json")
                doOutput = true
            }
            if (!token.isNullOrBlank()) {
                setRequestProperty("Authorization", "Token $token")
            }
        }
        try {
            if (body != null) {
                conn.outputStream.bufferedWriter().use { it.write(body.toString()) }
            }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (code !in 200..299) {
                val (msg, errCode) = extractDrfError(text, code)
                throw ApiException(message = msg, statusCode = code, code = errCode)
            }
            text
        } finally {
            conn.disconnect()
        }
    }

    // Extrae el primer mensaje legible en español que regrese Django REST Framework.
    private fun extractDrfError(raw: String, statusCode: Int): Pair<String, String?> {
        return runCatching {
            val json = JSONObject(raw)
            val errCode = json.optString("code").ifBlank { null }
            val direct = json.optString("error").ifBlank { json.optString("detail") }
            if (direct.isNotBlank()) return direct to errCode

            val keys = json.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val arr = json.optJSONArray(key)
                if (arr != null && arr.length() > 0) {
                    return arr.optString(0) to errCode
                }
            }
            "Error del servidor ($statusCode). Intenta de nuevo." to errCode
        }.getOrDefault("Error del servidor ($statusCode). Intenta de nuevo." to null)
    }

    private fun parseRestaurant(obj: JSONObject): OwnerRestaurant {
        val photosArray = obj.optJSONArray("photos") ?: JSONArray()
        val photos = buildList {
            for (i in 0 until photosArray.length()) {
                val u = photosArray.optString(i).trim()
                if (u.isNotEmpty()) add(u)
            }
        }
        val photoFilesArray = obj.optJSONArray("photo_files") ?: JSONArray()
        val photoFiles = buildList {
            for (i in 0 until photoFilesArray.length()) {
                val photoObj = photoFilesArray.getJSONObject(i)
                val imageUrl = photoObj.optString("image").trim()
                if (imageUrl.isNotEmpty()) {
                    add(
                        OwnerPhoto(
                            id = photoObj.optInt("id"),
                            imageUrl = imageUrl,
                            position = photoObj.optInt("position"),
                        )
                    )
                }
            }
        }
        val menuArray = obj.optJSONArray("menu_items") ?: JSONArray()
        val menuItems = buildList {
            for (i in 0 until menuArray.length()) {
                add(parseMenuItem(menuArray.getJSONObject(i)))
            }
        }
        return OwnerRestaurant(
            id = obj.optInt("id"),
            name = obj.optString("name"),
            description = obj.optString("description"),
            category = obj.optString("category"),
            address = obj.optString("address"),
            latitude = obj.optString("latitude").toDoubleOrNull(),
            longitude = obj.optString("longitude").toDoubleOrNull(),
            locationLabel = obj.optString("location_label"),
            photos = photos,
            photoFiles = photoFiles,
            whatsapp = obj.optString("whatsapp"),
            email = obj.optString("email"),
            opensAt = obj.optString("opens_at"),
            closesAt = obj.optString("closes_at"),
            days = obj.optString("days"),
            deliveryInfo = obj.optString("delivery_info"),
            paymentMethods = obj.optString("payment_methods"),
            isOpen = obj.optBoolean("is_open", false),
            menuItems = menuItems,
        )
    }

    private fun parseMenuItem(obj: JSONObject): OwnerMenuItem {
        val rawImage = if (obj.isNull("image")) null
        else obj.optString("image").trim().ifEmpty { null }
        return OwnerMenuItem(
            id = obj.optInt("id"),
            name = obj.optString("name"),
            description = obj.optString("description"),
            price = obj.optString("price").toDoubleOrNull() ?: obj.optDouble("price", 0.0),
            imageUrl = rawImage,
            isDailySpecial = obj.optBoolean("is_daily_special", false),
            isAvailable = obj.optBoolean("is_available", true),
            isSoldOut = obj.optBoolean("is_sold_out", false),
        )
    }
}
