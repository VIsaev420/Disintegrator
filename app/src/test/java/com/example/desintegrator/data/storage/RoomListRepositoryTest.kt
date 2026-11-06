package com.example.desintegrator.data.storage

import androidx.room.Room
import com.example.desintegrator.domain.model.ReceiptItem
import com.example.desintegrator.domain.model.ShoppingList
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.jupiter.api.Tag
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.math.BigDecimal

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class RoomListRepositoryTest {
    private lateinit var database: AppDatabase
    private lateinit var repository: RoomListRepository

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            RuntimeEnvironment.getApplication(),
            AppDatabase::class.java,
        ).build()
        repository = RoomListRepository(database.listDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    @Tag("TST01-043")
    @Tag("SPC01-014")
    fun `saves and reads domain list with exact values`() = runTest {
        val list = ShoppingList(
            title = "Shop",
            items = listOf(
                ReceiptItem("Milk", BigDecimal("10.50"), BigDecimal.ONE),
                ReceiptItem("Bread", null, BigDecimal("2.5")),
            ),
            createdAt = 100,
        )

        val id = repository.saveList(list)

        assertTrue(id > 0)
        assertEquals(list.copy(id = id), repository.getList(id))
    }

    @Test
    @Tag("TST01-044")
    @Tag("SPC01-016")
    @Tag("SPC01-017")
    fun `returns history newest first or empty`() = runTest {
        assertEquals(emptyList<ShoppingList>(), repository.getLists())
        repository.saveList(ShoppingList(title = "Old", items = listOf(ReceiptItem("A")), createdAt = 100))
        repository.saveList(ShoppingList(title = "New", items = listOf(ReceiptItem("B")), createdAt = 200))

        assertEquals(listOf("New", "Old"), repository.getLists().map { it.title })
    }

    @Test
    @Tag("TST01-045")
    @Tag("SPC01-018")
    fun `deletes saved list from history`() = runTest {
        val id = repository.saveList(
            ShoppingList(title = "Shop", items = listOf(ReceiptItem("Milk")), createdAt = 100),
        )

        repository.deleteList(id)

        assertNull(repository.getList(id))
        assertEquals(emptyList<ShoppingList>(), repository.getLists())
        assertEquals(emptyList<ItemEntity>(), database.listDao().getItems(id))
    }

    @Test
    @Tag("TST01-046")
    @Tag("SPC01-011")
    @Tag("SPC01-014")
    fun `updates list and replaces its items`() = runTest {
        val id = repository.saveList(
            ShoppingList(title = "Old", items = listOf(ReceiptItem("Milk")), createdAt = 100),
        )
        val updated = ShoppingList(
            id = id,
            title = "Updated",
            items = listOf(ReceiptItem("Bread", BigDecimal("45.00"), BigDecimal("2"))),
            createdAt = 100,
        )

        repository.updateList(updated)

        assertEquals(updated, repository.getList(id))
        assertEquals(1, repository.getLists().size)
    }

    @Test
    @Tag("TST01-047")
    @Tag("SPC01-015")
    fun `rejects empty list without writing to database`() = runTest {
        val error = runCatching {
            repository.saveList(ShoppingList(title = "Empty", items = emptyList(), createdAt = 100))
        }.exceptionOrNull()

        assertTrue(error is IllegalArgumentException)
        assertEquals(emptyList<ShoppingList>(), repository.getLists())
    }

    @Test
    @Tag("TST01-048")
    @Tag("SPC01-014")
    fun `rolls back parent list when item insertion fails`() = runTest {
        failOnItemInsert()
        val list = ShoppingList(title = "Shop", items = listOf(ReceiptItem("Fail")), createdAt = 100)

        val error = runCatching { repository.saveList(list) }.exceptionOrNull()

        assertTrue("Expected item insert to fail", error != null)
        assertEquals(emptyList<ShoppingList>(), repository.getLists())
    }

    @Test
    @Tag("TST01-049")
    @Tag("SPC01-011")
    @Tag("SPC01-014")
    fun `rolls back list update when item replacement fails`() = runTest {
        val original = ShoppingList(title = "Old", items = listOf(ReceiptItem("Milk")), createdAt = 100)
        val id = repository.saveList(original)
        val saved = original.copy(id = id)
        failOnItemInsert()

        val error = runCatching {
            repository.updateList(saved.copy(title = "Updated", items = listOf(ReceiptItem("Fail"))))
        }.exceptionOrNull()

        assertTrue("Expected item replacement to fail", error != null)
        assertEquals(saved, repository.getList(id))
    }

    @Test
    @Tag("TST01-050")
    @Tag("SPC01-015")
    fun `rejects empty update without changing saved list`() = runTest {
        val original = ShoppingList(title = "Shop", items = listOf(ReceiptItem("Milk")), createdAt = 100)
        val id = repository.saveList(original)
        val saved = original.copy(id = id)

        val error = runCatching { repository.updateList(saved.copy(items = emptyList())) }.exceptionOrNull()

        assertTrue(error is IllegalArgumentException)
        assertEquals(saved, repository.getList(id))
    }

    private suspend fun failOnItemInsert() = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        database.query(
            """CREATE TEMP TRIGGER fail_item_insert BEFORE INSERT ON receipt_items WHEN NEW.name = 'Fail' BEGIN SELECT RAISE(FAIL, 'forced'); END""",
            null,
        ).use { it.moveToFirst() }
    }
}
