package com.waka.comic.core.database

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query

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
    @Insert
    suspend fun insert(entity: SearchHistoryEntity): Long

    @Query("DELETE FROM search_history")
    suspend fun deleteAll()
}
