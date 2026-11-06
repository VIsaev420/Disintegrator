package com.example.desintegrator.domain.model

import java.math.BigDecimal

data class ReceiptItem(
    val name: String,
    val price: BigDecimal? = null,
    val quantity: BigDecimal = BigDecimal.ONE,
) {
    init {
        require(quantity > BigDecimal.ZERO) { "Quantity must be positive" }
        require(price == null || price >= BigDecimal.ZERO) { "Price must not be negative" }
    }
}
