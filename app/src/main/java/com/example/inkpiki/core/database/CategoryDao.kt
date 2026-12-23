package com.example.inkpiki.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction

@Dao
abstract class CategoryDao {
    @Query("SELECT * FROM cached_categories ORDER BY position")
    abstract suspend fun getAll(): List<CachedCategory>

    @Query("DELETE FROM cached_categories")
    protected abstract suspend fun clear()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    protected abstract suspend fun insertAll(categories: List<CachedCategory>)

    // Se sustituye el catálogo completo sin dejarlo a medias ante un fallo.
    @Transaction
    open suspend fun replaceAll(categories: List<CachedCategory>) {
        clear()
        insertAll(categories)
    }
}
