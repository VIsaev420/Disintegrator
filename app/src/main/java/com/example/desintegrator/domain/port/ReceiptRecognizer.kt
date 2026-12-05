package com.example.desintegrator.domain.port

import com.example.desintegrator.domain.model.ReceiptItem

enum class RecognitionSource {
    RECEIPT,
    LIST,
}

interface ReceiptRecognizer {
    suspend fun recognize(
        imageBytes: ByteArray,
        source: RecognitionSource = RecognitionSource.RECEIPT,
    ): RecognitionResult
}

sealed interface RecognitionResult {
    data class Success(
        val items: List<ReceiptItem>,
        val store: String? = null,
        val date: String? = null,
    ) : RecognitionResult

    data class Failure(val error: RecognitionError) : RecognitionResult
}

sealed interface RecognitionError {
    data object NoNetwork : RecognitionError

    data object Timeout : RecognitionError

    data class Api(val statusCode: Int) : RecognitionError

    data object InvalidResponse : RecognitionError

    data object MissingApiKey : RecognitionError

    data object ImageRead : RecognitionError
}
