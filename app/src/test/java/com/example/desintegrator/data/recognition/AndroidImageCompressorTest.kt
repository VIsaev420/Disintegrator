package com.example.desintegrator.data.recognition

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.jupiter.api.Tag
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.ByteArrayOutputStream
import java.util.Random

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class AndroidImageCompressorTest {
    @Test
    @Tag("TST01-031")
    @Tag("SPC01-003")
    fun `compresses large image below target size and resolution`() {
        val input = noisyJpeg(width = 1800, height = 2400)
        val compressor = AndroidImageCompressor(maxBytes = 1_000_000, maxDimension = 2048)
        assertTrue(input.size > 1_000_000)

        val result = Base64.decode(compressor.compressToBase64(input), Base64.DEFAULT)

        assertTrue("Compressed size was ${result.size}", result.size <= 1_000_000)
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(result, 0, result.size, bounds)
        assertTrue(bounds.outWidth in 1..2048)
        assertTrue(bounds.outHeight in 1..2048)
    }

    @Test
    @Tag("TST01-038")
    @Tag("SPC01-003")
    fun `calculates power of two sample size before decoding`() {
        assertEquals(1, calculateInSampleSize(width = 2000, height = 1000, maxDimension = 2048))
        assertEquals(2, calculateInSampleSize(width = 8000, height = 2000, maxDimension = 2048))
        assertEquals(4, calculateInSampleSize(width = 10000, height = 5000, maxDimension = 2048))
    }

    @Test
    @Tag("TST01-032")
    @Tag("SPC01-003")
    fun `returns base64 encoded jpeg`() {
        val input = noisyJpeg(width = 8, height = 8)
        val compressor = AndroidImageCompressor()

        val result = Base64.decode(compressor.compressToBase64(input), Base64.DEFAULT)

        assertEquals(0xFF.toByte(), result[0])
        assertEquals(0xD8.toByte(), result[1])
        assertEquals(0xFF.toByte(), result[2])
    }

    private fun noisyJpeg(width: Int, height: Int): ByteArray {
        val random = Random(1)
        val pixels = IntArray(width * height) { random.nextInt() or 0xFF000000.toInt() }
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        bitmap.setPixels(pixels, 0, width, 0, 0, width, height)
        return ByteArrayOutputStream().use { output ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, output)
            output.toByteArray()
        }
    }
}
