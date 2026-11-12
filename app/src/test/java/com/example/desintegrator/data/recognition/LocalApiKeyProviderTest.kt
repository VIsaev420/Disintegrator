package com.example.desintegrator.data.recognition

import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.jupiter.api.Tag
import org.junit.rules.TemporaryFolder

class LocalApiKeyProviderTest {
    @get:Rule
    val temporaryFolder = TemporaryFolder()

    @Test
    @Tag("TST01-071")
    @Tag("SPC01-010")
    fun `missing local key file returns blank key`() {
        val provider = LocalApiKeyProvider(temporaryFolder.root)

        assertEquals("", provider.load())
    }

    @Test
    @Tag("TST01-072")
    @Tag("SPC01-010")
    fun `loads trimmed key from private local file`() {
        temporaryFolder.newFile("kimi_api_key").writeText("  test-key\n")
        val provider = LocalApiKeyProvider(temporaryFolder.root)

        assertEquals("test-key", provider.load())
    }
}
