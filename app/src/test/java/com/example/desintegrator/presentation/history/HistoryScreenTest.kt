package com.example.desintegrator.presentation.history

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.desintegrator.domain.model.ShoppingList
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.jupiter.api.Tag
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.TimeZone

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class HistoryScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    @Tag("TST01-080")
    @Tag("SPC01-016")
    fun `saved lists show title and date and open on click`() {
        val defaultTimeZone = TimeZone.getDefault()
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"))
        try {
            var openedId: Long? = null
            composeRule.setContent {
                HistoryScreen(
                    state = HistoryUiState(
                        lists = listOf(
                            ShoppingList(
                                id = 7L,
                                title = "Продукты",
                                items = emptyList(),
                                createdAt = 1_700_000_000_000L,
                            ),
                        ),
                    ),
                    onOpenList = { openedId = it },
                    onNewList = {},
                )
            }

            composeRule.onNodeWithText("Продукты").assertIsDisplayed().performClick()
            composeRule.onNodeWithText("14.11.2023").assertIsDisplayed()
            assertEquals(7L, openedId)
        } finally {
            TimeZone.setDefault(defaultTimeZone)
        }
    }

    @Test
    @Tag("TST01-081")
    @Tag("SPC01-017")
    fun `empty history invites recognition and starts new list`() {
        var newListClicked = false
        composeRule.setContent {
            HistoryScreen(
                state = HistoryUiState(),
                onOpenList = {},
                onNewList = { newListClicked = true },
            )
        }

        composeRule.onNodeWithText("Распознайте первый чек, чтобы создать список").assertIsDisplayed()
        composeRule.onNodeWithText("Новый список").performClick()
        assertTrue(newListClicked)
    }
}
