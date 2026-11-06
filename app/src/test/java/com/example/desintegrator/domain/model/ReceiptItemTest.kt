package com.example.desintegrator.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test
import java.math.BigDecimal

class ReceiptItemTest {
    @Test
    fun `uses single quantity by default`() {
        val item = ReceiptItem(name = "Молоко")

        assertEquals(BigDecimal.ONE, item.quantity)
    }

    @Test
    fun `allows missing price`() {
        val item = ReceiptItem(name = "Молоко")

        assertNull(item.price)
    }

    @Test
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
    fun `rejects zero quantity`() {
        assertThrows(IllegalArgumentException::class.java) {
            ReceiptItem(name = "Молоко", quantity = BigDecimal.ZERO)
        }
    }

    @Test
    fun `rejects negative quantity`() {
        assertThrows(IllegalArgumentException::class.java) {
            ReceiptItem(name = "Молоко", quantity = BigDecimal("-1"))
        }
    }

    @Test
    fun `rejects negative price`() {
        assertThrows(IllegalArgumentException::class.java) {
            ReceiptItem(name = "Молоко", price = BigDecimal("-0.01"))
        }
    }
}
