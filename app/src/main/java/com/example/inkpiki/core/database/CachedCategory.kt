package com.example.inkpiki.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cached_categories")
data class CachedCategory(
    @PrimaryKey val id: Int,
    val name: String,
    val position: Int
)
