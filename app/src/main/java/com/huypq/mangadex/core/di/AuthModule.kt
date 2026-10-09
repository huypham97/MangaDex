package com.huypq.mangadex.core.di

import com.huypq.mangadex.core.auth.AuthProvider
import com.huypq.mangadex.core.auth.BuildConfigClientConfig
import com.huypq.mangadex.core.auth.ClientConfig
import com.huypq.mangadex.core.auth.EncryptedTokenStore
import com.huypq.mangadex.core.auth.SessionManager
import com.huypq.mangadex.core.auth.SessionManagerImpl
import com.huypq.mangadex.core.auth.TokenStore
import com.huypq.mangadex.core.auth.password.PasswordGrantAuthProvider
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt bindings for authentication. Each `@Binds` maps an interface to its production
 * implementation; all are singletons because they hold session state or cached keys.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class AuthModule {

    /** Supplies the build-config-backed OAuth credentials. */
    @Binds
    @Singleton
    abstract fun bindClientConfig(impl: BuildConfigClientConfig): ClientConfig

    /** Supplies the encrypted token storage. */
    @Binds
    @Singleton
    abstract fun bindTokenStore(impl: EncryptedTokenStore): TokenStore

    /** Supplies the app-wide session state holder. */
    @Binds
    @Singleton
    abstract fun bindSessionManager(impl: SessionManagerImpl): SessionManager

    /** Supplies the password-grant authentication provider. */
    @Binds
    @Singleton
    abstract fun bindAuthProvider(impl: PasswordGrantAuthProvider): AuthProvider
}
