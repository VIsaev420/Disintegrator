package com.example.desintegrator.data.recognition

import com.example.desintegrator.domain.model.ReceiptItem
import com.example.desintegrator.domain.port.RecognitionError
import com.example.desintegrator.domain.port.RecognitionResult
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.jupiter.api.Tag
import java.math.BigDecimal

class ReceiptResponseParserHandwrittenTest {
    private val parser = ReceiptResponseParser()

    @Test
    @Tag("TST06-007")
    @Tag("SPC06-001")
    fun `parses handwritten list without receipt metadata`() {
        val result = parser.parse(golden("list_valid.json"))

        assertEquals(
            RecognitionResult.Success(
                listOf(
                    ReceiptItem("Молоко", null, BigDecimal("2")),
                    ReceiptItem("Хлеб", null, BigDecimal.ONE),
                    ReceiptItem("Яблоки", null, BigDecimal.ONE),
                ),
            ),
            result,
        )
    }

    @Test
    @Tag("TST06-008")
    @Tag("SPC06-003")
    fun `non numeric quantity falls back to one`() {
        val result = parser.parse(golden("list_nonnumeric_quantity.json"))

        assertEquals(
            RecognitionResult.Success(
                listOf(
                    ReceiptItem("Хлеб", null, BigDecimal.ONE),
                    ReceiptItem("Сыр", null, BigDecimal.ONE),
                ),
            ),
            result,
        )
    }

    @Test
    @Tag("TST06-009")
    @Tag("SPC06-001")
    fun `extracts list json wrapped in prose`() {
        val result = parser.parse(golden("list_junk_wrapper.txt"))

        assertEquals(
            RecognitionResult.Success(
                listOf(
                    ReceiptItem("Молоко", null, BigDecimal("2")),
                    ReceiptItem("Хлеб", null, BigDecimal.ONE),
                ),
            ),
            result,
        )
    }

    @Test
    @Tag("TST06-010")
    @Tag("SPC06-001")
    fun `truncated list response is an invalid response failure`() {
        val result = parser.parse(golden("list_truncated.txt"))

        assertEquals(RecognitionResult.Failure(RecognitionError.InvalidResponse), result)
    }

    private fun golden(name: String): String =
        requireNotNull(javaClass.getResource("/golden/handwritten/$name")) { "Missing golden $name" }
            .readText()
}
