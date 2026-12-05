package com.example.desintegrator.presentation.pickimage

import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.desintegrator.domain.port.RecognitionSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun PickImageRoute(
    onRecognized: (List<com.example.desintegrator.domain.model.ReceiptItem>, String?, String?) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PickImageViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val previewBitmap by rememberReceiptBitmap(state.selectedImageUri)
    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        viewModel.onImageSelected(uri?.toString())
    }
    val launchPicker = {
        picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    LaunchedEffect(Unit) {
        launchPicker()
    }
    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is PickImageEvent.Recognized -> onRecognized(event.items, event.store, event.date)
            }
        }
    }

    PickImageScreen(
        state = state,
        previewBitmap = previewBitmap,
        onPickImage = launchPicker,
        onRecognize = viewModel::onRecognizeClicked,
        onRetry = viewModel::onRetryClicked,
        onSourceType = viewModel::onSourceTypeSelected,
        modifier = modifier,
    )
}

@Composable
fun PickImageScreen(
    state: PickImageUiState,
    previewBitmap: ImageBitmap?,
    onPickImage: () -> Unit,
    onRecognize: () -> Unit,
    onRetry: () -> Unit,
    onSourceType: (RecognitionSource) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Новый список", style = MaterialTheme.typography.headlineMedium)
        Text("Фото будет отправлено в Kimi для распознавания")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = state.sourceType == RecognitionSource.RECEIPT,
                onClick = { onSourceType(RecognitionSource.RECEIPT) },
                label = { Text("Чек") },
                enabled = !state.isLoading,
            )
            FilterChip(
                selected = state.sourceType == RecognitionSource.LIST,
                onClick = { onSourceType(RecognitionSource.LIST) },
                label = { Text("Рукописный список") },
                enabled = !state.isLoading,
            )
        }
        Button(onClick = onPickImage, enabled = !state.isLoading) {
            Text("Выбрать фото")
        }
        if (previewBitmap != null) {
            Image(
                bitmap = previewBitmap,
                contentDescription = "Предпросмотр чека",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(360.dp),
                contentScale = ContentScale.Fit,
            )
        } else {
            Text("Выберите фотографию чека")
        }
        if (state.isLoading) {
            CircularProgressIndicator()
            Text("Распознаём чек…")
        }
        state.error?.let { error ->
            Text(error.message(), color = MaterialTheme.colorScheme.error)
            Button(onClick = onRetry) {
                Text("Повторить")
            }
        }
        Button(
            onClick = onRecognize,
            enabled = state.isRecognizeEnabled,
        ) {
            Text("Распознать")
        }
    }
}

private fun com.example.desintegrator.domain.port.RecognitionError.message(): String = when (this) {
    com.example.desintegrator.domain.port.RecognitionError.NoNetwork -> "Нет соединения"
    com.example.desintegrator.domain.port.RecognitionError.Timeout -> "Время ожидания истекло"
    is com.example.desintegrator.domain.port.RecognitionError.Api ->
        "Ошибка сервиса распознавания ($statusCode)"

    com.example.desintegrator.domain.port.RecognitionError.InvalidResponse -> "Не удалось распознать чек"
    com.example.desintegrator.domain.port.RecognitionError.MissingApiKey -> "Настройте ключ Kimi API"
    com.example.desintegrator.domain.port.RecognitionError.ImageRead -> "Не удалось открыть фото"
}

@Composable
private fun rememberReceiptBitmap(uri: String?): androidx.compose.runtime.State<ImageBitmap?> {
    val context = LocalContext.current
    return produceState<ImageBitmap?>(initialValue = null, uri) {
        if (uri == null) return@produceState
        value = withContext(Dispatchers.IO) {
            runCatching {
                val imageUri = android.net.Uri.parse(uri)
                val bounds = context.contentResolver.openInputStream(imageUri)?.use { input ->
                    BitmapFactory.Options().apply { inJustDecodeBounds = true }.also { options ->
                        BitmapFactory.decodeStream(input, null, options)
                    }
                } ?: return@runCatching null
                val options = BitmapFactory.Options().apply {
                    inSampleSize = calculatePreviewSampleSize(bounds.outWidth, bounds.outHeight)
                }
                context.contentResolver.openInputStream(imageUri)?.use { input ->
                    BitmapFactory.decodeStream(input, null, options)?.asImageBitmap()
                }
            }.getOrNull()
        }
    }
}

internal fun calculatePreviewSampleSize(width: Int, height: Int, maxDimension: Int = 1024): Int {
    var sampleSize = 1
    while (maxOf(width, height) / (sampleSize * 2) >= maxDimension) {
        sampleSize *= 2
    }
    return sampleSize
}
