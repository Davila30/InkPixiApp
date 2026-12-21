package com.example.inkpiki.core.di

import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class DatabaseModule {

    // TODO Crear la base de datos
    // Faltan las dependecias de Room
    abstract fun provideDatabase()
}