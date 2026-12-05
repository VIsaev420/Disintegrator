package com.example.desintegrator.data.recognition

import com.example.desintegrator.domain.model.ReceiptItem
import com.example.desintegrator.domain.port.RecognitionError
import com.example.desintegrator.domain.port.RecognitionResult
import com.example.desintegrator.domain.port.RecognitionSource
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.jupiter.api.Tag
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.math.BigDecimal
import java.util.concurrent.TimeUnit

private val testJson = Json { ignoreUnknownKeys = true }

private const val LIST_JSON =
    "{\\\"items\\\":[{\\\"name\\\":\\\"Молоко\\\",\\\"quantity\\\":2}]}"

private const val RECEIPT_JSON =
    "{\\\"store\\\":\\\"Shop\\\",\\\"date\\\":\\\"2026-11-06\\\",\\\"items\\\":[{\\\"name\\\":\\\"Milk\\\",\\\"price\\\":10.5,\\\"quantity\\\":1}],\\\"total\\\":10.5}"

private fun successBody(text: String) =
    """{"id":"msg-1","type":"message","role":"assistant","content":[{"type":"text","text":"$text"}],"model":"kimi-test"}"""

class KimiReceiptRecognizerTest {
    @Test
    @Tag("TST01-030")
    @Tag("SPC01-004")
    @Tag("SPC02-001")
    fun `recognizes receipt through retrofit service`() = runTest {
        val server = MockWebServer()
        server.enqueue(MockResponse().setBody(successBody(RECEIPT_JSON)))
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
                    store = "Shop",
                    date = "2026-11-06",
                ),
                result,
            )
            val request = server.takeRequest()
            assertEquals("/v1/messages", request.path)
            assertEquals("Bearer test-key", request.getHeader("Authorization"))
            assertEquals("2023-06-01", request.getHeader("anthropic-version"))
        } finally {
            server.shutdown()
        }
    }

    @Test
    @Tag("TST06-004")
    @Tag("SPC06-001")
    @Tag("SPC06-002")
    fun `list source type produces list prompt in request`() = runTest {
        val server = MockWebServer()
        server.enqueue(MockResponse().setBody(successBody(LIST_JSON)))
        server.start()

        try {
            val result = recognizer(server).recognize(byteArrayOf(1), RecognitionSource.LIST)

            assertEquals(
                RecognitionResult.Success(
                    listOf(ReceiptItem("Молоко", null, java.math.BigDecimal("2"))),
                ),
                result,
            )
            val body = server.takeRequest().body.readUtf8()
            assertTrue(body.contains("список покупок"))
            assertFalse(body.contains("кассового чека"))
        } finally {
            server.shutdown()
        }
    }

    @Test
    @Tag("TST02-004")
    @Tag("SPC02-002")
    fun `concatenates text of multiple content blocks before parsing`() = runTest {
        val server = MockWebServer()
        server.enqueue(
            MockResponse().setBody(
                """{"content":[{"type":"text","text":"Recognized receipt: "},{"type":"text","text":"$RECEIPT_JSON"}]}""",
            ),
        )
        server.start()

        try {
            val result = recognizer(server).recognize(byteArrayOf(1))

            assertEquals(
                RecognitionResult.Success(
                    listOf(ReceiptItem("Milk", BigDecimal("10.5"), BigDecimal.ONE)),
                    store = "Shop",
                    date = "2026-11-06",
                ),
                result,
            )
        } finally {
            server.shutdown()
        }
    }

    @Test
    @Tag("TST02-005")
    @Tag("SPC02-003")
    fun `maps empty content array to invalid response`() = runTest {
        val server = MockWebServer()
        server.enqueue(MockResponse().setBody("""{"content":[]}"""))
        server.start()

        try {
            val result = recognizer(server).recognize(byteArrayOf(1))

            assertEquals(RecognitionResult.Failure(RecognitionError.InvalidResponse), result)
        } finally {
            server.shutdown()
        }
    }

    @Test
    @Tag("TST02-006")
    @Tag("SPC02-003")
    fun `maps empty text block to invalid response`() = runTest {
        val server = MockWebServer()
        server.enqueue(MockResponse().setBody("""{"content":[{"type":"text","text":""}]}"""))
        server.start()

        try {
            val result = recognizer(server).recognize(byteArrayOf(1))

            assertEquals(RecognitionResult.Failure(RecognitionError.InvalidResponse), result)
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
                    """{"type":"error","error":{"type":"api_error","message":"request failed"}}""",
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
        server.enqueue(MockResponse().setBody("""{"content":["""))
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
    @Tag("SPC02-004")
    fun `rejects blank api key before network request`() = runTest {
        val server = MockWebServer()
        server.enqueue(MockResponse().setBody(successBody(RECEIPT_JSON)))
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
