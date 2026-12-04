package com.example.desintegrator.data.recognition

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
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
}
