package com.example.desintegrator.data.recognition

import android.content.Context
import android.net.Uri
import com.example.desintegrator.domain.port.ReceiptImageReader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AndroidReceiptImageReader(
    private val context: Context,
) : ReceiptImageReader {
    override suspend fun read(uri: String): ByteArray = withContext(Dispatchers.IO) {
        requireNotNull(
            context.contentResolver.openInputStream(Uri.parse(uri))?.use { it.readBytes() },
        ) { "Unable to read selected image" }
    }
}
