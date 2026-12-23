package com.example.inkpiki.core.database

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [CachedCategory::class], version = 1, exportSchema = false)
abstract class InkPixiDatabase : RoomDatabase() {
    abstract fun categoryDao(): CategoryDao
}
