package com.example.desintegrator.domain.usecase

import com.example.desintegrator.domain.model.ReceiptItem
import com.example.desintegrator.domain.port.ReceiptRecognizer
import com.example.desintegrator.domain.port.RecognitionError
import com.example.desintegrator.domain.port.RecognitionResult
import com.example.desintegrator.domain.port.RecognitionSource
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.jupiter.api.Tag

class RecognizeReceiptTest {
    @Test
    @Tag("TST01-022")
    @Tag("SPC01-004")
    fun `returns recognized items on success`() = runTest {
        val items = listOf(ReceiptItem("Молоко"))
        val recognizer = FakeReceiptRecognizer(RecognitionResult.Success(items))
        val recognizeReceipt = RecognizeReceipt(recognizer)
        val imageBytes = byteArrayOf(1, 2, 3)

        val result = recognizeReceipt(imageBytes)

        assertEquals(RecognitionResult.Success(items), result)
        assertArrayEquals(imageBytes, recognizer.receivedImageBytes)
    }

    @Test
    @Tag("TST01-023")
    @Tag("SPC01-008")
    fun `returns network failure from recognizer`() = runTest {
        val recognizeReceipt = RecognizeReceipt(
            FakeReceiptRecognizer(RecognitionResult.Failure(RecognitionError.NoNetwork)),
        )

        val result = recognizeReceipt(byteArrayOf(1, 2, 3))

        assertEquals(RecognitionResult.Failure(RecognitionError.NoNetwork), result)
    }

    @Test
    @Tag("TST01-024")
    @Tag("SPC01-006")
    fun `returns invalid response failure from recognizer`() = runTest {
        val recognizeReceipt = RecognizeReceipt(
            FakeReceiptRecognizer(RecognitionResult.Failure(RecognitionError.InvalidResponse)),
        )

        val result = recognizeReceipt(byteArrayOf(1, 2, 3))

        assertEquals(RecognitionResult.Failure(RecognitionError.InvalidResponse), result)
    }

    @Test
    @Tag("TST06-003")
    @Tag("SPC06-002")
    fun `passes source type to recognizer`() = runTest {
        val listRecognizer = FakeReceiptRecognizer(RecognitionResult.Success(emptyList()))
        val recognizeReceipt = RecognizeReceipt(listRecognizer)

        recognizeReceipt(byteArrayOf(1), RecognitionSource.LIST)

        assertEquals(RecognitionSource.LIST, listRecognizer.receivedSource)

        val defaultRecognizer = FakeReceiptRecognizer(RecognitionResult.Success(emptyList()))
        RecognizeReceipt(defaultRecognizer)(byteArrayOf(1))

        assertEquals(RecognitionSource.RECEIPT, defaultRecognizer.receivedSource)
    }
}

private class FakeReceiptRecognizer(
    private val result: RecognitionResult,
) : ReceiptRecognizer {
    var receivedImageBytes: ByteArray? = null
        private set
    var receivedSource: RecognitionSource? = null
        private set

    override suspend fun recognize(
        imageBytes: ByteArray,
        source: RecognitionSource,
    ): RecognitionResult {
        receivedImageBytes = imageBytes
        receivedSource = source
        return result
    }
}
