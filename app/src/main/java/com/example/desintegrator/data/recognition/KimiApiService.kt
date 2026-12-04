package com.example.desintegrator.data.recognition

import kotlinx.serialization.Serializable
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface KimiApiService {
    @POST("messages")
    suspend fun recognize(
        @Header("Authorization") authorization: String,
        @Header("anthropic-version") anthropicVersion: String,
        @Body request: KimiRequest,
    ): KimiResponse
}

@Serializable
data class KimiResponse(
    val content: List<KimiContentBlock>,
)

@Serializable
data class KimiContentBlock(
    val type: String,
    val text: String? = null,
)
