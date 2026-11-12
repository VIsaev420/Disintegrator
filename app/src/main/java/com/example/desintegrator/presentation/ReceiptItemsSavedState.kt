package com.example.desintegrator.presentation

import com.example.desintegrator.domain.model.ReceiptItem
import java.math.BigDecimal

private const val ITEM_FIELDS = 3

internal fun List<ReceiptItem>.toSavedState(): ArrayList<String> {
    val values = ArrayList<String>(size * ITEM_FIELDS)
    forEach { item ->
        values += item.name
        values += item.price?.toPlainString().orEmpty()
        values += item.quantity.toPlainString()
    }
    return values
}

internal fun ArrayList<String>.toReceiptItems(): List<ReceiptItem> {
    require(size % ITEM_FIELDS == 0) { "Invalid saved receipt items" }
    return chunked(ITEM_FIELDS) { fields ->
        ReceiptItem(
            name = fields[0],
            price = fields[1].takeIf(String::isNotEmpty)?.let(::BigDecimal),
            quantity = BigDecimal(fields[2]),
        )
    }
}
