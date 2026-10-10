package com.waka.comic.core.session

import com.waka.comic.core.database.ReadingHistoryDao
import com.waka.comic.core.database.SearchHistoryDao
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException

/**
 * Xoá toàn bộ dữ liệu phiên trên máy: token + Room `search_history` + `reading_history` (D4, PO L3).
 * Được gọi từ cả Logout lẫn hết phiên để hai luồng không bao giờ lệch nhau.
 */
interface SessionCleaner {
    /** Không ném lỗi: mỗi bước bọc riêng để một bước lỗi không chặn các bước còn lại. */
    suspend fun clear()
}

@Singleton
class SessionCleanerImpl @Inject constructor(
    private val sessionStorage: SessionStorage,
    private val searchHistoryDao: SearchHistoryDao,
    private val readingHistoryDao: ReadingHistoryDao,
) : SessionCleaner {

    override suspend fun clear() {
        coroutineScope {
            launch { safely { sessionStorage.clear() } }
            launch { safely { searchHistoryDao.deleteAll() } }
            launch { safely { readingHistoryDao.deleteAll() } }
        }
    }

    // [CẦN CHỐT: PBI-21 – xoá Room thất bại khi logout thì chặn logout hay vẫn logout? Hiện tại vẫn logout, nuốt lỗi.]
    private inline fun safely(block: () -> Unit) {
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // [CẦN CHỐT: chưa có hệ thống logging]
        }
    }
}
