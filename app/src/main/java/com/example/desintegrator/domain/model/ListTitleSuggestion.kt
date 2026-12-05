package com.example.desintegrator.domain.model

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun suggestListTitle(store: String?, date: String?, createdAt: Long): String {
    val cleanStore = store?.trim().orEmpty()
    val cleanDate = date?.trim().orEmpty()
    return when {
        cleanStore.isNotEmpty() && cleanDate.isNotEmpty() -> "$cleanStore, $cleanDate"
        cleanStore.isNotEmpty() -> cleanStore
        cleanDate.isNotEmpty() -> "Чек от $cleanDate"
        else -> "Список покупок от ${formatEpochDate(createdAt)}"
    }
}

private fun formatEpochDate(epochMs: Long): String =
    SimpleDateFormat("dd.MM.yy", Locale.getDefault()).format(Date(epochMs))
