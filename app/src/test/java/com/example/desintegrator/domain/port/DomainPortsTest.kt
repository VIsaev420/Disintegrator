package com.example.desintegrator.domain.port

import com.example.desintegrator.domain.model.ReceiptItem
import com.example.desintegrator.domain.model.ShoppingList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

class DomainPortsTest {
    @Test
    fun `recognizer port supports success and typed failure`() = runTest {
        val items = listOf(ReceiptItem(name = "Хлеб"))
        val error = RecognitionError.NoNetwork
        val recognizer = object : ReceiptRecognizer {
            override suspend fun recognize(imageBytes: ByteArray): RecognitionResult =
                if (imageBytes.isNotEmpty()) {
                    RecognitionResult.Success(items)
                } else {
                    RecognitionResult.Failure(error)
                }
        }

        val success = recognizer.recognize(byteArrayOf(1)) as RecognitionResult.Success
        val failure = recognizer.recognize(byteArrayOf()) as RecognitionResult.Failure

        assertEquals(items, success.items)
        assertSame(error, failure.error)
    }

    @Test
    fun `recognizer errors represent supported failure categories`() {
        val errors = listOf(
            RecognitionError.NoNetwork,
            RecognitionError.Timeout,
            RecognitionError.Api(503),
            RecognitionError.InvalidResponse,
            RecognitionError.MissingApiKey,
        )

        assertEquals(5, errors.size)
        assertEquals(503, (errors[2] as RecognitionError.Api).statusCode)
    }

    @Test
    fun `repository port is replaceable by an in-memory fake`() = runTest {
        val repository = FakeListRepository()
        val list = ShoppingList(
            title = "Пятёрочка",
            items = listOf(ReceiptItem(name = "Хлеб")),
            createdAt = 1_762_400_000_000L,
        )

        val id = repository.saveList(list)
        assertEquals(listOf(list.copy(id = id)), repository.getLists())
        assertEquals(list.copy(id = id), repository.getList(id))

        val updated = list.copy(id = id, title = "Перекрёсток")
        repository.updateList(updated)
        assertEquals(updated, repository.getList(id))

        repository.deleteList(id)
        assertNull(repository.getList(id))
    }
}

private class FakeListRepository : ListRepository {
    private val lists = mutableListOf<ShoppingList>()

    override suspend fun saveList(shoppingList: ShoppingList): Long {
        val id = if (shoppingList.id == 0L) 1L else shoppingList.id
        lists += shoppingList.copy(id = id)
        return id
    }

    override suspend fun getLists(): List<ShoppingList> = lists.toList()

    override suspend fun getList(id: Long): ShoppingList? = lists.find { it.id == id }

    override suspend fun updateList(shoppingList: ShoppingList) {
        val index = lists.indexOfFirst { it.id == shoppingList.id }
        if (index >= 0) {
            lists[index] = shoppingList
        }
    }

    override suspend fun deleteList(id: Long) {
        lists.removeAll { it.id == id }
    }
}
