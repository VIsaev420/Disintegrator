package com.example.desintegrator.presentation.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun SavedListDetailRoute(
    listId: Long,
    onDeleted: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SavedListDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    LaunchedEffect(viewModel, listId) {
        viewModel.load(listId)
    }
    LaunchedEffect(viewModel) {
        viewModel.events.collect {
            when (it) {
                SavedListDetailEvent.Deleted -> onDeleted()
            }
        }
    }
    SavedListDetailScreen(
        state = state,
        onDeleteClicked = viewModel::onDeleteClicked,
        onDeleteConfirmed = viewModel::onDeleteConfirmed,
        onDeleteCancelled = viewModel::onDeleteCancelled,
        modifier = modifier,
    )
}

@Composable
fun SavedListDetailScreen(
    state: SavedListDetailUiState,
    onDeleteClicked: () -> Unit,
    onDeleteConfirmed: () -> Unit,
    onDeleteCancelled: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shoppingList = state.shoppingList
    if (state.isLoading) {
        CircularProgressIndicator(modifier = modifier.padding(16.dp))
    } else if (shoppingList != null) {
        LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text(shoppingList.title, style = MaterialTheme.typography.headlineMedium)
            }
            items(shoppingList.items) { receiptItem ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(receiptItem.name, style = MaterialTheme.typography.titleMedium)
                        Text("Количество: ${receiptItem.quantity.stripTrailingZeros().toPlainString()}")
                        receiptItem.price?.let { price ->
                            Text("Цена: ${price.toPlainString()} ₽")
                        }
                    }
                }
            }
            item {
                Button(onClick = onDeleteClicked, enabled = !state.isDeleting) {
                    Text(if (state.isDeleting) "Удаление…" else "Удалить список")
                }
            }
        }
    }

    if (state.showDeleteConfirmation) {
        AlertDialog(
            onDismissRequest = onDeleteCancelled,
            title = { Text("Удалить список?") },
            text = { Text("Список и все позиции будут удалены") },
            confirmButton = {
                TextButton(onClick = onDeleteConfirmed, enabled = !state.isDeleting) {
                    Text("Удалить")
                }
            },
            dismissButton = {
                TextButton(onClick = onDeleteCancelled, enabled = !state.isDeleting) {
                    Text("Отмена")
                }
            },
        )
    }
}
