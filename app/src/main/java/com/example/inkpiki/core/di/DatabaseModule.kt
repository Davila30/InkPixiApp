package com.example.inkpiki.core.di

import android.content.Context
import androidx.room.Room
import com.example.inkpiki.core.database.CategoryDao
import com.example.inkpiki.core.database.InkPixiDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): InkPixiDatabase =
        Room.databaseBuilder(context, InkPixiDatabase::class.java, "inkpixi.db").build()

    @Provides
    fun provideCategoryDao(database: InkPixiDatabase): CategoryDao = database.categoryDao()
}
