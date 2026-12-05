package com.example.desintegrator.presentation.review

import app.cash.turbine.test
import com.example.desintegrator.domain.model.ReceiptItem
import com.example.desintegrator.domain.model.ShoppingList
import com.example.desintegrator.domain.model.suggestListTitle
import com.example.desintegrator.domain.port.ListRepository
import com.example.desintegrator.domain.usecase.SaveList
import com.example.desintegrator.test.MainDispatcherRule
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.jupiter.api.Tag
import java.math.BigDecimal

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class ReviewSaveViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    @Tag("TST01-067")
    @Tag("SPC01-014")
    fun `saves edited list and emits navigation to history`() = runTest {
        val repository = FakeListRepository()
        val viewModel = ReviewViewModel(SaveList(repository), clock = { 123L })
        viewModel.initialize(listOf(ReceiptItem("Молоко", BigDecimal("10.50"), BigDecimal.ONE)))
        val id = viewModel.uiState.value.items.single().id
        viewModel.onNameChanged(id, "Кефир")
        viewModel.onPriceChanged(id, "12.30")
        viewModel.onQuantityChanged(id, "2")

        viewModel.events.test {
            viewModel.onSaveClicked()
            advanceUntilIdle()

            assertEquals(ReviewEvent.Saved(42L), awaitItem())
        }
        assertEquals(
            listOf(
                ShoppingList(
                    title = suggestListTitle(null, null, 123L),
                    items = listOf(ReceiptItem("Кефир", BigDecimal("12.30"), BigDecimal("2"))),
                    createdAt = 123L,
                ),
            ),
            repository.savedLists,
        )
        assertFalse(viewModel.uiState.value.isSaving)
    }

    @Test
    @Tag("TST04-006")
    @Tag("SPC04-003")
    fun `manually edited title wins on save`() = runTest {
        val repository = FakeListRepository()
        val viewModel = ReviewViewModel(SaveList(repository), clock = { 123L })
        viewModel.initialize(
            listOf(ReceiptItem("Молоко")),
            store = "Пятёрочка",
            date = "01.02.26",
        )
        viewModel.onTitleChanged("Мой чек")

        viewModel.events.test {
            viewModel.onSaveClicked()
            advanceUntilIdle()
            awaitItem()
        }

        assertEquals("Мой чек", repository.savedLists.single().title)
    }

    @Test
    @Tag("TST04-007")
    @Tag("SPC04-003")
    fun `empty title falls back to suggestion on save`() = runTest {
        val repository = FakeListRepository()
        val viewModel = ReviewViewModel(SaveList(repository), clock = { 123L })
        viewModel.initialize(
            listOf(ReceiptItem("Молоко")),
            store = "Пятёрочка",
            date = "01.02.26",
        )
        viewModel.onTitleChanged("   ")

        viewModel.events.test {
            viewModel.onSaveClicked()
            advanceUntilIdle()
            awaitItem()
        }

        assertEquals("Пятёрочка, 01.02.26", repository.savedLists.single().title)
    }

    @Test
    @Tag("TST01-068")
    @Tag("SPC01-015")
    fun `empty list shows error and is not saved`() = runTest {
        val repository = FakeListRepository()
        val viewModel = ReviewViewModel(SaveList(repository), clock = { 123L })
        viewModel.initialize(emptyList())

        viewModel.onSaveClicked()
        advanceUntilIdle()

        assertEquals(ReviewError.EmptyList, viewModel.uiState.value.error)
        assertTrue(repository.savedLists.isEmpty())
        assertFalse(viewModel.uiState.value.isSaving)
    }

    @Test
    @Tag("TST01-069")
    @Tag("SPC01-011")
    fun `invalid edited quantity shows error and is not saved`() = runTest {
        val repository = FakeListRepository()
        val viewModel = ReviewViewModel(SaveList(repository), clock = { 123L })
        viewModel.initialize(listOf(ReceiptItem("Молоко")))
        val id = viewModel.uiState.value.items.single().id
        viewModel.onQuantityChanged(id, "0")

        viewModel.onSaveClicked()
        advanceUntilIdle()

        assertEquals(ReviewError.InvalidItem, viewModel.uiState.value.error)
        assertTrue(repository.savedLists.isEmpty())
    }
    @Test
    @Tag("TST01-074")
    @Tag("SPC01-014")
    fun `save failure keeps edits and allows retry`() = runTest {
        val viewModel = ReviewViewModel(SaveList(ThrowingListRepository), clock = { 123L })
        viewModel.initialize(listOf(ReceiptItem("Молоко")))

        viewModel.onSaveClicked()
        advanceUntilIdle()

        assertEquals(ReviewError.SaveFailed, viewModel.uiState.value.error)
        assertEquals(listOf("Молоко"), viewModel.uiState.value.items.map { it.name })
        assertFalse(viewModel.uiState.value.isSaving)
    }
}

private object ThrowingListRepository : ListRepository {
    override suspend fun saveList(shoppingList: ShoppingList): Long = throw java.io.IOException("Full disk")

    override suspend fun getLists(): List<ShoppingList> = emptyList()

    override suspend fun getList(id: Long): ShoppingList? = null

    override suspend fun updateList(shoppingList: ShoppingList) = Unit

    override suspend fun deleteList(id: Long) = Unit
}

private class FakeListRepository : ListRepository {
    val savedLists = mutableListOf<ShoppingList>()

    override suspend fun saveList(shoppingList: ShoppingList): Long {
        savedLists += shoppingList
        return 42L
    }

    override suspend fun getLists(): List<ShoppingList> = savedLists

    override suspend fun getList(id: Long): ShoppingList? = savedLists.find { it.id == id }

    override suspend fun updateList(shoppingList: ShoppingList) = Unit

    override suspend fun deleteList(id: Long) = Unit
}
