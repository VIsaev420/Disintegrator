package com.example.desintegrator.data.recognition

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.jupiter.api.Tag

class KimiResponseModelsTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    @Tag("TST02-001")
    @Tag("SPC02-002")
    fun `decodes anthropic response with text content blocks`() {
        val raw = """
            {"id":"msg-1","type":"message","role":"assistant",
             "content":[{"type":"text","text":"{\"store\":\"Shop\"}"}],
             "model":"kimi-test","stop_reason":"end_turn",
             "usage":{"input_tokens":1,"output_tokens":2}}
        """.trimIndent()

        val response = json.decodeFromString(KimiResponse.serializer(), raw)

        assertEquals(1, response.content.size)
        assertEquals("text", response.content[0].type)
        assertEquals("{\"store\":\"Shop\"}", response.content[0].text)
    }

    @Test
    @Tag("TST02-002")
    @Tag("SPC02-003")
    fun `tolerates content blocks without text`() {
        val raw = """
            {"content":[{"type":"thinking"},{"type":"text","text":"{}"}]}
        """.trimIndent()

        val response = json.decodeFromString(KimiResponse.serializer(), raw)

        assertNull(response.content[0].text)
        assertEquals("{}", response.content[1].text)
    }

    @Test
    @Tag("TST02-003")
    @Tag("SPC02-003")
    fun `decodes empty content array`() {
        val response = json.decodeFromString(KimiResponse.serializer(), """{"content":[]}""")

        assertEquals(0, response.content.size)
    }
}
