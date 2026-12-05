package com.example.desintegrator.data.recognition

import com.example.desintegrator.domain.model.ReceiptItem
import com.example.desintegrator.domain.port.RecognitionError
import com.example.desintegrator.domain.port.RecognitionResult
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.jupiter.api.Tag
import java.math.BigDecimal

class ReceiptResponseParserTest {
    private val parser = ReceiptResponseParser()

    @Test
    @Tag("TST01-012")
    @Tag("SPC01-004")
    fun `parses valid receipt json`() {
        val result = parser.parse(golden("valid.json"))

        assertEquals(
            RecognitionResult.Success(
                listOf(
                    ReceiptItem("Молоко", BigDecimal("79.90"), BigDecimal.ONE),
                    ReceiptItem("Хлеб", BigDecimal("45.00"), BigDecimal("2")),
                ),
                store = "Пятёрочка",
                date = "2026-10-30",
            ),
            result,
        )
    }

    @Test
    @Tag("TST01-013")
    @Tag("SPC01-004")
    fun `extracts json from surrounding text`() {
        val result = parser.parse(golden("wrapped.json"))

        assertEquals(
            RecognitionResult.Success(
                listOf(ReceiptItem("Кефир", BigDecimal("89.50"), BigDecimal.ONE)),
                store = "Пятёрочка",
                date = "2026-10-30",
            ),
            result,
        )
    }

    @Test
    @Tag("TST01-014")
    @Tag("SPC01-004")
    fun `extracts json from markdown fence`() {
        val result = parser.parse(golden("markdown.json"))

        assertEquals(
            RecognitionResult.Success(
                listOf(ReceiptItem("Сыр", BigDecimal("249.99"), BigDecimal.ONE)),
                store = "Пятёрочка",
                date = "2026-10-30",
            ),
            result,
        )
    }

    @Test
    @Tag("TST01-015")
    @Tag("SPC01-007")
    fun `keeps items with missing names and prices`() {
        val result = parser.parse(golden("partial.json"))

        assertEquals(
            RecognitionResult.Success(
                listOf(ReceiptItem(""), ReceiptItem("")),
                store = "Пятёрочка",
                date = "2026-10-30",
            ),
            result,
        )
    }

    @Test
    @Tag("TST01-016")
    @Tag("SPC01-006")
    fun `rejects malformed json`() {
        val result = parser.parse(golden("broken.json"))

        assertEquals(RecognitionResult.Failure(RecognitionError.InvalidResponse), result)
    }

    @Test
    @Tag("TST01-017")
    @Tag("SPC01-006")
    fun `rejects valid json with wrong schema`() {
        val result = parser.parse(golden("wrong-schema.json"))

        assertEquals(RecognitionResult.Failure(RecognitionError.InvalidResponse), result)
    }

    @Test
    @Tag("TST01-018")
    @Tag("SPC01-004")
    fun `accepts empty items list`() {
        val result = parser.parse(golden("empty.json"))

        assertEquals(
            RecognitionResult.Success(emptyList(), store = "Пятёрочка", date = "2026-10-30"),
            result,
        )
    }

    @Test
    @Tag("TST01-019")
    @Tag("SPC01-004")
    fun `normalizes numeric and formatted string prices`() {
        val result = parser.parse(
            """{"store":"Shop","date":"2026-10-30","total":null,"items":[{"name":"A","price":"1 299,00 ₽","quantity":1},{"name":"B","price":79.9,"quantity":1}]}""",
        )

        assertEquals(
            RecognitionResult.Success(
                listOf(
                    ReceiptItem("A", BigDecimal("1299.00"), BigDecimal.ONE),
                    ReceiptItem("B", BigDecimal("79.9"), BigDecimal.ONE),
                ),
                store = "Shop",
                date = "2026-10-30",
            ),
            result,
        )
    }

    @Test
    @Tag("TST01-020")
    @Tag("SPC01-007")
    fun `uses single quantity when it is missing or null`() {
        val result = parser.parse(
            """{"store":"Shop","date":"2026-10-30","total":null,"items":[{"name":"A"},{"name":"B","quantity":null}]}""",
        )

        assertEquals(
            RecognitionResult.Success(
                listOf(ReceiptItem("A"), ReceiptItem("B")),
                store = "Shop",
                date = "2026-10-30",
            ),
            result,
        )
    }

    @Test
    @Tag("TST01-021")
    @Tag("SPC01-007")
    fun `trims item names`() {
        val result = parser.parse(
            """{"store":"Shop","date":"2026-10-30","total":null,"items":[{"name":"  Молоко  ","quantity":1}]}""",
        )

        assertEquals(
            RecognitionResult.Success(
                listOf(ReceiptItem("Молоко")),
                store = "Shop",
                date = "2026-10-30",
            ),
            result,
        )
    }

    @Test
    @Tag("TST01-025")
    @Tag("SPC01-004")
    fun `extracts json when surrounding text contains braces`() {
        val result = parser.parse(golden("wrapped-with-braces.json"))

        assertEquals(
            RecognitionResult.Success(emptyList(), store = "Пятёрочка", date = "2026-10-30"),
            result,
        )
    }

    @Test
    @Tag("TST01-026")
    @Tag("SPC04-001")
    fun `accepts response without store`() {
        val result = parser.parse("""{"date":"2026-10-30","items":[],"total":0}""")

        assertEquals(RecognitionResult.Success(emptyList(), date = "2026-10-30"), result)
    }

    @Test
    @Tag("TST01-027")
    @Tag("SPC04-001")
    fun `accepts response without date`() {
        val result = parser.parse("""{"store":"Shop","items":[],"total":0}""")

        assertEquals(RecognitionResult.Success(emptyList(), store = "Shop"), result)
    }

    @Test
    @Tag("TST01-028")
    @Tag("SPC04-001")
    fun `accepts response without total`() {
        val result = parser.parse("""{"store":"Shop","date":"2026-10-30","items":[]}""")

        assertEquals(
            RecognitionResult.Success(emptyList(), store = "Shop", date = "2026-10-30"),
            result,
        )
    }

    @Test
    @Tag("TST04-002")
    @Tag("SPC04-001")
    fun `absent metadata becomes null`() {
        val result = parser.parse("""{"items":[{"name":"Хлеб","quantity":1}]}""")

        assertEquals(
            RecognitionResult.Success(listOf(ReceiptItem("Хлеб")), store = null, date = null),
            result,
        )
    }

    private fun golden(name: String): String =
        requireNotNull(javaClass.getResource("/golden/$name")).readText()
}
