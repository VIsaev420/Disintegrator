package com.example.desintegrator.data.recognition

import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.jupiter.api.Tag

class ApiKeySourceTest {
    @Test
    @Tag("TST02-007")
    @Tag("SPC02-004")
    fun `prefers build config key over file key`() {
        val source = ApiKeySource(buildConfigKey = "build-key", fileKey = { "file-key" })

        assertEquals("build-key", source.resolve())
    }

    @Test
    @Tag("TST02-008")
    @Tag("SPC02-004")
    fun `falls back to file key when build config is blank`() {
        val source = ApiKeySource(buildConfigKey = "", fileKey = { "file-key" })

        assertEquals("file-key", source.resolve())
    }

    @Test
    @Tag("TST02-009")
    @Tag("SPC02-004")
    fun `returns blank when neither source has a key`() {
        val source = ApiKeySource(buildConfigKey = "  ", fileKey = { "" })

        assertEquals("", source.resolve())
    }
}
