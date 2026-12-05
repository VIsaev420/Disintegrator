package com.example.desintegrator.presentation.pickimage

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.desintegrator.domain.port.RecognitionError
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.jupiter.api.Tag
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class PickImageScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    @Tag("TST01-053")
    @Tag("SPC01-001")
    fun `shows selected photo preview and enabled recognition action`() {
        composeRule.setContent {
            PickImageScreen(
                state = PickImageUiState(selectedImageUri = "content://photos/1"),
                previewBitmap = Bitmap.createBitmap(2, 2, Bitmap.Config.ARGB_8888).asImageBitmap(),
                onPickImage = {},
                onRecognize = {},
                onRetry = {},
                onSourceType = {},
            )
        }

        composeRule.onNodeWithContentDescription("Предпросмотр чека").assertIsDisplayed()
        composeRule.onNodeWithText("Фото будет отправлено в Kimi для распознавания").assertIsDisplayed()
        composeRule.onNodeWithText("Распознать").assertIsEnabled()
    }

    @Test
    @Tag("TST01-057")
    @Tag("SPC01-008")
    fun `shows network error and retries on user action`() {
        var retries = 0
        composeRule.setContent {
            PickImageScreen(
                state = PickImageUiState(
                    selectedImageUri = "content://photos/1",
                    error = RecognitionError.NoNetwork,
                ),
                previewBitmap = null,
                onPickImage = {},
                onRecognize = {},
                onRetry = { retries++ },
                onSourceType = {},
            )
        }

        composeRule.onNodeWithText("Нет соединения").assertIsDisplayed()
        composeRule.onNodeWithText("Повторить").performClick()
        assertEquals(1, retries)
    }

    @Test
    @Tag("TST01-058")
    @Tag("SPC01-005")
    fun `shows loading and disables recognition action`() {
        composeRule.setContent {
            PickImageScreen(
                state = PickImageUiState(
                    selectedImageUri = "content://photos/1",
                    isLoading = true,
                ),
                previewBitmap = null,
                onPickImage = {},
                onRecognize = {},
                onRetry = {},
                onSourceType = {},
            )
        }

        composeRule.onNodeWithText("Распознаём чек…").assertIsDisplayed()
        composeRule.onNodeWithText("Распознать").assertIsNotEnabled()
    }

    @Test
    @Tag("TST06-011")
    @Tag("SPC06-002")
    fun `source type chips report selection`() {
        var selected: com.example.desintegrator.domain.port.RecognitionSource? = null
        composeRule.setContent {
            PickImageScreen(
                state = PickImageUiState(),
                previewBitmap = null,
                onPickImage = {},
                onRecognize = {},
                onRetry = {},
                onSourceType = { selected = it },
            )
        }

        composeRule.onNodeWithText("Чек").assertIsDisplayed()
        composeRule.onNodeWithText("Рукописный список").performClick()

        assertEquals(com.example.desintegrator.domain.port.RecognitionSource.LIST, selected)
    }
}
