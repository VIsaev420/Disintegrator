package com.example.desintegrator.presentation.pickimage

import app.cash.turbine.test
import com.example.desintegrator.domain.model.ReceiptItem
import com.example.desintegrator.domain.port.ReceiptImageReader
import com.example.desintegrator.domain.port.ReceiptRecognizer
import com.example.desintegrator.domain.port.RecognitionError
import com.example.desintegrator.domain.port.RecognitionResult
import com.example.desintegrator.domain.port.RecognitionSource
import com.example.desintegrator.domain.usecase.RecognizeReceipt
import com.example.desintegrator.test.MainDispatcherRule
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.jupiter.api.Tag

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class PickImageViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    @Tag("TST01-051")
    @Tag("SPC01-001")
    fun `selected photo is available for preview and enables recognition`() {
        val viewModel = createViewModel()

        viewModel.onImageSelected("content://photos/1")

        assertEquals("content://photos/1", viewModel.uiState.value.selectedImageUri)
        assertTrue(viewModel.uiState.value.isRecognizeEnabled)
    }

    @Test
    @Tag("TST01-052")
    @Tag("SPC01-002")
    fun `cancelling photo picker keeps initial state without error`() {
        val viewModel = createViewModel()

        viewModel.onImageSelected(null)

        assertNull(viewModel.uiState.value.selectedImageUri)
        assertFalse(viewModel.uiState.value.isRecognizeEnabled)
        assertNull(viewModel.uiState.value.error)
    }

    @Test
    @Tag("TST01-054")
    @Tag("SPC01-005")
    fun `loading blocks duplicate recognition requests`() = runTest {
        val result = CompletableDeferred<RecognitionResult>()
        val recognizer = BlockingReceiptRecognizer(result)
        val viewModel = createViewModel(recognizer)
        viewModel.onImageSelected("content://photos/1")

        viewModel.onRecognizeClicked()
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.isLoading)
        assertFalse(viewModel.uiState.value.isRecognizeEnabled)
        viewModel.onRecognizeClicked()
        advanceUntilIdle()
        assertEquals(1, recognizer.calls)

        result.complete(RecognitionResult.Success(emptyList()))
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    @Tag("TST01-055")
    @Tag("SPC01-004")
    fun `successful recognition emits items for review`() = runTest {
        val items = listOf(ReceiptItem("Молоко"))
        val viewModel = createViewModel(FakeReceiptRecognizer(RecognitionResult.Success(items)))
        viewModel.onImageSelected("content://photos/1")

        viewModel.events.test {
            viewModel.onRecognizeClicked()
            advanceUntilIdle()

            assertEquals(PickImageEvent.Recognized(items), awaitItem())
            assertFalse(viewModel.uiState.value.isLoading)
            assertNull(viewModel.uiState.value.error)
        }
    }

    @Test
    @Tag("TST01-056")
    @Tag("SPC01-006")
    fun `failed recognition keeps photo and retry reads it again`() = runTest {
        val recognizer = QueueReceiptRecognizer(
            RecognitionResult.Failure(RecognitionError.InvalidResponse),
            RecognitionResult.Success(listOf(ReceiptItem("Хлеб"))),
        )
        val imageReader = FakeReceiptImageReader()
        val viewModel = createViewModel(recognizer, imageReader)
        viewModel.onImageSelected("content://photos/1")

        viewModel.onRecognizeClicked()
        advanceUntilIdle()

        assertEquals(RecognitionError.InvalidResponse, viewModel.uiState.value.error)
        assertEquals("content://photos/1", viewModel.uiState.value.selectedImageUri)
        assertFalse(viewModel.uiState.value.isLoading)

        viewModel.onRetryClicked()
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.error)
        assertEquals(listOf("content://photos/1", "content://photos/1"), imageReader.requests)
    }

    @Test
    @Tag("TST01-073")
    fun `image read failure resets loading and keeps selected photo`() = runTest {
        val viewModel = createViewModel(imageReader = FailingReceiptImageReader())
        viewModel.onImageSelected("content://photos/1")

        viewModel.onRecognizeClicked()
        advanceUntilIdle()

        assertEquals(RecognitionError.ImageRead, viewModel.uiState.value.error)
        assertEquals("content://photos/1", viewModel.uiState.value.selectedImageUri)
        assertFalse(viewModel.uiState.value.isLoading)
        assertTrue(viewModel.uiState.value.isRecognizeEnabled)
    }

    @Test
    @Tag("TST04-005")
    @Tag("SPC04-001")
    fun `recognition event carries store and date metadata`() = runTest {
        val items = listOf(ReceiptItem("Молоко"))
        val recognizer = FakeReceiptRecognizer(
            RecognitionResult.Success(items, store = "Пятёрочка", date = "01.02.26"),
        )
        val viewModel = createViewModel(recognizer)
        viewModel.onImageSelected("content://photos/1")

        viewModel.events.test {
            viewModel.onRecognizeClicked()
            advanceUntilIdle()

            assertEquals(
                PickImageEvent.Recognized(items, store = "Пятёрочка", date = "01.02.26"),
                awaitItem(),
            )
        }
    }

    @Test
    @Tag("TST06-005")
    @Tag("SPC06-002")
    fun `receipt is the default source type`() {
        val viewModel = createViewModel()

        assertEquals(RecognitionSource.RECEIPT, viewModel.uiState.value.sourceType)
    }

    @Test
    @Tag("TST06-006")
    @Tag("SPC06-002")
    fun `selected source type is passed to recognition`() = runTest {
        val recognizer = FakeReceiptRecognizer(RecognitionResult.Success(emptyList()))
        val viewModel = createViewModel(recognizer)
        viewModel.onImageSelected("content://photos/1")

        viewModel.onSourceTypeSelected(RecognitionSource.LIST)
        viewModel.onRecognizeClicked()
        advanceUntilIdle()

        assertEquals(RecognitionSource.LIST, recognizer.lastSource)
    }

    private fun createViewModel(
        recognizer: ReceiptRecognizer = FakeReceiptRecognizer(RecognitionResult.Success(emptyList())),
        imageReader: ReceiptImageReader = FakeReceiptImageReader(),
    ): PickImageViewModel = PickImageViewModel(
        recognizeReceipt = RecognizeReceipt(recognizer),
        imageReader = imageReader,
    )
}

private class FakeReceiptRecognizer(
    private val result: RecognitionResult,
) : ReceiptRecognizer {
    var lastSource: RecognitionSource? = null
        private set

    override suspend fun recognize(
        imageBytes: ByteArray,
        source: RecognitionSource,
    ): RecognitionResult {
        lastSource = source
        return result
    }
}

private class BlockingReceiptRecognizer(
    private val result: CompletableDeferred<RecognitionResult>,
) : ReceiptRecognizer {
    var calls = 0
        private set

    override suspend fun recognize(
        imageBytes: ByteArray,
        source: RecognitionSource,
    ): RecognitionResult {
        calls++
        return result.await()
    }
}

private class QueueReceiptRecognizer(
    private vararg val results: RecognitionResult,
) : ReceiptRecognizer {
    private var nextResult = 0

    override suspend fun recognize(
        imageBytes: ByteArray,
        source: RecognitionSource,
    ): RecognitionResult = results[nextResult++]
}

private class FailingReceiptImageReader : ReceiptImageReader {
    override suspend fun read(uri: String): ByteArray = throw java.io.IOException("Revoked URI")
}

private class FakeReceiptImageReader : ReceiptImageReader {
    val requests = mutableListOf<String>()

    override suspend fun read(uri: String): ByteArray {
        requests += uri
        return byteArrayOf(1, 2, 3)
    }
}
