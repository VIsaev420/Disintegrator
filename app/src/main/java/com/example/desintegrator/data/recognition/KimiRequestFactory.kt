package com.example.desintegrator.data.recognition

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

class KimiRequestFactory(
    private val model: String,
) {
    fun create(imageBase64: String): KimiRequest = KimiRequest(
        model = model,
        messages = listOf(
            KimiMessage(
                role = "system",
                content = listOf(KimiContent(type = "text", text = RECEIPT_PROMPT)),
            ),
            KimiMessage(
                role = "user",
                content = listOf(
                    KimiContent(
                        type = "image_url",
                        imageUrl = KimiImageUrl(url = "data:image/jpeg;base64,$imageBase64"),
                    ),
                ),
            ),
        ),
        responseFormat = KimiResponseFormat(type = "json_object"),
    )

    private companion object {
        const val RECEIPT_PROMPT = """
            Извлеки данные из фотографии кассового чека. Верни только JSON-объект со схемой:
            {"store": string|null, "date": string|null, "items": [{"name": string|null, "price": number|string|null, "quantity": number|string|null}], "total": number|string|null}.
            Не пропускай позиции с нераспознанными полями: используй null. Не добавляй пояснений и markdown.
        """
    }
}

@Serializable
data class KimiRequest(
    val model: String,
    val messages: List<KimiMessage>,
    @SerialName("response_format") val responseFormat: KimiResponseFormat,
)

@Serializable
data class KimiMessage(
    val role: String,
    val content: List<KimiContent>,
)

@Serializable
data class KimiContent(
    val type: String,
    val text: String? = null,
    @SerialName("image_url") val imageUrl: KimiImageUrl? = null,
)

@Serializable
data class KimiImageUrl(
    val url: String,
)

@Serializable
data class KimiResponseFormat(
    val type: String,
)
