package com.example.desintegrator.data.storage

import androidx.room.Room
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.jupiter.api.Tag
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ListDaoTest {
    private lateinit var database: AppDatabase
    private lateinit var dao: ListDao

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            RuntimeEnvironment.getApplication(),
            AppDatabase::class.java,
        ).build()
        dao = database.listDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    @Tag("TST01-040")
    @Tag("SPC01-014")
    fun `inserts and reads list with ordered items`() = runTest {
        val listId = insertList(
            title = "Shop",
            createdAt = 100,
            items = listOf(
                ItemEntity(listId = 0, name = "Second", price = null, quantity = "2", position = 1),
                ItemEntity(listId = 0, name = "First", price = "10.50", quantity = "1", position = 0),
            ),
        )

        assertEquals(ListEntity(id = listId, title = "Shop", createdAt = 100), dao.getList(listId))
        assertEquals(listOf("First", "Second"), dao.getItems(listId).map { it.name })
        assertEquals("10.50", dao.getItems(listId)[0].price)
    }

    @Test
    @Tag("TST01-041")
    @Tag("SPC01-016")
    fun `returns lists newest first`() = runTest {
        insertList(title = "Old", createdAt = 100)
        insertList(title = "New", createdAt = 300)
        insertList(title = "Middle", createdAt = 200)

        assertEquals(listOf("New", "Middle", "Old"), dao.getLists().map { it.title })
    }

    @Test
    @Tag("TST01-042")
    @Tag("SPC01-018")
    fun `deleting list cascades to its items`() = runTest {
        val deletedId = insertList(
            title = "Deleted",
            createdAt = 100,
            items = listOf(ItemEntity(listId = 0, name = "Item", price = null, quantity = "1", position = 0)),
        )
        val retainedId = insertList(
            title = "Retained",
            createdAt = 200,
            items = listOf(ItemEntity(listId = 0, name = "Other", price = null, quantity = "1", position = 0)),
        )

        dao.deleteList(deletedId)

        assertNull(dao.getList(deletedId))
        assertEquals(emptyList<ItemEntity>(), dao.getItems(deletedId))
        assertEquals(listOf("Other"), dao.getItems(retainedId).map { it.name })
    }

    private suspend fun insertList(
        title: String,
        createdAt: Long,
        items: List<ItemEntity> = emptyList(),
    ): Long {
        val id = dao.insertList(ListEntity(title = title, createdAt = createdAt))
        dao.insertItems(items.map { it.copy(listId = id) })
        return id
    }
}
