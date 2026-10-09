package com.huypq.mangadex.core.di

import com.huypq.mangadex.data.repository.AuthRepositoryImpl
import com.huypq.mangadex.data.repository.UserRepositoryImpl
import com.huypq.mangadex.domain.repository.AuthRepository
import com.huypq.mangadex.domain.repository.UserRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** Hilt bindings that map domain repository interfaces to their data-layer implementations. */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    /** Supplies the authentication repository. */
    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    /** Supplies the user profile repository. */
    @Binds
    @Singleton
    abstract fun bindUserRepository(impl: UserRepositoryImpl): UserRepository
}
