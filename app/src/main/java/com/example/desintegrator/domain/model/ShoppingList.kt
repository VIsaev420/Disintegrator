package com.example.desintegrator.domain.model

data class ShoppingList(
    val id: Long = 0L,
    val title: String,
    val items: List<ReceiptItem>,
    val createdAt: Long,
)
