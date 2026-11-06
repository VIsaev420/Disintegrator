package com.example.desintegrator.data.recognition

import kotlinx.serialization.Serializable
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface KimiApiService {
    @POST("chat/completions")
    suspend fun recognize(
        @Header("Authorization") authorization: String,
        @Body request: KimiRequest,
    ): KimiResponse
}

@Serializable
data class KimiResponse(
    val choices: List<KimiChoice>,
)

@Serializable
data class KimiChoice(
    val message: KimiResponseMessage,
)

@Serializable
data class KimiResponseMessage(
    val content: String?,
)
