package com.example.desintegrator.presentation.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.desintegrator.domain.model.ShoppingList
import com.example.desintegrator.domain.port.ListRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HistoryUiState(
    val lists: List<ShoppingList> = emptyList(),
    val isLoading: Boolean = false,
)

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val repository: ListRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    fun refresh() {
        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            val lists = repository.getLists()
            _uiState.update { it.copy(lists = lists, isLoading = false) }
        }
    }
}
