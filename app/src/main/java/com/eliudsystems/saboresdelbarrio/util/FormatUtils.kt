package com.eliudsystems.saboresdelbarrio.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.eliudsystems.saboresdelbarrio.data.CartItem
import com.eliudsystems.saboresdelbarrio.data.Restaurant
import java.net.URLEncoder
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

// 'object' en Kotlin es un singleton: un conjunto de funciones utilitarias
// disponibles desde cualquier archivo sin crear instancias.
object FormatUtils {

    private val mxnLocale: Locale = Locale.Builder().setLanguage("es").setRegion("MX").build()

    // Da formato de pesos mexicanos: 55.0 -> "$55", 55.5 -> "$55.50".
    fun money(amount: Double): String {
        val formatter = NumberFormat.getNumberInstance(mxnLocale)
        if (amount % 1.0 == 0.0) {
            formatter.minimumFractionDigits = 0
            formatter.maximumFractionDigits = 0
        } else {
            formatter.minimumFractionDigits = 2
            formatter.maximumFractionDigits = 2
        }
        return "$${formatter.format(amount)}"
    }

    // Convierte "15:30:00" del backend Django a "3:30 PM".
    fun formatTime(raw: String): String {
        val parts = raw.trim().split(":")
        val hour24 = parts.getOrNull(0)?.toIntOrNull() ?: return raw
        val minute = parts.getOrNull(1)?.toIntOrNull() ?: 0
        val suffix = if (hour24 >= 12) "PM" else "AM"
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        val minText = minute.toString().padStart(2, '0')
        return "$hour12:$minText $suffix"
    }

    // Emoji amigable según la categoría (igual que en Explorar del prototipo).
    fun categoryEmoji(category: String): String {
        val key = category.lowercase(mxnLocale)
        return when {
            "antoj" in key -> "🌮"
            "taco" in key -> "🌮"
            "alita" in key || "boneless" in key || "pollo" in key -> "🍗"
            "cemita" in key || "torta" in key -> "🥪"
            "pozole" in key || "caldo" in key || "sopa" in key -> "🍲"
            "hamburg" in key || "burger" in key -> "🍔"
            "pizza" in key -> "🍕"
            "postre" in key || "pastel" in key || "dulce" in key -> "🍰"
            "caf" in key || "bebida" in key || "agua" in key -> "🥤"
            "marisc" in key || "pesc" in key -> "🦐"
            "sushi" in key || "orient" in key -> "🍣"
            else -> "🍽️"
        }
    }

    // Normaliza un número para wa.me (ej. "55 2012 0387" -> "525520120387").
    fun cleanWhatsAppPhone(raw: String): String {
        val digits = raw.filter { it.isDigit() }
        return if (digits.length == 10) "52$digits" else digits
    }

    // Mensaje de WhatsApp directo (cuando el cliente no arma carrito todavía).
    fun buildDirectMessage(restaurant: Restaurant): String {
        return "Hola ${restaurant.name}, vi su negocio en Sabores del Barrio. ¿Me compartes tu menú de hoy?"
    }

    // Mensaje ordenado con cantidades, total, nota y nombre (C3 · Tu pedido).
    fun buildOrderMessage(
        restaurant: Restaurant,
        items: List<CartItem>,
        total: Double,
        note: String,
        customerName: String,
        orderId: Int? = null,
        fulfillment: String = "pickup",
        deliveryAddress: String = "",
    ): String {
        val lines = mutableListOf(
            "Hola ${restaurant.name}, soy ${customerName.trim()}.",
        )
        if (orderId != null) lines += "Pedido Sabores #$orderId"
        lines += "Quiero pedir:"
        lines += ""
        items.forEach { cartItem ->
            lines += "• ${cartItem.quantity}× ${cartItem.item.name} — ${money(cartItem.lineTotal)}"
        }
        lines += ""
        lines += "Total: ${money(total)}"
        lines += if (fulfillment == "delivery") {
            "Entrega a domicilio: ${deliveryAddress.trim()}"
        } else {
            "Recoger en tienda"
        }
        if (note.isNotBlank()) {
            lines += "Nota: ${note.trim()}"
        }
        lines += ""
        lines += "Pedido desde Sabores del Barrio"
        return lines.joinToString("\n")
    }

    // Abre WhatsApp (o el navegador como respaldo) con el mensaje ya escrito.
    fun openWhatsApp(context: Context, phone: String, message: String): Boolean {
        val encoded = URLEncoder.encode(message, "UTF-8")
        val cleanPhone = cleanWhatsAppPhone(phone)
        val uri = Uri.parse("https://wa.me/$cleanPhone?text=$encoded")
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(intent)
        }.isSuccess
    }

    // Convierte un timestamp en texto relativo ("Ahora mismo", "hace 5 min", etc.).
    fun formatRelativeTime(createdAtMillis: Long): String {
        val diffMin = ((System.currentTimeMillis() - createdAtMillis) / 60_000L).coerceAtLeast(0L)
        return when {
            diffMin < 1 -> "Ahora mismo"
            diffMin < 60 -> "hace $diffMin min"
            diffMin < 24 * 60 -> {
                val hours = (diffMin / 60f).roundToInt()
                if (hours == 1) "hace 1 h" else "hace $hours h"
            }
            else -> {
                SimpleDateFormat("d MMM · h:mm a", mxnLocale).format(Date(createdAtMillis))
            }
        }
    }
}
