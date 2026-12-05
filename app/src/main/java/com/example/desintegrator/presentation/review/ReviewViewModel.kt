package com.example.desintegrator.presentation.review

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.desintegrator.domain.model.ReceiptItem
import com.example.desintegrator.domain.model.ShoppingList
import com.example.desintegrator.domain.model.suggestListTitle
import com.example.desintegrator.domain.port.EpochClock
import com.example.desintegrator.domain.usecase.SaveList
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EditableReceiptItem(
    val id: Long,
    val name: String,
    val price: String,
    val quantity: String,
)

data class ReviewUiState(
    val items: List<EditableReceiptItem> = emptyList(),
    val title: String = "",
    val isSaving: Boolean = false,
    val error: ReviewError? = null,
)

enum class ReviewError {
    EmptyList,
    InvalidItem,
    SaveFailed,
}

sealed interface ReviewEvent {
    data class Saved(val id: Long) : ReviewEvent
}

@HiltViewModel
class ReviewViewModel @javax.inject.Inject constructor(
    private val saveList: SaveList,
    private val clock: EpochClock,
) : ViewModel() {
    private val _uiState = MutableStateFlow(ReviewUiState())
    val uiState: StateFlow<ReviewUiState> = _uiState.asStateFlow()
    private val _events = MutableSharedFlow<ReviewEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<ReviewEvent> = _events.asSharedFlow()
    private var nextId = 0L
    private var initialized = false
    private var titleSuggestion = ""

    fun initialize(
        items: List<ReceiptItem>,
        store: String? = null,
        date: String? = null,
    ) {
        if (initialized) return
        initialized = true
        val editableItems = items.map { item ->
            EditableReceiptItem(
                id = nextId++,
                name = item.name,
                price = item.price?.toPlainString().orEmpty(),
                quantity = item.quantity.stripTrailingZeros().toPlainString(),
            )
        }
        titleSuggestion = suggestListTitle(store, date, clock.now())
        _uiState.value = ReviewUiState(items = editableItems, title = titleSuggestion)
    }

    fun onTitleChanged(value: String) {
        _uiState.update { it.copy(title = value, error = null) }
    }

    fun onNameChanged(id: Long, value: String) = updateItem(id) { it.copy(name = value) }

    fun onPriceChanged(id: Long, value: String) = updateItem(id) { it.copy(price = value) }

    fun onQuantityChanged(id: Long, value: String) = updateItem(id) { it.copy(quantity = value) }

    fun onDeleteItem(id: Long) {
        _uiState.update { state -> state.copy(items = state.items.filterNot { it.id == id }) }
    }

    fun onAddItem() {
        val item = EditableReceiptItem(id = nextId++, name = "", price = "", quantity = "1")
        _uiState.update { it.copy(items = it.items + item, error = null) }
    }

    fun onSaveClicked() {
        val state = _uiState.value
        if (state.isSaving) return
        if (state.items.isEmpty()) {
            _uiState.update { it.copy(error = ReviewError.EmptyList) }
            return
        }
        val items = runCatching { state.items.map(EditableReceiptItem::toReceiptItem) }.getOrElse {
            _uiState.update { it.copy(error = ReviewError.InvalidItem) }
            return
        }
        _uiState.update { it.copy(isSaving = true, error = null) }
        viewModelScope.launch {
            try {
                val title = _uiState.value.title.trim().ifEmpty { titleSuggestion }
                val id = saveList(
                    ShoppingList(
                        title = title,
                        items = items,
                        createdAt = clock.now(),
                    ),
                )
                _uiState.update { it.copy(isSaving = false) }
                _events.emit(ReviewEvent.Saved(id))
            } catch (error: kotlinx.coroutines.CancellationException) {
                throw error
            } catch (_: Exception) {
                _uiState.update { it.copy(isSaving = false, error = ReviewError.SaveFailed) }
            }
        }
    }

    private fun updateItem(id: Long, transform: (EditableReceiptItem) -> EditableReceiptItem) {
        _uiState.update { state ->
            state.copy(
                items = state.items.map { if (it.id == id) transform(it) else it },
                error = null,
            )
        }
    }
}

private fun EditableReceiptItem.toReceiptItem(): ReceiptItem = ReceiptItem(
    name = name.trim(),
    price = price.trim().takeIf(String::isNotEmpty)?.toBigDecimal(),
    quantity = quantity.trim().toBigDecimal(),
)
