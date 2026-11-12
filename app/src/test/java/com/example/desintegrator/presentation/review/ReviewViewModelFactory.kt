package com.example.desintegrator.presentation.review

import com.example.desintegrator.domain.model.ShoppingList
import com.example.desintegrator.domain.port.EpochClock
import com.example.desintegrator.domain.port.ListRepository
import com.example.desintegrator.domain.usecase.SaveList

internal fun createReviewViewModel(): ReviewViewModel = ReviewViewModel(
    SaveList(UnusedListRepository),
    EpochClock { 0L },
)

private object UnusedListRepository : ListRepository {
    override suspend fun saveList(shoppingList: ShoppingList): Long = error("Save is not expected")

    override suspend fun getLists(): List<ShoppingList> = emptyList()

    override suspend fun getList(id: Long): ShoppingList? = null

    override suspend fun updateList(shoppingList: ShoppingList) = Unit

    override suspend fun deleteList(id: Long) = Unit
}
