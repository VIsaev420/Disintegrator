package com.example.desintegrator.data.recognition

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import java.io.ByteArrayOutputStream
import kotlin.math.max
import kotlin.math.roundToInt

class AndroidImageCompressor(
    private val maxBytes: Int = 1_000_000,
    private val maxDimension: Int = 2048,
) : ImageCompressor {
    override fun compressToBase64(imageBytes: ByteArray): String {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size, bounds)
        val options = BitmapFactory.Options().apply {
            inSampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, maxDimension)
        }
        val source = requireNotNull(BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size, options)) {
            "Unsupported image data"
        }
        var bitmap = source.fitWithin(maxDimension)
        if (bitmap !== source) source.recycle()

        while (true) {
            for (quality in 90 downTo 20 step 10) {
                val compressed = ByteArrayOutputStream().use { output ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, quality, output)
                    output.toByteArray()
                }
                if (compressed.size <= maxBytes) {
                    return Base64.encodeToString(compressed, Base64.NO_WRAP)
                }
            }
            check(bitmap.width > 1 || bitmap.height > 1) { "Unable to compress image to $maxBytes bytes" }
            val previous = bitmap
            bitmap = Bitmap.createScaledBitmap(
                bitmap,
                max(1, (bitmap.width * 0.8).roundToInt()),
                max(1, (bitmap.height * 0.8).roundToInt()),
                true,
            )
            previous.recycle()
        }
    }

    private fun Bitmap.fitWithin(limit: Int): Bitmap {
        val largestDimension = max(width, height)
        if (largestDimension <= limit) return this
        val scale = limit.toFloat() / largestDimension
        return Bitmap.createScaledBitmap(
            this,
            max(1, (width * scale).roundToInt()),
            max(1, (height * scale).roundToInt()),
            true,
        )
    }
}

internal fun calculateInSampleSize(width: Int, height: Int, maxDimension: Int): Int {
    var sampleSize = 1
    while (max(width, height) / (sampleSize * 2) >= maxDimension) {
        sampleSize *= 2
    }
    return sampleSize
}
