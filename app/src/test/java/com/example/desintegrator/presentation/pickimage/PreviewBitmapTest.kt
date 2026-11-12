package com.example.desintegrator.presentation.pickimage

import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.jupiter.api.Tag

class PreviewBitmapTest {
    @Test
    @Tag("TST01-077")
    @Tag("SPC01-003")
    fun `large preview uses power of two downsample`() {
        assertEquals(8, calculatePreviewSampleSize(width = 8000, height = 10000))
        assertEquals(1, calculatePreviewSampleSize(width = 1000, height = 800))
    }
}
