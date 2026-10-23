package com.waka.comic.feature.search.domain.repository

import com.waka.comic.feature.search.domain.model.SearchHistoryItem
import kotlinx.coroutines.flow.Flow

/** Lịch sử tìm kiếm cục bộ (Room). Không cần đăng nhập (D5): dùng được cả khi LoggedOut. */
interface SearchHistoryRepository {
    /** Mới nhất trước. */
    fun observeHistory(): Flow<List<SearchHistoryItem>>

    /** Từ khoá rỗng/khoảng trắng bị bỏ qua. Trùng thì đưa lên đầu; tối đa 20 mục. */
    suspend fun addKeyword(keyword: String)

    suspend fun clearHistory()
}