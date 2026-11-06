package com.example.desintegrator.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ShoppingListTest {
    @Test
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
    fun `allows empty items before save validation`() {
        val shoppingList = ShoppingList(
            title = "Новый список",
            items = emptyList(),
            createdAt = 1_762_400_000_000L,
        )

        assertTrue(shoppingList.items.isEmpty())
    }
}
