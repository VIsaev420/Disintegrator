package com.example.desintegrator.data.recognition

import com.example.desintegrator.domain.port.RecognitionSource
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

class KimiRequestFactory(
    private val model: String,
    private val maxTokens: Int = 8192,
) {
    fun create(
        imageBase64: String,
        source: RecognitionSource = RecognitionSource.RECEIPT,
    ): KimiRequest = KimiRequest(
        model = model,
        maxTokens = maxTokens,
        system = promptFor(source),
        messages = listOf(
            KimiMessage(
                role = "user",
                content = listOf(
                    KimiContent(
                        type = "image",
                        source = KimiImageSource(
                            type = "base64",
                            mediaType = "image/jpeg",
                            data = imageBase64,
                        ),
                    ),
                ),
            ),
        ),
    )

    private fun promptFor(source: RecognitionSource): String = when (source) {
        RecognitionSource.RECEIPT -> RECEIPT_PROMPT
        RecognitionSource.LIST -> LIST_PROMPT
    }

    private companion object {
        const val RECEIPT_PROMPT = """
            Извлеки данные из фотографии кассового чека. Верни только JSON-объект со схемой:
            {"store": string|null, "date": string|null, "items": [{"name": string|null, "price": number|string|null, "quantity": number|string|null}], "total": number|string|null}.
            Не пропускай позиции с нераспознанными полями: используй null. Не добавляй пояснений и markdown.
        """

        const val LIST_PROMPT = """
            Распознай позиции на фотографии рукописного или печатного список покупок. Верни только JSON-объект со схемой:
            {"items": [{"name": string|null, "quantity": number|string|null}]}.
            Не пропускай позиции с нераспознанными полями: используй null. Не добавляй пояснений и markdown.
        """
    }
}

@Serializable
data class KimiRequest(
    val model: String,
    @SerialName("max_tokens") val maxTokens: Int,
    val system: String,
    val messages: List<KimiMessage>,
)

@Serializable
data class KimiMessage(
    val role: String,
    val content: List<KimiContent>,
)

@Serializable
data class KimiContent(
    val type: String,
    val source: KimiImageSource? = null,
)

@Serializable
data class KimiImageSource(
    val type: String,
    @SerialName("media_type") val mediaType: String,
    val data: String,
)
