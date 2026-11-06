package com.example.desintegrator.domain.usecase

import com.example.desintegrator.domain.port.ReceiptRecognizer
import com.example.desintegrator.domain.port.RecognitionResult

class RecognizeReceipt(
    private val receiptRecognizer: ReceiptRecognizer,
) {
    suspend operator fun invoke(imageBytes: ByteArray): RecognitionResult =
        receiptRecognizer.recognize(imageBytes)
}
