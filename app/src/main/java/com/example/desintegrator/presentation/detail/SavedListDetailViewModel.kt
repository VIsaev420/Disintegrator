package com.example.desintegrator.presentation.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.desintegrator.domain.model.ShoppingList
import com.example.desintegrator.domain.port.ListRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SavedListDetailUiState(
    val shoppingList: ShoppingList? = null,
    val isLoading: Boolean = false,
    val showDeleteConfirmation: Boolean = false,
    val isDeleting: Boolean = false,
)

sealed interface SavedListDetailEvent {
    data object Deleted : SavedListDetailEvent
}

@HiltViewModel
class SavedListDetailViewModel @Inject constructor(
    private val repository: ListRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(SavedListDetailUiState())
    val uiState: StateFlow<SavedListDetailUiState> = _uiState.asStateFlow()
    private val _events = Channel<SavedListDetailEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun load(id: Long) {
        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            val shoppingList = repository.getList(id)
            _uiState.update { it.copy(shoppingList = shoppingList, isLoading = false) }
        }
    }

    fun onDeleteClicked() {
        if (_uiState.value.shoppingList == null) return
        _uiState.update { it.copy(showDeleteConfirmation = true) }
    }

    fun onDeleteCancelled() {
        _uiState.update { it.copy(showDeleteConfirmation = false) }
    }

    fun onDeleteConfirmed() {
        val state = _uiState.value
        val id = state.shoppingList?.id ?: return
        if (state.isDeleting) return
        _uiState.update { it.copy(isDeleting = true) }
        viewModelScope.launch {
            repository.deleteList(id)
            _uiState.update { it.copy(isDeleting = false, showDeleteConfirmation = false) }
            _events.send(SavedListDetailEvent.Deleted)
        }
    }
}
