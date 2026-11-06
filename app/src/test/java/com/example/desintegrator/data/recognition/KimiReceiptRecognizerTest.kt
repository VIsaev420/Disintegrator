package com.example.desintegrator.data.recognition

import com.example.desintegrator.domain.model.ReceiptItem
import com.example.desintegrator.domain.port.RecognitionError
import com.example.desintegrator.domain.port.RecognitionResult
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.jupiter.api.Tag
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.math.BigDecimal
import java.util.concurrent.TimeUnit

private val testJson = Json { ignoreUnknownKeys = true }

class KimiReceiptRecognizerTest {
    @Test
    @Tag("TST01-030")
    @Tag("SPC01-004")
    fun `recognizes receipt through retrofit service`() = runTest {
        val server = MockWebServer()
        server.enqueue(
            MockResponse().setBody(
                """{"id":"chatcmpl-1","object":"chat.completion","created":1,"model":"kimi-test","choices":[{"index":0,"message":{"role":"assistant","content":"{\"store\":\"Shop\",\"date\":\"2026-11-06\",\"items\":[{\"name\":\"Milk\",\"price\":10.5,\"quantity\":1}],\"total\":10.5}"},"finish_reason":"stop"}],"usage":{"prompt_tokens":1,"completion_tokens":1,"total_tokens":2}}""",
            ),
        )
        server.start()

        try {
            val recognizer = KimiReceiptRecognizer(
                api = retrofit(server).create(KimiApiService::class.java),
                requestFactory = KimiRequestFactory(model = "kimi-test"),
                imageCompressor = FixedImageCompressor,
                parser = ReceiptResponseParser(),
                networkConnectivity = NetworkConnectivity { true },
                apiKey = "test-key",
            )

            val result = recognizer.recognize(byteArrayOf(1, 2, 3))

            assertEquals(
                RecognitionResult.Success(
                    listOf(ReceiptItem("Milk", BigDecimal("10.5"), BigDecimal.ONE)),
                ),
                result,
            )
            val request = server.takeRequest()
            assertEquals("/v1/chat/completions", request.path)
            assertEquals("Bearer test-key", request.getHeader("Authorization"))
        } finally {
            server.shutdown()
        }
    }

    @Test
    @Tag("TST01-033")
    @Tag("SPC01-008")
    fun `maps unavailable connection to no network`() = runTest {
        val server = MockWebServer()
        server.start()
        server.shutdown()

        val result = recognizer(server).recognize(byteArrayOf(1))

        assertEquals(RecognitionResult.Failure(RecognitionError.NoNetwork), result)
    }

    @Test
    @Tag("TST01-034")
    @Tag("SPC01-009")
    fun `maps read timeout to timeout failure`() = runTest {
        val server = MockWebServer()
        server.enqueue(MockResponse().setHeadersDelay(1, TimeUnit.SECONDS))
        server.start()

        try {
            val client = OkHttpClient.Builder()
                .readTimeout(50, TimeUnit.MILLISECONDS)
                .build()
            val result = recognizer(server, client = client).recognize(byteArrayOf(1))

            assertEquals(RecognitionResult.Failure(RecognitionError.Timeout), result)
        } finally {
            server.shutdown()
        }
    }

    @Test
    @Tag("TST01-035")
    @Tag("SPC01-009")
    fun `maps client and server http errors to api failure`() = runTest {
        for (status in listOf(401, 500)) {
            val server = MockWebServer()
            server.enqueue(
                MockResponse().setResponseCode(status).setBody(
                    """{"error":{"message":"request failed","type":"api_error","code":"error"}}""",
                ),
            )
            server.start()

            try {
                val result = recognizer(server).recognize(byteArrayOf(1))

                assertEquals(
                    "HTTP $status",
                    RecognitionResult.Failure(RecognitionError.Api(status)),
                    result,
                )
            } finally {
                server.shutdown()
            }
        }
    }

    @Test
    @Tag("TST01-036")
    @Tag("SPC01-006")
    fun `maps malformed success response to invalid response`() = runTest {
        val server = MockWebServer()
        server.enqueue(MockResponse().setBody("""{"choices":["""))
        server.start()

        try {
            val result = recognizer(server).recognize(byteArrayOf(1))

            assertEquals(RecognitionResult.Failure(RecognitionError.InvalidResponse), result)
        } finally {
            server.shutdown()
        }
    }

    @Test
    @Tag("TST01-037")
    @Tag("SPC01-010")
    fun `rejects blank api key before network request`() = runTest {
        val server = MockWebServer()
        server.enqueue(
            MockResponse().setBody(
                """{"choices":[{"message":{"content":"{\"store\":\"Shop\",\"date\":\"2026-11-06\",\"items\":[],\"total\":0}"}}]}""",
            ),
        )
        server.start()

        try {
            val result = recognizer(server, apiKey = "").recognize(byteArrayOf(1))

            assertEquals(RecognitionResult.Failure(RecognitionError.MissingApiKey), result)
            assertEquals(0, server.requestCount)
        } finally {
            server.shutdown()
        }
    }

    @Test
    @Tag("TST01-039")
    @Tag("SPC01-008")
    fun `skips network request when device is offline`() = runTest {
        val server = MockWebServer()
        server.enqueue(MockResponse())
        server.start()

        try {
            val result = recognizer(server, isOnline = false).recognize(byteArrayOf(1))

            assertEquals(RecognitionResult.Failure(RecognitionError.NoNetwork), result)
            assertEquals(0, server.requestCount)
        } finally {
            server.shutdown()
        }
    }

    private fun recognizer(
        server: MockWebServer,
        apiKey: String = "test-key",
        client: OkHttpClient? = null,
        isOnline: Boolean = true,
    ): KimiReceiptRecognizer = KimiReceiptRecognizer(
        api = retrofit(server, client).create(KimiApiService::class.java),
        requestFactory = KimiRequestFactory(model = "kimi-test"),
        imageCompressor = FixedImageCompressor,
        parser = ReceiptResponseParser(),
        networkConnectivity = NetworkConnectivity { isOnline },
        apiKey = apiKey,
    )

    private fun retrofit(server: MockWebServer, client: OkHttpClient? = null): Retrofit =
        Retrofit.Builder()
            .baseUrl(server.url("/v1/"))
            .apply { client?.let(::client) }
            .addConverterFactory(
                testJson.asConverterFactory("application/json".toMediaType()),
            )
            .build()
}

private object FixedImageCompressor : ImageCompressor {
    override fun compressToBase64(imageBytes: ByteArray): String = "aW1hZ2U="
}
