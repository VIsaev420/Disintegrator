package com.example.desintegrator.presentation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.desintegrator.presentation.detail.SavedListDetailRoute
import com.example.desintegrator.presentation.history.HistoryRoute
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
                HistoryRoute(
                    onNewList = { navController.navigate("pick-image") },
                    onOpenList = { id -> navController.navigate("list/$id") },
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
            composable(
                route = "list/{listId}",
                arguments = listOf(navArgument("listId") { type = NavType.LongType }),
            ) { backStackEntry ->
                val listId = backStackEntry.arguments?.getLong("listId") ?: return@composable
                SavedListDetailRoute(
                    listId = listId,
                    onDeleted = { navController.popBackStack() },
                )
            }
        }
    }
}
