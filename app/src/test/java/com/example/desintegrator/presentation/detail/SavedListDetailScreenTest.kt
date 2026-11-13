package com.example.desintegrator.presentation.detail

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.desintegrator.domain.model.ReceiptItem
import com.example.desintegrator.domain.model.ShoppingList
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.jupiter.api.Tag
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.math.BigDecimal

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class SavedListDetailScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    @Tag("TST01-085")
    @Tag("SPC01-016")
    fun `screen shows saved list items`() {
        setDetailContent(
            state = SavedListDetailUiState(shoppingList = shoppingList()),
        )

        composeRule.onNodeWithText("Продукты").assertIsDisplayed()
        composeRule.onNodeWithText("Молоко").assertIsDisplayed()
        composeRule.onNodeWithText("Количество: 2").assertIsDisplayed()
        composeRule.onNodeWithText("Цена: 89.90 ₽").assertIsDisplayed()
    }

    @Test
    @Tag("TST01-086")
    @Tag("SPC01-018")
    fun `confirmation button requests deletion`() {
        var confirmed = false
        setDetailContent(
            state = SavedListDetailUiState(
                shoppingList = shoppingList(),
                showDeleteConfirmation = true,
            ),
            onDeleteConfirmed = { confirmed = true },
        )

        composeRule.onNodeWithText("Удалить список?").assertIsDisplayed()
        composeRule.onNodeWithText("Удалить").performClick()

        assertTrue(confirmed)
    }

    @Test
    @Tag("TST01-087")
    @Tag("SPC01-019")
    fun `cancel button dismisses confirmation without deleting`() {
        var confirmed = false
        var cancelled = false
        setDetailContent(
            state = SavedListDetailUiState(
                shoppingList = shoppingList(),
                showDeleteConfirmation = true,
            ),
            onDeleteConfirmed = { confirmed = true },
            onDeleteCancelled = { cancelled = true },
        )

        composeRule.onNodeWithText("Отмена").performClick()

        assertTrue(cancelled)
        assertFalse(confirmed)
    }

    @Test
    @Tag("TST01-089")
    @Tag("SPC01-018")
    fun `delete button opens confirmation and confirm requests deletion`() {
        var confirmed = false
        composeRule.setContent {
            var state by remember {
                mutableStateOf(SavedListDetailUiState(shoppingList = shoppingList()))
            }
            SavedListDetailScreen(
                state = state,
                onDeleteClicked = { state = state.copy(showDeleteConfirmation = true) },
                onDeleteConfirmed = { confirmed = true },
                onDeleteCancelled = {},
            )
        }

        composeRule.onNodeWithText("Удалить список").performClick()
        composeRule.onNodeWithText("Удалить список?").assertIsDisplayed()
        composeRule.onNodeWithText("Удалить").performClick()

        assertTrue(confirmed)
    }

    private fun setDetailContent(
        state: SavedListDetailUiState,
        onDeleteConfirmed: () -> Unit = {},
        onDeleteCancelled: () -> Unit = {},
    ) {
        composeRule.setContent {
            SavedListDetailScreen(
                state = state,
                onDeleteClicked = {},
                onDeleteConfirmed = onDeleteConfirmed,
                onDeleteCancelled = onDeleteCancelled,
            )
        }
    }

    private fun shoppingList() = ShoppingList(
        id = 7L,
        title = "Продукты",
        items = listOf(
            ReceiptItem(
                name = "Молоко",
                price = BigDecimal("89.90"),
                quantity = BigDecimal("2"),
            ),
        ),
        createdAt = 100L,
    )
}
