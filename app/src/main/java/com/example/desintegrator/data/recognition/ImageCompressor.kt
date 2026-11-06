package com.example.desintegrator.data.recognition

interface ImageCompressor {
    fun compressToBase64(imageBytes: ByteArray): String
}
