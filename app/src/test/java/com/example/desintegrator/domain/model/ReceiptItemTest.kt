package com.example.desintegrator.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.jupiter.api.Tag
import java.math.BigDecimal

class ReceiptItemTest {
    @Test
    @Tag("TST01-001")
    @Tag("SPC01-007")
    fun `uses single quantity by default`() {
        val item = ReceiptItem(name = "Молоко")

        assertEquals(BigDecimal.ONE, item.quantity)
    }

    @Test
    @Tag("TST01-002")
    @Tag("SPC01-007")
    fun `allows missing price`() {
        val item = ReceiptItem(name = "Молоко")

        assertNull(item.price)
    }

    @Test
    @Tag("TST01-003")
    @Tag("SPC01-004")
    fun `creates item with supplied values`() {
        val item = ReceiptItem(
            name = "Кефир",
            price = BigDecimal("79.90"),
            quantity = BigDecimal("0.5"),
        )

        assertEquals("Кефир", item.name)
        assertEquals(BigDecimal("79.90"), item.price)
        assertEquals(BigDecimal("0.5"), item.quantity)
    }

    @Test
    @Tag("TST01-004")
    @Tag("SPC01-011")
    fun `rejects zero quantity`() {
        assertThrows(IllegalArgumentException::class.java) {
            ReceiptItem(name = "Молоко", quantity = BigDecimal.ZERO)
        }
    }

    @Test
    @Tag("TST01-005")
    @Tag("SPC01-011")
    fun `rejects negative quantity`() {
        assertThrows(IllegalArgumentException::class.java) {
            ReceiptItem(name = "Молоко", quantity = BigDecimal("-1"))
        }
    }

    @Test
    @Tag("TST01-006")
    @Tag("SPC01-011")
    fun `rejects negative price`() {
        assertThrows(IllegalArgumentException::class.java) {
            ReceiptItem(name = "Молоко", price = BigDecimal("-0.01"))
        }
    }
}
