package com.eliudsystems.saboresdelbarrio.negocios.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class MenuOcrParserTest {
    @Test
    fun parsesDishAndPriceOnSameLine() {
        val drafts = MenuOcrParser.parse(
            listOf(
                OcrLine("MENÚ", top = 0, bottom = 20),
                OcrLine("Pozole grande $95", top = 30, bottom = 55),
                OcrLine("con cerdo y maíz pozolero", top = 58, bottom = 78),
                OcrLine("Agua de jamaica 30", top = 90, bottom = 115),
            ),
        )

        assertEquals(2, drafts.size)
        assertEquals("Pozole grande", drafts[0].name)
        assertEquals("95", drafts[0].priceText)
        assertEquals("con cerdo y maíz pozolero", drafts[0].description)
        assertEquals("Revisa este precio", drafts[1].warning)
    }

    @Test
    fun parsesTwoColumnMenuAndMarksExistingDuplicate() {
        val existing = listOf(
            OwnerMenuItem(
                id = 1,
                name = "Pozole grande",
                description = "",
                price = 95.0,
                imageUrl = null,
                isDailySpecial = false,
                isAvailable = true,
                isSoldOut = false,
            ),
        )
        val drafts = MenuOcrParser.parse(
            listOf(
                OcrLine("Pozole grande", left = 10, top = 30, right = 180, bottom = 55),
                OcrLine("$95", left = 260, top = 30, right = 310, bottom = 55),
                OcrLine("Tostada de pata", left = 10, top = 70, right = 190, bottom = 95),
                OcrLine("$45", left = 260, top = 70, right = 310, bottom = 95),
            ),
            existing,
        )

        assertEquals(2, drafts.size)
        assertFalse(drafts[0].selected)
        assertEquals("Tostada de pata", drafts[1].name)
        assertEquals("45", drafts[1].priceText)
    }

    @Test
    fun parsesSizeVariants() {
        val drafts = MenuOcrParser.parse(
            listOf(OcrLine("Pozole chico $70 grande $95", top = 0, bottom = 25)),
        )

        assertEquals(2, drafts.size)
        assertEquals("Pozole chico", drafts[0].name)
        assertEquals("70", drafts[0].priceText)
        assertEquals("Pozole grande", drafts[1].name)
        assertEquals("95", drafts[1].priceText)
    }
}
