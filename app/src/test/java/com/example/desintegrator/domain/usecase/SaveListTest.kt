package com.example.desintegrator.domain.usecase

import com.example.desintegrator.domain.model.ReceiptItem
import com.example.desintegrator.domain.model.ShoppingList
import com.example.desintegrator.domain.port.ListRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.jupiter.api.Tag

class SaveListTest {
    @Test
    @Tag("TST01-065")
    @Tag("SPC01-014")
    fun `saves nonempty list and returns generated id`() = runTest {
        val repository = FakeListRepository()
        val saveList = SaveList(repository)
        val shoppingList = ShoppingList(
            title = "Магазин",
            items = listOf(ReceiptItem("Молоко")),
            createdAt = 123,
        )

        val id = saveList(shoppingList)

        assertEquals(1L, id)
        assertEquals(listOf(shoppingList), repository.savedLists)
    }

    @Test
    @Tag("TST01-066")
    @Tag("SPC01-015")
    fun `rejects empty list without writing to repository`() = runTest {
        val repository = FakeListRepository()
        val saveList = SaveList(repository)

        val error = runCatching {
            saveList(ShoppingList(title = "Пустой", items = emptyList(), createdAt = 123))
        }.exceptionOrNull()

        assertTrue(error is IllegalArgumentException)
        assertTrue(repository.savedLists.isEmpty())
    }
}

private class FakeListRepository : ListRepository {
    val savedLists = mutableListOf<ShoppingList>()

    override suspend fun saveList(shoppingList: ShoppingList): Long {
        savedLists += shoppingList
        return 1L
    }

    override suspend fun getLists(): List<ShoppingList> = savedLists

    override suspend fun getList(id: Long): ShoppingList? = savedLists.find { it.id == id }

    override suspend fun updateList(shoppingList: ShoppingList) = Unit

    override suspend fun deleteList(id: Long) = Unit
}
