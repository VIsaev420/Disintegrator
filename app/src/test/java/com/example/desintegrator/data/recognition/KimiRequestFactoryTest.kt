package com.example.desintegrator.data.recognition

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import com.example.desintegrator.domain.port.RecognitionSource
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.jupiter.api.Tag

class KimiRequestFactoryTest {
    @Test
    @Tag("TST01-029")
    @Tag("SPC02-001")
    fun `builds anthropic messages vision request with receipt schema`() {
        val request = KimiRequestFactory(model = "kimi-test").create("aGVsbG8=")

        val body = Json.parseToJsonElement(Json.encodeToString(request)).jsonObject
        assertEquals("kimi-test", body.getValue("model").jsonPrimitive.content)
        assertTrue(body.getValue("max_tokens").jsonPrimitive.int >= 8192)

        val prompt = body.getValue("system").jsonPrimitive.content
        listOf("store", "date", "items", "name", "price", "quantity", "total")
            .forEach { field -> assertTrue(prompt.contains(field)) }

        val message = body.getValue("messages").jsonArray.single().jsonObject
        assertEquals("user", message.getValue("role").jsonPrimitive.content)
        val image = message.getValue("content").jsonArray.single().jsonObject
        assertEquals("image", image.getValue("type").jsonPrimitive.content)
        val source = image.getValue("source").jsonObject
        assertEquals("base64", source.getValue("type").jsonPrimitive.content)
        assertEquals("image/jpeg", source.getValue("media_type").jsonPrimitive.content)
        assertEquals("aGVsbG8=", source.getValue("data").jsonPrimitive.content)
    }

    @Test
    @Tag("TST06-001")
    @Tag("SPC06-001")
    fun `list source builds list prompt without receipt metadata fields`() {
        val request = KimiRequestFactory(model = "kimi-test").create("aGVsbG8=", RecognitionSource.LIST)

        val prompt = Json.parseToJsonElement(Json.encodeToString(request)).jsonObject
            .getValue("system").jsonPrimitive.content

        assertTrue(prompt.contains("список покупок"))
        assertTrue(prompt.contains("items"))
        assertTrue(prompt.contains("quantity"))
        listOf("store", "date", "total", "price")
            .forEach { field -> assertFalse("prompt must not contain $field", prompt.contains(field)) }
    }

    @Test
    @Tag("TST06-002")
    @Tag("SPC06-002")
    fun `receipt source keeps receipt prompt unchanged`() {
        val request = KimiRequestFactory(model = "kimi-test").create("aGVsbG8=", RecognitionSource.RECEIPT)

        val prompt = Json.parseToJsonElement(Json.encodeToString(request)).jsonObject
            .getValue("system").jsonPrimitive.content

        assertTrue(prompt.contains("кассового чека"))
        listOf("store", "date", "items", "total")
            .forEach { field -> assertTrue(prompt.contains(field)) }
    }
}
