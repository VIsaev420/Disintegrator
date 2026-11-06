package com.example.desintegrator.data.storage

import com.example.desintegrator.domain.model.ReceiptItem
import com.example.desintegrator.domain.model.ShoppingList
import com.example.desintegrator.domain.port.ListRepository
import java.math.BigDecimal

class RoomListRepository(
    private val dao: ListDao,
) : ListRepository {
    override suspend fun saveList(shoppingList: ShoppingList): Long {
        require(shoppingList.items.isNotEmpty()) { "Cannot save an empty list" }
        return dao.insertListWithItems(
            list = shoppingList.toEntity().copy(id = 0),
            items = shoppingList.toItemEntities(listId = 0),
        )
    }

    override suspend fun getLists(): List<ShoppingList> = dao.getLists().map { it.toDomain() }

    override suspend fun getList(id: Long): ShoppingList? = dao.getList(id)?.toDomain()

    override suspend fun updateList(shoppingList: ShoppingList) {
        require(shoppingList.items.isNotEmpty()) { "Cannot save an empty list" }
        dao.updateListWithItems(shoppingList.toEntity(), shoppingList.toItemEntities(shoppingList.id))
    }

    override suspend fun deleteList(id: Long) {
        dao.deleteList(id)
    }

    private suspend fun ListEntity.toDomain(): ShoppingList = ShoppingList(
        id = id,
        title = title,
        items = dao.getItems(id).map { item ->
            ReceiptItem(
                name = item.name,
                price = item.price?.let(::BigDecimal),
                quantity = BigDecimal(item.quantity),
            )
        },
        createdAt = createdAt,
    )

    private fun ShoppingList.toEntity(): ListEntity = ListEntity(
        id = id,
        title = title,
        createdAt = createdAt,
    )

    private fun ShoppingList.toItemEntities(listId: Long): List<ItemEntity> =
        items.mapIndexed { index, item ->
            ItemEntity(
                listId = listId,
                name = item.name,
                price = item.price?.toPlainString(),
                quantity = item.quantity.toPlainString(),
                position = index,
            )
        }
}
