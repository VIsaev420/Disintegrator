package com.example.desintegrator.data.recognition

import com.example.desintegrator.domain.port.ReceiptRecognizer
import com.example.desintegrator.domain.port.RecognitionError
import com.example.desintegrator.domain.port.RecognitionResult
import com.example.desintegrator.domain.port.RecognitionSource
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.EOFException
import java.io.IOException
import java.net.SocketTimeoutException

class KimiReceiptRecognizer(
    private val api: KimiApiService,
    private val requestFactory: KimiRequestFactory,
    private val imageCompressor: ImageCompressor,
    private val parser: ReceiptResponseParser,
    private val networkConnectivity: NetworkConnectivity,
    private val apiKey: String,
) : ReceiptRecognizer {
    override suspend fun recognize(
        imageBytes: ByteArray,
        source: RecognitionSource,
    ): RecognitionResult {
        if (apiKey.isBlank()) {
            return RecognitionResult.Failure(RecognitionError.MissingApiKey)
        }
        if (!networkConnectivity.isOnline()) {
            return RecognitionResult.Failure(RecognitionError.NoNetwork)
        }
        return try {
            val response = api.recognize(
                authorization = "Bearer $apiKey",
                anthropicVersion = ANTHROPIC_VERSION,
                request = requestFactory.create(imageCompressor.compressToBase64(imageBytes), source),
            )
            val content = response.content
                .filter { it.type == "text" }
                .mapNotNull { it.text }
                .joinToString("")
            if (content.isBlank()) {
                return RecognitionResult.Failure(RecognitionError.InvalidResponse)
            }
            parser.parse(content)
        } catch (_: SocketTimeoutException) {
            RecognitionResult.Failure(RecognitionError.Timeout)
        } catch (error: HttpException) {
            RecognitionResult.Failure(RecognitionError.Api(error.code()))
        } catch (_: SerializationException) {
            RecognitionResult.Failure(RecognitionError.InvalidResponse)
        } catch (_: EOFException) {
            RecognitionResult.Failure(RecognitionError.InvalidResponse)
        } catch (_: IOException) {
            RecognitionResult.Failure(RecognitionError.NoNetwork)
        }
    }

    private companion object {
        const val ANTHROPIC_VERSION = "2023-06-01"
    }
}
