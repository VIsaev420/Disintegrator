package com.example.desintegrator.domain.usecase

import com.example.desintegrator.domain.port.ReceiptRecognizer
import com.example.desintegrator.domain.port.RecognitionResult
import com.example.desintegrator.domain.port.RecognitionSource

class RecognizeReceipt(
    private val receiptRecognizer: ReceiptRecognizer,
) {
    suspend operator fun invoke(
        imageBytes: ByteArray,
        source: RecognitionSource = RecognitionSource.RECEIPT,
    ): RecognitionResult = receiptRecognizer.recognize(imageBytes, source)
}
