package com.waka.comic.feature.auth.di

import com.waka.comic.core.auth.AuthProvider
import com.waka.comic.core.auth.AuthServerApi
import com.waka.comic.core.auth.PasswordGrantAuthProvider
import com.waka.comic.core.di.ApiServer
import com.waka.comic.core.di.AuthServer
import com.waka.comic.feature.auth.data.AuthApi
import com.waka.comic.feature.auth.data.AuthRepositoryImpl
import com.waka.comic.feature.auth.domain.repository.AuthRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

/** Binding riêng của feature auth: repository, [AuthProvider] (OAuth password grant) và các Retrofit API của auth. */
@Module
@InstallIn(SingletonComponent::class)
abstract class AuthModule {

    @Binds
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    abstract fun bindAuthProvider(impl: PasswordGrantAuthProvider): AuthProvider

    companion object {
        @Provides
        @Singleton
        fun provideAuthApi(@ApiServer retrofit: Retrofit): AuthApi = retrofit.create(AuthApi::class.java)

        @Provides
        @Singleton
        fun provideAuthServerApi(@AuthServer retrofit: Retrofit): AuthServerApi =
            retrofit.create(AuthServerApi::class.java)
    }
}
