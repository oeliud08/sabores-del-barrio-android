package com.eliudsystems.saboresdelbarrio.data

// Una 'data class' en Kotlin es como un objeto/interfaz tipada en JS/Python:
// guarda datos y Kotlin genera automáticamente equals(), toString() y copy().

data class MenuItem(
    val id: Int,
    val name: String,
    val description: String,
    val price: Double,
    val imageUrl: String?, // El '?' significa que puede ser null (opcional)
    val isDailySpecial: Boolean,
    val isAvailable: Boolean,
    val isSoldOut: Boolean,
) {
    // Propiedad calculada: verdadero si el platillo no se puede pedir hoy.
    val unavailable: Boolean
        get() = isSoldOut || !isAvailable
}

data class Restaurant(
    val id: Int,
    val name: String,
    val description: String,
    val category: String,
    val address: String,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val locationLabel: String,
    val photos: List<String>,
    val whatsapp: String,
    val opensAt: String,
    val closesAt: String,
    val days: String,
    val deliveryInfo: String,
    val paymentMethods: String,
    val isOpen: Boolean,
    val menuItems: List<MenuItem>,
) {
    // Primera foto como portada, o null si aún no tiene fotos.
    val coverPhoto: String?
        get() = photos.firstOrNull()

    // Rango de precios calculado con el menú (ej. "$35 – $85").
    val priceRangeText: String?
        get() {
            if (menuItems.isEmpty()) return null
            val min = menuItems.minOf { it.price }
            val max = menuItems.maxOf { it.price }
            val fmt = { value: Double ->
                if (value % 1.0 == 0.0) "$${value.toInt()}"
                else "$${String.format("%.2f", value)}"
            }
            return if (min == max) fmt(min) else "${fmt(min)} – ${fmt(max)}"
        }
}

// Un renglón del carrito (platillo + cantidad elegida).
data class CartItem(
    val item: MenuItem,
    val quantity: Int,
) {
    val lineTotal: Double
        get() = item.price * quantity
}

// Registro guardado en el teléfono cuando el vecino envía un pedido por WhatsApp.
data class OrderRecord(
    val id: Long,
    val restaurantId: Int,
    val restaurantName: String,
    val coverPhoto: String?,
    val itemsSummary: String,
    val total: Double,
    val createdAtMillis: Long,
)


data class GuestProfile(
    val name: String = "",
    val whatsapp: String = "",
    val fulfillment: String = "pickup",
    val address: String = "",
)
