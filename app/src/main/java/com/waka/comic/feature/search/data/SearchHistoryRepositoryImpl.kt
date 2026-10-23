package com.waka.comic.feature.search.data

import androidx.room.withTransaction
import com.waka.comic.core.database.AppDatabase
import com.waka.comic.core.database.SearchHistoryDao
import com.waka.comic.core.database.SearchHistoryEntity
import com.waka.comic.feature.search.domain.model.SearchHistoryItem
import com.waka.comic.feature.search.domain.repository.SearchHistoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class SearchHistoryRepositoryImpl @Inject constructor(
    private val database: AppDatabase,
    private val dao: SearchHistoryDao,
) : SearchHistoryRepository {

    override fun observeHistory(): Flow<List<SearchHistoryItem>> =
        dao.observeAll().map { list -> list.map { SearchHistoryItem(it.keyword, it.createdAt) } }

    override suspend fun addKeyword(keyword: String) {
        val trimmed = keyword.trim()
        if (trimmed.isEmpty()) return
        database.withTransaction {
            // Tìm xem trong quá khứ người dùng đã từng tra từ khóa "manga" này chưa. Nếu có, xóa bản ghi cũ đó đi ngay lập tức.
            dao.deleteByKeyword(trimmed)
            // Tạo một bản ghi mới tinh cho từ khóa "manga" với mốc thời gian là khoảnh khắc hiện tại
            dao.insert(
                SearchHistoryEntity(
                    keyword = trimmed,
                    createdAt = System.currentTimeMillis(),
                )
            )
            // Tự động xóa bỏ các từ khóa cũ nhất xếp ở vị trí thứ MAX_ITEMS trở đi
            dao.trimTo(MAX_ITEMS)
        }
    }

    override suspend fun clearHistory() = dao.deleteAll()

    private companion object {
        const val MAX_ITEMS = 20
    }
}