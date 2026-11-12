package com.example.desintegrator.data.recognition

import java.io.File

class LocalApiKeyProvider(
    private val directory: File,
) {
    fun load(): String {
        val keyFile = File(directory, "kimi_api_key")
        if (!keyFile.isFile) return ""
        return runCatching { keyFile.readText().trim() }.getOrDefault("")
    }
}
