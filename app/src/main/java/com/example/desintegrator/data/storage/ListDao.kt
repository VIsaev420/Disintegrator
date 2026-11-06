package com.example.desintegrator.data.storage

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update

@Dao
interface ListDao {
    @Insert
    suspend fun insertList(list: ListEntity): Long

    @Insert
    suspend fun insertItems(items: List<ItemEntity>)

    @Update
    suspend fun updateList(list: ListEntity)

    @Query("SELECT * FROM shopping_lists ORDER BY createdAt DESC, id DESC")
    suspend fun getLists(): List<ListEntity>

    @Query("SELECT * FROM shopping_lists WHERE id = :id")
    suspend fun getList(id: Long): ListEntity?

    @Query("SELECT * FROM receipt_items WHERE listId = :listId ORDER BY position")
    suspend fun getItems(listId: Long): List<ItemEntity>

    @Query("DELETE FROM shopping_lists WHERE id = :id")
    suspend fun deleteList(id: Long)

    @Query("DELETE FROM receipt_items WHERE listId = :listId")
    suspend fun deleteItems(listId: Long)

    @Transaction
    suspend fun insertListWithItems(list: ListEntity, items: List<ItemEntity>): Long {
        val id = insertList(list)
        insertItems(items.map { it.copy(id = 0, listId = id) })
        return id
    }

    @Transaction
    suspend fun updateListWithItems(list: ListEntity, items: List<ItemEntity>) {
        updateList(list)
        deleteItems(list.id)
        insertItems(items.map { it.copy(id = 0, listId = list.id) })
    }
}
