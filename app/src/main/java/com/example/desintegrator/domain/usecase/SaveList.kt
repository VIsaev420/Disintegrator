package com.example.desintegrator.domain.usecase

import com.example.desintegrator.domain.model.ShoppingList
import com.example.desintegrator.domain.port.ListRepository

class SaveList(
    private val repository: ListRepository,
) {
    suspend operator fun invoke(shoppingList: ShoppingList): Long {
        require(shoppingList.items.isNotEmpty()) { "Cannot save an empty list" }
        return repository.saveList(shoppingList)
    }
}
