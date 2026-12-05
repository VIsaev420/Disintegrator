package com.example.desintegrator.data.recognition

import com.example.desintegrator.domain.model.ReceiptItem
import com.example.desintegrator.domain.port.RecognitionError
import com.example.desintegrator.domain.port.RecognitionResult
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.jsonPrimitive
import java.math.BigDecimal

class ReceiptResponseParser {
    private val json = Json { ignoreUnknownKeys = true }

    fun parse(response: String): RecognitionResult {
        var objectStart = response.indexOf('{')
        while (objectStart >= 0) {
            val objectEnd = findObjectEnd(response, objectStart)
            if (objectEnd >= 0) {
                try {
                    val receipt = json.decodeFromString<ReceiptResponseDto>(
                        response.substring(objectStart, objectEnd + 1),
                    )
                    return RecognitionResult.Success(
                        receipt.items.map { it.toDomain() },
                        store = receipt.store,
                        date = receipt.date,
                    )
                } catch (_: Exception) {
                }
            }
            objectStart = response.indexOf('{', objectStart + 1)
        }
        return RecognitionResult.Failure(RecognitionError.InvalidResponse)
    }

    private fun findObjectEnd(response: String, objectStart: Int): Int {
        var depth = 0
        var inString = false
        var escaped = false
        for (index in objectStart until response.length) {
            val char = response[index]
            if (inString) {
                when {
                    escaped -> escaped = false
                    char == '\\' -> escaped = true
                    char == '"' -> inString = false
                }
                continue
            }
            when (char) {
                '"' -> inString = true
                '{' -> depth++
                '}' -> {
                    depth--
                    if (depth == 0) return index
                }
            }
        }
        return -1
    }

    private fun ReceiptItemDto.toDomain(): ReceiptItem = ReceiptItem(
        name = name.orEmpty().trim(),
        price = price
            ?.takeUnless { it is JsonNull }
            ?.jsonPrimitive
            ?.content
            ?.replace(Regex("[\\s\\p{Z}\\p{Sc}]"), "")
            ?.replace(',', '.')
            ?.let(::parseDecimalOrNull),
        quantity = quantity
            ?.takeUnless { it is JsonNull }
            ?.jsonPrimitive
            ?.content
            ?.replace(',', '.')
            ?.let(::parseDecimalOrNull)
            ?: BigDecimal.ONE,
    )

    private fun parseDecimalOrNull(value: String): BigDecimal? =
        runCatching { BigDecimal(value) }.getOrNull()
}

@Serializable
private data class ReceiptResponseDto(
    val store: String? = null,
    val date: String? = null,
    val items: List<ReceiptItemDto>,
    val total: JsonElement? = null,
)

@Serializable
private data class ReceiptItemDto(
    val name: String? = null,
    val price: JsonElement? = null,
    val quantity: JsonElement? = null,
)
