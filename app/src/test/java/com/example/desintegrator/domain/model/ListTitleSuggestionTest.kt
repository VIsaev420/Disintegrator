package com.example.desintegrator.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.jupiter.api.Tag

class ListTitleSuggestionTest {
    @Test
    @Tag("TST04-003")
    @Tag("SPC04-001")
    fun `store and date build combined title`() {
        assertEquals(
            "Пятёрочка, 11.11.26",
            suggestListTitle("Пятёрочка", "11.11.26", createdAt = 0L),
        )
    }

    @Test
    @Tag("TST04-003")
    @Tag("SPC04-001")
    fun `only store becomes the title`() {
        assertEquals("Пятёрочка", suggestListTitle("Пятёрочка", null, createdAt = 0L))
    }

    @Test
    @Tag("TST04-003")
    @Tag("SPC04-001")
    fun `only date builds receipt title`() {
        assertEquals("Чек от 11.11.26", suggestListTitle(null, "11.11.26", createdAt = 0L))
    }

    @Test
    @Tag("TST04-003")
    @Tag("SPC04-002")
    fun `no metadata falls back to creation date title`() {
        val title = suggestListTitle(null, null, createdAt = 0L)

        assertTrue(title.startsWith("Список покупок от "))
        assertTrue(title.removePrefix("Список покупок от ").matches(Regex("\\d{2}\\.\\d{2}\\.\\d{2}")))
    }

    @Test
    @Tag("TST04-003")
    @Tag("SPC04-001")
    fun `whitespace around metadata is trimmed`() {
        assertEquals(
            "Пятёрочка, 11.11.26",
            suggestListTitle("  Пятёрочка  ", "  11.11.26  ", createdAt = 0L),
        )
        assertEquals("Чек от 11.11.26", suggestListTitle("   ", "11.11.26", createdAt = 0L))
    }
}
