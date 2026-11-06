package com.example.desintegrator.domain.port

import com.example.desintegrator.domain.model.ShoppingList

interface ListRepository {
    suspend fun saveList(shoppingList: ShoppingList): Long

    suspend fun getLists(): List<ShoppingList>

    suspend fun getList(id: Long): ShoppingList?

    suspend fun updateList(shoppingList: ShoppingList)

    suspend fun deleteList(id: Long)
}
