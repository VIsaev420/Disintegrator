package com.example.desintegrator.data.recognition

class ApiKeySource(
    private val buildConfigKey: String,
    private val fileKey: () -> String,
) {
    fun resolve(): String = buildConfigKey.trim().ifBlank { fileKey() }
}
