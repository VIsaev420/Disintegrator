package com.example.desintegrator.domain.port

interface ReceiptImageReader {
    suspend fun read(uri: String): ByteArray
}
