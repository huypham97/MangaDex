package com.waka.comic.core.database

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/** Lịch sử tìm kiếm (PBI-22). Cột theo tài liệu: `id`, `keyword`, `createdAt`. */
@Entity(tableName = "search_history", indices = [Index(value = ["keyword"])])
data class SearchHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val keyword: String,
    val createdAt: Long,
)

/**
 * Ở phase Auth chỉ cần [deleteAll] (SessionCleaner) và [insert]. Truy vấn đọc/giới hạn số mục/xử lý
 * trùng thuộc PBI-22 ([CẦN CHỐT: quy tắc trùng và số mục tối đa]).
 */
@Dao
interface SearchHistoryDao {
    /** Mới nhất trước. UI lịch sử tìm kiếm (PBI-22, Giai đoạn 6) thu flow này. */
    @Query("SELECT * FROM search_history ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<SearchHistoryEntity>>

    @Insert
    suspend fun insert(entity: SearchHistoryEntity): Long

    /** Xoá mọi bản ghi trùng từ khoá, không phân biệt hoa thường (chỉ ASCII) — để chèn lại lên đầu (PBI-22 D2). */
    @Query("DELETE FROM search_history WHERE keyword = :keyword COLLATE NOCASE")
    suspend fun deleteByKeyword(keyword: String)

    /** Chỉ giữ [keep] bản ghi mới nhất, xoá phần cũ hơn (PBI-22 D3). */
    @Query(
        "DELETE FROM search_history WHERE id NOT IN " +
                "(SELECT id FROM search_history ORDER BY createdAt DESC, id DESC LIMIT :keep)",
    )
    suspend fun trimTo(keep: Int)

    @Query("DELETE FROM search_history")
    suspend fun deleteAll()
}
