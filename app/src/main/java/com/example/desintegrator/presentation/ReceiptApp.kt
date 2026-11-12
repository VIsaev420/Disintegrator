package com.example.desintegrator.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.desintegrator.presentation.pickimage.PickImageRoute
import com.example.desintegrator.presentation.review.ReviewRoute
import kotlinx.coroutines.launch

@Composable
fun ReceiptApp() {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        NavHost(
            navController = navController,
            startDestination = "history",
            modifier = Modifier.padding(padding),
        ) {
            composable("history") {
                HistoryPlaceholder(
                    onNewList = { navController.navigate("pick-image") },
                )
            }
            composable("pick-image") {
                PickImageRoute(
                    onRecognized = { items ->
                        navController.navigate("review")
                        navController.currentBackStackEntry?.savedStateHandle?.set(
                            "recognized_items",
                            items.toSavedState(),
                        )
                    },
                )
            }
            composable("review") { backStackEntry ->
                val recognizedItems = backStackEntry.savedStateHandle
                    .get<ArrayList<String>>("recognized_items")
                    ?.toReceiptItems()
                    .orEmpty()
                ReviewRoute(
                    recognizedItems = recognizedItems,
                    onSaved = {
                        navController.navigate("history") {
                            popUpTo("history")
                            launchSingleTop = true
                        }
                        scope.launch {
                            snackbarHostState.showSnackbar("Список сохранён")
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun HistoryPlaceholder(onNewList: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("История", style = MaterialTheme.typography.headlineMedium)
        Text("Здесь появятся сохранённые списки")
        Button(onClick = onNewList) {
            Text("Новый список")
        }
    }
}
