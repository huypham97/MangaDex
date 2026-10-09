package com.huypq.mangadex.core.di

import com.huypq.mangadex.core.common.AndroidLogger
import com.huypq.mangadex.core.common.ApplicationScope
import com.huypq.mangadex.core.common.DefaultDispatcherProvider
import com.huypq.mangadex.core.common.DispatcherProvider
import com.huypq.mangadex.core.common.Logger
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import javax.inject.Singleton

/**
 * Hilt bindings for cross-cutting utilities: coroutine dispatchers, the logger, and the
 * application-wide coroutine scope.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class CommonModule {

    /** Supplies the production dispatchers. */
    @Binds
    @Singleton
    abstract fun bindDispatcherProvider(impl: DefaultDispatcherProvider): DispatcherProvider

    /** Supplies the Android logger. */
    @Binds
    @Singleton
    abstract fun bindLogger(impl: AndroidLogger): Logger

    companion object {

        /**
         * The single scope whose lifetime matches the process. A [SupervisorJob] keeps one failed
         * child from cancelling the others.
         */
        @Provides
        @Singleton
        @ApplicationScope
        fun provideApplicationScope(dispatcherProvider: DispatcherProvider): CoroutineScope =
            CoroutineScope(SupervisorJob() + dispatcherProvider.default)
    }
}
