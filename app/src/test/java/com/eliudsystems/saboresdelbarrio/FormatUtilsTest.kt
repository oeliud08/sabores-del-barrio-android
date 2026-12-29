package com.eliudsystems.saboresdelbarrio

import com.eliudsystems.saboresdelbarrio.data.CartItem
import com.eliudsystems.saboresdelbarrio.data.MenuItem
import com.eliudsystems.saboresdelbarrio.data.Restaurant
import com.eliudsystems.saboresdelbarrio.util.FormatUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FormatUtilsTest {

    @Test
    fun formatTime_converts24hTo12hSpanish() {
        assertEquals("3:30 PM", FormatUtils.formatTime("15:30:00"))
        assertEquals("11:00 PM", FormatUtils.formatTime("23:00:00"))
        assertEquals("12:00 AM", FormatUtils.formatTime("00:00:00"))
        assertEquals("12:15 PM", FormatUtils.formatTime("12:15:00"))
        assertEquals("9:05 AM", FormatUtils.formatTime("09:05:00"))
    }

    @Test
    fun cleanWhatsAppPhone_addsMexicoCountryCodeFor10Digits() {
        assertEquals("525520120387", FormatUtils.cleanWhatsAppPhone("55 2012 0387"))
        assertEquals("5215520120387", FormatUtils.cleanWhatsAppPhone("+52 1 55 2012 0387"))
    }

    @Test
    fun money_formatsWholeAndDecimalAmounts() {
        assertEquals("$55", FormatUtils.money(55.0))
        assertEquals("$1,250", FormatUtils.money(1250.0))
        assertEquals("$45.50", FormatUtils.money(45.5))
    }

    @Test
    fun buildOrderMessage_includesItemsTotalAndNotes() {
        val restaurant = Restaurant(
            id = 1,
            name = "Tacos El Güero",
            description = "",
            category = "Tacos",
            address = "",
            locationLabel = "Real Castilla",
            photos = emptyList(),
            whatsapp = "5512345678",
            opensAt = "17:00:00",
            closesAt = "23:00:00",
            days = "Lun - Dom",
            deliveryInfo = "Envío gratis en colonia",
            paymentMethods = "Efectivo",
            isOpen = true,
            menuItems = emptyList(),
        )
        val taco = MenuItem(
            id = 10,
            name = "Taco al pastor",
            description = "Con piña",
            price = 18.0,
            imageUrl = null,
            isDailySpecial = false,
            isAvailable = true,
            isSoldOut = false,
        )
        val message = FormatUtils.buildOrderMessage(
            restaurant = restaurant,
            items = listOf(CartItem(taco, 3)),
            total = 54.0,
            note = "Sin cebolla",
            customerName = "Eliud",
        )
        assertTrue(message.contains("3× Taco al pastor"))
        assertTrue(message.contains("Total: $54"))
        assertTrue(message.contains("Nota: Sin cebolla"))
        assertTrue(message.contains("Soy Eliud"))
    }

    @Test
    fun locationHelper_computesAndFormatsDistance() {
        // ~1.11 km por cada 0.01 grado de latitud
        val km = com.eliudsystems.saboresdelbarrio.util.LocationHelper.distanceKm(
            19.935, -99.228,
            19.945, -99.228,
        )
        assertTrue("Expected ~1.11 km, got $km", km in 1.0..1.2)
        assertEquals("350 m", com.eliudsystems.saboresdelbarrio.util.LocationHelper.formatDistance(0.35))
        assertEquals("2.4 km", com.eliudsystems.saboresdelbarrio.util.LocationHelper.formatDistance(2.4))
    }
}
