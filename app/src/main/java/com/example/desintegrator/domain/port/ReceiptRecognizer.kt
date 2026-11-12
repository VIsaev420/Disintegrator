package com.example.desintegrator.domain.port

import com.example.desintegrator.domain.model.ReceiptItem

interface ReceiptRecognizer {
    suspend fun recognize(imageBytes: ByteArray): RecognitionResult
}

sealed interface RecognitionResult {
    data class Success(val items: List<ReceiptItem>) : RecognitionResult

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
