package com.example.desintegrator.presentation.pickimage

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.desintegrator.domain.model.ReceiptItem
import com.example.desintegrator.domain.port.ReceiptImageReader
import com.example.desintegrator.domain.port.RecognitionError
import com.example.desintegrator.domain.port.RecognitionResult
import com.example.desintegrator.domain.port.RecognitionSource
import com.example.desintegrator.domain.usecase.RecognizeReceipt
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PickImageUiState(
    val selectedImageUri: String? = null,
    val isLoading: Boolean = false,
    val error: RecognitionError? = null,
    val sourceType: RecognitionSource = RecognitionSource.RECEIPT,
) {
    val isRecognizeEnabled: Boolean
        get() = selectedImageUri != null && !isLoading
}

sealed interface PickImageEvent {
    data class Recognized(
        val items: List<ReceiptItem>,
        val store: String? = null,
        val date: String? = null,
    ) : PickImageEvent
}

@HiltViewModel
class PickImageViewModel @javax.inject.Inject constructor(
    private val recognizeReceipt: RecognizeReceipt,
    private val imageReader: ReceiptImageReader,
) : ViewModel() {
    private val _uiState = MutableStateFlow(PickImageUiState())
    val uiState: StateFlow<PickImageUiState> = _uiState.asStateFlow()
    private val _events = MutableSharedFlow<PickImageEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<PickImageEvent> = _events.asSharedFlow()

    fun onImageSelected(uri: String?) {
        if (uri == null) return
        _uiState.update { it.copy(selectedImageUri = uri, error = null) }
    }

    fun onSourceTypeSelected(source: RecognitionSource) {
        _uiState.update { it.copy(sourceType = source) }
    }

    fun onRecognizeClicked() {
        if (!_uiState.value.isRecognizeEnabled) return
        val uri = _uiState.value.selectedImageUri ?: return
        val source = _uiState.value.sourceType
        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            val imageBytes = try {
                imageReader.read(uri)
            } catch (error: kotlinx.coroutines.CancellationException) {
                throw error
            } catch (_: java.io.IOException) {
                null
            } catch (_: SecurityException) {
                null
            } catch (_: IllegalArgumentException) {
                null
            }
            if (imageBytes == null) {
                _uiState.update { it.copy(isLoading = false, error = RecognitionError.ImageRead) }
                return@launch
            }
            when (val result = recognizeReceipt(imageBytes, source)) {
                is RecognitionResult.Success -> {
                    _uiState.update { it.copy(isLoading = false) }
                    _events.emit(
                        PickImageEvent.Recognized(result.items, result.store, result.date),
                    )
                }

                is RecognitionResult.Failure -> {
                    _uiState.update { it.copy(isLoading = false, error = result.error) }
                }
            }
        }
    }

    fun onRetryClicked() = onRecognizeClicked()
}
