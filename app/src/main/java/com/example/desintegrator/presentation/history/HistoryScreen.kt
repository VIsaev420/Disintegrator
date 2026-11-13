package com.example.desintegrator.presentation.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryRoute(
    onNewList: () -> Unit,
    onOpenList: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HistoryViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    LaunchedEffect(viewModel) {
        viewModel.refresh()
    }
    HistoryScreen(
        state = state,
        onOpenList = onOpenList,
        onNewList = onNewList,
        modifier = modifier,
    )
}

@Composable
fun HistoryScreen(
    state: HistoryUiState,
    onOpenList: (Long) -> Unit,
    onNewList: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text("История", style = MaterialTheme.typography.headlineMedium)
        }
        item {
            Button(onClick = onNewList) {
                Text("Новый список")
            }
        }
        if (state.isLoading) {
            item {
                CircularProgressIndicator()
            }
        } else if (state.lists.isEmpty()) {
            item {
                Text("Распознайте первый чек, чтобы создать список")
            }
        } else {
            items(state.lists, key = { it.id }) { shoppingList ->
                Card(
                    onClick = { onOpenList(shoppingList.id) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(shoppingList.title, style = MaterialTheme.typography.titleMedium)
                        Text(formatListDate(shoppingList.createdAt))
                    }
                }
            }
        }
    }
}

private fun formatListDate(timestamp: Long): String =
    SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date(timestamp))
