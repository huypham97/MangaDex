package com.waka.comic.testutil

import com.waka.comic.core.session.AuthTokens
import com.waka.comic.core.session.SessionStorage

/**
 * [SessionStorage] trong bộ nhớ: `disk` mô phỏng đĩa, `cache` mô phỏng bộ nhớ đệm.
 * [preloaded] = true nghĩa là đã gọi `loadFromDisk()` (dùng cho test không đi qua `init()`).
 */
class FakeSessionStorage(
    initial: AuthTokens? = null,
    preloaded: Boolean = false,
) : SessionStorage {

    @Volatile
    var disk: AuthTokens? = initial

    @Volatile
    private var cache: AuthTokens? = if (preloaded) initial else null

    @Volatile
    var loadCalls = 0

    override fun getTokens(): AuthTokens? = cache

    override suspend fun saveTokens(tokens: AuthTokens) {
        disk = tokens
        cache = tokens
    }

    override suspend fun clear() {
        disk = null
        cache = null
    }

    override suspend fun loadFromDisk() {
        loadCalls++
        cache = disk
    }
}
