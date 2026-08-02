package com.example.baseproject2025.core.di


import com.example.baseproject2025.core.session.DataStoreTokenStore
import com.example.baseproject2025.core.session.TokenStorage
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class StorageModule {

    @Binds
    @Singleton
    abstract fun bindTokenStorage(
        impl: DataStoreTokenStore
    ): TokenStorage
}