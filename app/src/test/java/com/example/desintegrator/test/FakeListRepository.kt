package com.example.desintegrator.test

import com.example.desintegrator.domain.model.ShoppingList
import com.example.desintegrator.domain.port.ListRepository

class FakeListRepository(
    initialLists: List<ShoppingList> = emptyList(),
) : ListRepository {
    val lists = initialLists.toMutableList()
    val deletedIds = mutableListOf<Long>()
    var getListsCalls = 0
        private set

    override suspend fun saveList(shoppingList: ShoppingList): Long {
        val id = if (shoppingList.id == 0L) (lists.maxOfOrNull { it.id } ?: 0L) + 1 else shoppingList.id
        lists += shoppingList.copy(id = id)
        return id
    }

    override suspend fun getLists(): List<ShoppingList> {
        getListsCalls++
        return lists.toList()
    }

    override suspend fun getList(id: Long): ShoppingList? = lists.find { it.id == id }

    override suspend fun updateList(shoppingList: ShoppingList) {
        val index = lists.indexOfFirst { it.id == shoppingList.id }
        if (index >= 0) lists[index] = shoppingList
    }

    override suspend fun deleteList(id: Long) {
        deletedIds += id
        lists.removeAll { it.id == id }
    }
}
