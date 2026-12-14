package com.example

import com.example.data.ExpiryStatus
import com.example.data.RecipeCatalog
import com.example.util.DateUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FridgeSmartUnitTest {

    @Test
    fun expiryStatusClassificationMatchesRules() {
        val today = "2026-12-13"
        assertEquals(ExpiryStatus.LATE, DateUtils.expiryStatus("2026-12-12", today))
        assertEquals(ExpiryStatus.SOON, DateUtils.expiryStatus("2026-12-13", today))
        assertEquals(ExpiryStatus.SOON, DateUtils.expiryStatus("2026-12-15", today))
        assertEquals(ExpiryStatus.OK, DateUtils.expiryStatus("2026-12-16", today))
        assertEquals(-1, DateUtils.daysLeft("2026-12-12", today))
        assertEquals(2, DateUtils.daysLeft("2026-12-15", today))
    }

    @Test
    fun dateFormattingUsesVietnameseOrder() {
        assertEquals("13/12/2026", DateUtils.formatVi("2026-12-13"))
        assertEquals("16/12/2026", DateUtils.formatVi(DateUtils.addDays("2026-12-13", 3)))
    }

    @Test
    fun recipeMatchingSupportsVietnameseWithAndWithoutDiacritics() {
        val exactMatches = RecipeCatalog.findMatches("trứng, cà chua").filter { it.isExactMatch }
        assertTrue(exactMatches.any { it.recipe.name == "Trứng xào cà chua" })
        assertTrue(exactMatches.any { it.recipe.name == "Canh cà chua trứng" })

        val noAccentMatches = RecipeCatalog.findMatches("trung, ca chua").filter { it.isExactMatch }
        assertTrue(noAccentMatches.any { it.recipe.name == "Trứng xào cà chua" })
    }
}
