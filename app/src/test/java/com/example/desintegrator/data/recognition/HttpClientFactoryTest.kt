package com.example.desintegrator.data.recognition

import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.jupiter.api.Tag
import java.util.concurrent.TimeUnit

class HttpClientFactoryTest {
    @Test
    @Tag("TST02-010")
    @Tag("SPC01-009")
    fun `configures timeouts for long llm requests`() {
        val client = HttpClientFactory().create()

        assertEquals(15L, client.connectTimeoutMillis.toLong().let { TimeUnit.MILLISECONDS.toSeconds(it) })
        assertEquals(120L, TimeUnit.MILLISECONDS.toSeconds(client.readTimeoutMillis.toLong()))
        assertEquals(120L, TimeUnit.MILLISECONDS.toSeconds(client.writeTimeoutMillis.toLong()))
    }
}
