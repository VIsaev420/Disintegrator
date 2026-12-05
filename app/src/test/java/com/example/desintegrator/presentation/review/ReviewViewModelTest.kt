package com.example.desintegrator.presentation.review

import com.example.desintegrator.domain.model.ReceiptItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.jupiter.api.Tag
import java.math.BigDecimal

class ReviewViewModelTest {
    @Test
    @Tag("TST01-059")
    @Tag("SPC01-011")
    fun `editing immediately updates name price and quantity`() {
        val viewModel = createReviewViewModel()
        viewModel.initialize(listOf(ReceiptItem("Молоко", BigDecimal("10.50"), BigDecimal.ONE)))
        val id = viewModel.uiState.value.items.single().id

        viewModel.onNameChanged(id, "Кефир")
        viewModel.onPriceChanged(id, "12.30")
        viewModel.onQuantityChanged(id, "2")

        assertEquals(
            listOf(EditableReceiptItem(id, "Кефир", "12.30", "2")),
            viewModel.uiState.value.items,
        )
    }

    @Test
    @Tag("TST04-004")
    @Tag("SPC04-001")
    fun `initializes title from receipt metadata`() {
        val viewModel = createReviewViewModel()

        viewModel.initialize(
            listOf(ReceiptItem("Молоко")),
            store = "Пятёрочка",
            date = "01.02.26",
        )

        assertEquals("Пятёрочка, 01.02.26", viewModel.uiState.value.title)
    }

    @Test
    @Tag("TST04-004")
    @Tag("SPC04-002")
    fun `without metadata title falls back to creation date`() {
        val viewModel = createReviewViewModel()

        viewModel.initialize(listOf(ReceiptItem("Молоко")))

        assertEquals(true, viewModel.uiState.value.title.startsWith("Список покупок от "))
    }

    @Test
    @Tag("TST01-060")
    @Tag("SPC01-012")
    fun `deleting removes item without confirmation`() {
        val viewModel = createReviewViewModel()
        viewModel.initialize(listOf(ReceiptItem("Молоко"), ReceiptItem("Хлеб")))
        val id = viewModel.uiState.value.items.first().id

        viewModel.onDeleteItem(id)

        assertEquals(listOf("Хлеб"), viewModel.uiState.value.items.map { it.name })
    }

    @Test
    @Tag("TST01-061")
    @Tag("SPC01-013")
    fun `adding appends an empty editable item`() {
        val viewModel = createReviewViewModel()
        viewModel.initialize(listOf(ReceiptItem("Молоко")))
        val existingId = viewModel.uiState.value.items.single().id

        viewModel.onAddItem()

        val items = viewModel.uiState.value.items
        assertEquals(2, items.size)
        assertEquals(EditableReceiptItem(items.last().id, "", "", "1"), items.last())
        assertNotEquals(existingId, items.last().id)
        assertTrue(items.last().name.isEmpty())
    }

    @Test
    @Tag("TST01-075")
    @Tag("SPC01-011")
    fun `repeated initialization does not overwrite user edits`() {
        val viewModel = createReviewViewModel()
        viewModel.initialize(listOf(ReceiptItem("Молоко")))
        val id = viewModel.uiState.value.items.single().id
        viewModel.onNameChanged(id, "Кефир")

        viewModel.initialize(listOf(ReceiptItem("Молоко")))

        assertEquals("Кефир", viewModel.uiState.value.items.single().name)
    }
}
