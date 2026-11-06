package com.example.desintegrator.data.storage

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [ListEntity::class, ItemEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun listDao(): ListDao
}
