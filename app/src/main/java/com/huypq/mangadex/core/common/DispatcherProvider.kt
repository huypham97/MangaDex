package com.huypq.mangadex.core.common

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import javax.inject.Inject
import javax.inject.Singleton

/** Indirection over [Dispatchers] so tests can swap in a test dispatcher. */
interface DispatcherProvider {
    /** Dispatcher for disk and network work. */
    val io: CoroutineDispatcher

    /** Dispatcher for CPU-bound work. */
    val default: CoroutineDispatcher

    /** Dispatcher for UI work. */
    val main: CoroutineDispatcher
}

/** Production [DispatcherProvider] that returns the real [Dispatchers]. */
@Singleton
class DefaultDispatcherProvider @Inject constructor() : DispatcherProvider {
    override val io: CoroutineDispatcher = Dispatchers.IO
    override val default: CoroutineDispatcher = Dispatchers.Default
    override val main: CoroutineDispatcher = Dispatchers.Main
}
