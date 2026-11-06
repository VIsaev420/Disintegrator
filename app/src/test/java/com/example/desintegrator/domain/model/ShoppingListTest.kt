package com.example.desintegrator.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.jupiter.api.Tag

class ShoppingListTest {
    @Test
    @Tag("TST01-007")
    @Tag("SPC01-014")
    fun `creates list with supplied values`() {
        val items = listOf(ReceiptItem(name = "Хлеб"))
        val shoppingList = ShoppingList(
            id = 42L,
            title = "Пятёрочка",
            items = items,
            createdAt = 1_762_400_000_000L,
        )

        assertEquals(42L, shoppingList.id)
        assertEquals("Пятёрочка", shoppingList.title)
        assertEquals(items, shoppingList.items)
        assertEquals(1_762_400_000_000L, shoppingList.createdAt)
    }

    @Test
    @Tag("TST01-008")
    @Tag("SPC01-015")
    fun `allows empty items before save validation`() {
        val shoppingList = ShoppingList(
            title = "Новый список",
            items = emptyList(),
            createdAt = 1_762_400_000_000L,
        )

        assertTrue(shoppingList.items.isEmpty())
    }
}
