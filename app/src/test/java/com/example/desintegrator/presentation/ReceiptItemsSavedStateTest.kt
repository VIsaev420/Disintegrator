package com.example.desintegrator.presentation

import com.example.desintegrator.domain.model.ReceiptItem
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.jupiter.api.Tag
import java.math.BigDecimal

class ReceiptItemsSavedStateTest {
    @Test
    @Tag("TST01-076")
    @Tag("SPC01-004")
    fun `recognized items survive saved state round trip`() {
        val items = listOf(
            ReceiptItem("Молоко", BigDecimal("10.50"), BigDecimal("2.5")),
            ReceiptItem("", null, BigDecimal.ONE),
        )

        val restored = items.toSavedState().toReceiptItems()

        assertEquals(items, restored)
    }
}
