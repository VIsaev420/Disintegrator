package com.example.desintegrator.presentation.review

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.desintegrator.domain.model.ReceiptItem

@Composable
fun ReviewRoute(
    recognizedItems: List<ReceiptItem>,
    recognizedStore: String?,
    recognizedDate: String?,
    onSaved: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ReviewViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    LaunchedEffect(recognizedItems) {
        viewModel.initialize(recognizedItems, recognizedStore, recognizedDate)
    }
    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is ReviewEvent.Saved -> onSaved(event.id)
            }
        }
    }
    ReviewScreen(
        state = state,
        onNameChanged = viewModel::onNameChanged,
        onPriceChanged = viewModel::onPriceChanged,
        onQuantityChanged = viewModel::onQuantityChanged,
        onDeleteItem = viewModel::onDeleteItem,
        onAddItem = viewModel::onAddItem,
        onSave = viewModel::onSaveClicked,
        onTitleChanged = viewModel::onTitleChanged,
        modifier = modifier,
    )
}

@Composable
fun ReviewScreen(
    state: ReviewUiState,
    onNameChanged: (Long, String) -> Unit,
    onPriceChanged: (Long, String) -> Unit,
    onQuantityChanged: (Long, String) -> Unit,
    onDeleteItem: (Long) -> Unit,
    onAddItem: () -> Unit,
    onSave: () -> Unit,
    onTitleChanged: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text("Проверьте список", style = MaterialTheme.typography.headlineMedium)
        }
        item {
            OutlinedTextField(
                value = state.title,
                onValueChange = onTitleChanged,
                label = { Text("Название списка") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        items(state.items, key = EditableReceiptItem::id) { item ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = item.name,
                        onValueChange = { onNameChanged(item.id, it) },
                        label = { Text("Название") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = item.price,
                        onValueChange = { onPriceChanged(item.id, it) },
                        label = { Text("Цена") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = item.quantity,
                        onValueChange = { onQuantityChanged(item.id, it) },
                        label = { Text("Количество") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    TextButton(
                        onClick = { onDeleteItem(item.id) },
                        modifier = Modifier.semantics {
                            contentDescription = if (item.name.isBlank()) {
                                "Удалить позицию"
                            } else {
                                "Удалить ${item.name}"
                            }
                        },
                    ) {
                        Text("Удалить")
                    }
                }
            }
        }
        item {
            Button(onClick = onAddItem) {
                Text("Добавить позицию")
            }
        }
        state.error?.let { error ->
            item {
                Text(
                    text = when (error) {
                        ReviewError.EmptyList -> "Добавьте хотя бы одну позицию"
                        ReviewError.InvalidItem -> "Проверьте цену и количество"
                        ReviewError.SaveFailed -> "Не удалось сохранить список. Попробуйте ещё раз"
                    },
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
        item {
            Button(onClick = onSave, enabled = !state.isSaving) {
                Text(if (state.isSaving) "Сохранение…" else "Сохранить")
            }
        }
    }
}
