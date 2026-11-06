package com.example.desintegrator.data.recognition

import kotlinx.serialization.json.Json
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
    @Tag("SPC01-003")
    @Tag("SPC01-004")
    fun `builds json mode vision request with receipt schema`() {
        val request = KimiRequestFactory(model = "kimi-test").create("aGVsbG8=")

        val body = Json.parseToJsonElement(Json.encodeToString(request)).jsonObject
        assertEquals("kimi-test", body.getValue("model").jsonPrimitive.content)
        assertEquals(
            "json_object",
            body.getValue("response_format").jsonObject.getValue("type").jsonPrimitive.content,
        )

        val messages = body.getValue("messages").jsonArray
        val prompt = messages[0].jsonObject.getValue("content").jsonArray[0]
            .jsonObject.getValue("text").jsonPrimitive.content
        listOf("store", "date", "items", "name", "price", "quantity", "total")
            .forEach { field -> assertTrue(prompt.contains(field)) }

        val image = messages[1].jsonObject.getValue("content").jsonArray[0].jsonObject
        assertEquals("image_url", image.getValue("type").jsonPrimitive.content)
        assertEquals(
            "data:image/jpeg;base64,aGVsbG8=",
            image.getValue("image_url").jsonObject.getValue("url").jsonPrimitive.content,
        )
    }
}
