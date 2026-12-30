package com.eliudsystems.saboresdelbarrio.negocios.data

// Modelos de datos exclusivos para la app de dueños (App Negocios).
// Coinciden con los serializers de Django en backend/restaurants/serializers.py.

data class AuthSession(
    val username: String,
    val token: String,
)

data class OwnerMenuItem(
    val id: Int,
    val name: String,
    val description: String,
    val price: Double,
    val imageUrl: String?,
    val isDailySpecial: Boolean,
    val isAvailable: Boolean,
    val isSoldOut: Boolean,
)
data class ImportedDishDraft(
    val id: Int,
    val name: String,
    val description: String = "",
    val priceText: String,
    val selected: Boolean = true,
    val warning: String? = null,
)

data class MenuImportResult(
    val createdCount: Int,
    val skippedCount: Int,
    val items: List<OwnerMenuItem>,
)

data class OwnerPhoto(
    val id: Int,
    val imageUrl: String,
    val position: Int,
)

data class OwnerRestaurant(
    val id: Int,
    val name: String,
    val description: String,
    val category: String,
    val address: String,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val locationLabel: String,
    val photos: List<String>,
    val photoFiles: List<OwnerPhoto> = emptyList(),
    val whatsapp: String,
    val email: String,
    val opensAt: String,
    val closesAt: String,
    val days: String,
    val deliveryInfo: String,
    val paymentMethods: String,
    val isOpen: Boolean,
    val menuItems: List<OwnerMenuItem>,
) {
    val coverPhoto: String?
        get() = photos.firstOrNull()
}

data class TopDish(
    val name: String,
    val quantity: Int,
)

data class OwnerStats(
    val days: Int = 7,
    val detailViews: Int = 0,
    val whatsappClicks: Int = 0,
    val orderIntents: Int = 0,
    val topDish: TopDish? = null,
)

data class OwnerOrderItem(
    val id: Int,
    val name: String,
    val unitPrice: Double,
    val quantity: Int,
    val lineTotal: Double,
)

data class OwnerOrder(
    val id: Int,
    val customerName: String,
    val customerWhatsapp: String = "",
    val fulfillment: String = "pickup",
    val deliveryAddress: String = "",
    val note: String,
    val status: String,
    val statusLabel: String,
    val source: String,
    val total: Double,
    val items: List<OwnerOrderItem>,
    val createdAt: String,
)

// Error HTTP tipado para distinguir casos como 404 (aún sin negocio) o correo sin verificar.
class ApiException(
    override val message: String,
    val statusCode: Int,
    val code: String? = null,
) : Exception(message)
