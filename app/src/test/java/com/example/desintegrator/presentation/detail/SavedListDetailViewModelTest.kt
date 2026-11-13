package com.example.desintegrator.presentation.detail

import app.cash.turbine.test
import com.example.desintegrator.domain.model.ReceiptItem
import com.example.desintegrator.domain.model.ShoppingList
import com.example.desintegrator.test.FakeListRepository
import com.example.desintegrator.test.MainDispatcherRule
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.jupiter.api.Tag

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class SavedListDetailViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    @Tag("TST01-082")
    @Tag("SPC01-016")
    fun `load shows selected saved list`() = runTest {
        val shoppingList = ShoppingList(
            id = 7L,
            title = "Продукты",
            items = listOf(ReceiptItem("Молоко")),
            createdAt = 100L,
        )
        val viewModel = SavedListDetailViewModel(FakeListRepository(listOf(shoppingList)))

        viewModel.load(7L)
        advanceUntilIdle()

        assertEquals(shoppingList, viewModel.uiState.value.shoppingList)
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    @Tag("TST01-083")
    @Tag("SPC01-018")
    fun `confirmed deletion removes list and emits navigation event`() = runTest {
        val repository = FakeListRepository(
            listOf(ShoppingList(id = 7L, title = "Продукты", items = emptyList(), createdAt = 100L)),
        )
        val viewModel = SavedListDetailViewModel(repository)
        viewModel.load(7L)
        advanceUntilIdle()
        viewModel.onDeleteClicked()

        viewModel.events.test {
            viewModel.onDeleteConfirmed()
            advanceUntilIdle()

            assertEquals(SavedListDetailEvent.Deleted, awaitItem())
        }
        assertEquals(listOf(7L), repository.deletedIds)
        assertTrue(repository.lists.isEmpty())
        assertFalse(viewModel.uiState.value.showDeleteConfirmation)
        assertFalse(viewModel.uiState.value.isDeleting)
    }

    @Test
    @Tag("TST01-084")
    @Tag("SPC01-019")
    fun `cancelling deletion keeps list unchanged`() = runTest {
        val shoppingList = ShoppingList(
            id = 7L,
            title = "Продукты",
            items = listOf(ReceiptItem("Молоко")),
            createdAt = 100L,
        )
        val repository = FakeListRepository(listOf(shoppingList))
        val viewModel = SavedListDetailViewModel(repository)
        viewModel.load(7L)
        advanceUntilIdle()
        viewModel.onDeleteClicked()

        viewModel.onDeleteCancelled()
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.showDeleteConfirmation)
        assertEquals(listOf(shoppingList), repository.lists)
        assertTrue(repository.deletedIds.isEmpty())
    }

    @Test
    @Tag("TST01-088")
    @Tag("SPC01-018")
    fun `deletion event is delivered to collector attached after completion`() = runTest {
        val repository = FakeListRepository(
            listOf(ShoppingList(id = 7L, title = "Продукты", items = emptyList(), createdAt = 100L)),
        )
        val viewModel = SavedListDetailViewModel(repository)
        viewModel.load(7L)
        advanceUntilIdle()
        viewModel.onDeleteClicked()

        viewModel.onDeleteConfirmed()
        advanceUntilIdle()

        viewModel.events.test {
            assertEquals(SavedListDetailEvent.Deleted, awaitItem())
        }
    }
}
