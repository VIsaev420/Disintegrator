package com.example.desintegrator.presentation.history

import com.example.desintegrator.domain.model.ShoppingList
import com.example.desintegrator.test.FakeListRepository
import com.example.desintegrator.test.MainDispatcherRule
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.jupiter.api.Tag

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class HistoryViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    @Tag("TST01-078")
    @Tag("SPC01-016")
    fun `refresh loads saved lists into state`() = runTest {
        val savedLists = listOf(
            ShoppingList(id = 2L, title = "Новый", items = emptyList(), createdAt = 200L),
            ShoppingList(id = 1L, title = "Старый", items = emptyList(), createdAt = 100L),
        )
        val repository = FakeListRepository(savedLists)
        val viewModel = HistoryViewModel(repository)

        viewModel.refresh()
        advanceUntilIdle()

        assertEquals(savedLists, viewModel.uiState.value.lists)
        assertEquals(1, repository.getListsCalls)
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    @Tag("TST01-079")
    @Tag("SPC01-017")
    fun `refresh exposes empty history`() = runTest {
        val viewModel = HistoryViewModel(FakeListRepository())

        viewModel.refresh()
        advanceUntilIdle()

        assertEquals(emptyList<ShoppingList>(), viewModel.uiState.value.lists)
        assertFalse(viewModel.uiState.value.isLoading)
    }
}
