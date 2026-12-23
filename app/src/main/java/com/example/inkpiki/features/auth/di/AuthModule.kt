package com.example.inkpiki.features.auth.di

import com.example.inkpiki.features.auth.data.AuthRemoteDatasource
import com.example.inkpiki.features.auth.data.InkPixiAuthRemoteDatasource
import com.example.inkpiki.features.auth.data.repository.AuthRepository
import com.example.inkpiki.features.auth.data.repository.AuthRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AuthModule {
    @Binds
    @Singleton
    abstract fun bindAuthRemoteDatasource(impl: InkPixiAuthRemoteDatasource): AuthRemoteDatasource

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository
}
