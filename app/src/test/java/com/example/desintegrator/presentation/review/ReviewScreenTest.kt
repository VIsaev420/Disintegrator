package com.example.desintegrator.presentation.review

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import com.example.desintegrator.domain.model.ReceiptItem
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.jupiter.api.Tag
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.math.BigDecimal

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ReviewScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    @Tag("TST01-062")
    @Tag("SPC01-011")
    fun `edits item fields on screen`() {
        val viewModel = createReviewViewModel()
        viewModel.initialize(listOf(ReceiptItem("Молоко", BigDecimal("10.50"), BigDecimal.ONE)))
        setReviewContent(viewModel)

        composeRule.onNodeWithText("Молоко").performTextReplacement("Кефир")
        composeRule.onNodeWithText("10.50").performTextReplacement("12.30")
        composeRule.onNodeWithText("1").performTextReplacement("2")

        val item = viewModel.uiState.value.items.single()
        assertEquals("Кефир", item.name)
        assertEquals("12.30", item.price)
        assertEquals("2", item.quantity)
        composeRule.onNodeWithText("Кефир").assertIsDisplayed()
    }

    @Test
    @Tag("TST01-063")
    @Tag("SPC01-013")
    fun `adds a new editable row on screen`() {
        val viewModel = createReviewViewModel()
        viewModel.initialize(listOf(ReceiptItem("Молоко")))
        setReviewContent(viewModel)

        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText("Добавить позицию"))
        composeRule.onNodeWithText("Добавить позицию").performClick()

        composeRule.onAllNodesWithText("Название").assertCountEquals(2)
        assertEquals(2, viewModel.uiState.value.items.size)
    }

    @Test
    @Tag("TST01-064")
    @Tag("SPC01-012")
    fun `deletes item from screen`() {
        val viewModel = createReviewViewModel()
        viewModel.initialize(listOf(ReceiptItem("Молоко")))
        setReviewContent(viewModel)

        composeRule.onNodeWithContentDescription("Удалить Молоко").performClick()

        composeRule.onNodeWithText("Молоко").assertDoesNotExist()
        assertEquals(emptyList<EditableReceiptItem>(), viewModel.uiState.value.items)
    }

    @Test
    @Tag("TST01-070")
    @Tag("SPC01-015")
    fun `empty list save shows explanation on screen`() {
        val viewModel = createReviewViewModel()
        viewModel.initialize(emptyList())
        setReviewContent(viewModel)

        composeRule.onNodeWithText("Сохранить").performClick()

        composeRule.onNodeWithText("Добавьте хотя бы одну позицию").assertIsDisplayed()
    }

    @Test
    @Tag("TST04-008")
    @Tag("SPC04-001")
    @Tag("SPC04-003")
    fun `title field shows suggestion and reports edits`() {
        val viewModel = createReviewViewModel()
        viewModel.initialize(
            listOf(ReceiptItem("Молоко")),
            store = "Пятёрочка",
            date = "01.02.26",
        )
        setReviewContent(viewModel)

        composeRule.onNodeWithText("Пятёрочка, 01.02.26").assertIsDisplayed()
        composeRule.onNodeWithText("Пятёрочка, 01.02.26").performTextReplacement("Мой чек")

        assertEquals("Мой чек", viewModel.uiState.value.title)
    }

    private fun setReviewContent(viewModel: ReviewViewModel) {
        composeRule.setContent {
            val state by viewModel.uiState.collectAsState()
            ReviewScreen(
                state = state,
                onNameChanged = viewModel::onNameChanged,
                onPriceChanged = viewModel::onPriceChanged,
                onQuantityChanged = viewModel::onQuantityChanged,
                onDeleteItem = viewModel::onDeleteItem,
                onAddItem = viewModel::onAddItem,
                onSave = viewModel::onSaveClicked,
                onTitleChanged = viewModel::onTitleChanged,
            )
        }
    }
}
