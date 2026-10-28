package com.waka.comic.core.database

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

/**
 * Lịch sử đọc (PBI-23/25). Khoá chính `(userId, chapterId)` – đọc lại cùng chương chỉ cập nhật `readAt`.
 * Không lưu tên truyện/ảnh bìa/URL ảnh trang (hiển thị lấy qua API).
 */
@Entity(
    tableName = "reading_history",
    primaryKeys = ["userId", "chapterId"],
    indices = [Index(value = ["userId", "readAt"]), Index(value = ["userId", "mangaId"])],
)
data class ReadingHistoryEntity(
    val userId: String,
    val mangaId: String,
    val chapterId: String,
    val readAt: Long,
    val chapterNumber: String? = null,
)

/** Tiến độ một truyện: số chương đã đọc (trong Room) và lần đọc gần nhất. Dùng cho tab "Đang đọc" (PBI-25). */
data class ReadingProgressRow(
    val mangaId: String,
    val readCount: Int,
    val lastReadAt: Long,
    val lastChapterNumber: String? = null,
)

/** [upsert]/[deleteAll] cho Auth; [recentMangaIds] cho Trang chủ ("Nội dung vừa xem"). Ghi lịch sử: PBI-23. */
@Dao
interface ReadingHistoryDao {
    @Upsert
    suspend fun upsert(entity: ReadingHistoryEntity)

    /** Id truyện đã đọc của [userId], mỗi truyện một lần, theo lần đọc gần nhất trước. */
    @Query(
        "SELECT mangaId FROM reading_history WHERE userId = :userId " +
                "GROUP BY mangaId ORDER BY MAX(readAt) DESC LIMIT :limit",
    )
    suspend fun recentMangaIds(userId: String, limit: Int): List<String>

    /** Toàn bộ lịch sử của [userId], lần đọc gần nhất trước (Giai đoạn 7: "Đang đọc", làm mờ chương). */
    @Query("SELECT * FROM reading_history WHERE userId = :userId ORDER BY readAt DESC")
    fun observeByUser(userId: String): Flow<List<ReadingHistoryEntity>>

    /** Như [recentMangaIds] nhưng là Flow: Trang chủ tự cập nhật khi Reader ghi hoặc khi xoá khỏi "Đang đọc". */
    @Query("SELECT mangaId FROM reading_history WHERE userId = :userId GROUP BY mangaId ORDER BY MAX(readAt) DESC LIMIT :limit")
    fun observeRecentMangaIds(userId: String, limit: Int): Flow<List<String>>

    /** Mỗi truyện một dòng: số chương đã đọc + lần đọc gần nhất, mới nhất trước, tối đa [limit] truyện. */
    @Query(
        "SELECT h.mangaId AS mangaId, COUNT(h.chapterId) AS readCount, MAX(h.readAt) AS lastReadAt, " +
                "(SELECT r.chapterNumber FROM reading_history r WHERE r.userId = :userId AND r.mangaId = h.mangaId " +
                "ORDER BY r.readAt DESC LIMIT 1) AS lastChapterNumber " +
                "FROM reading_history h WHERE h.userId = :userId GROUP BY h.mangaId ORDER BY lastReadAt DESC LIMIT :limit",
    )
    fun observeReadingProgress(userId: String, limit: Int): Flow<List<ReadingProgressRow>>

    @Query("SELECT chapterId FROM reading_history WHERE userId = :userId AND mangaId = :mangaId")
    fun observeReadChapterIds(userId: String, mangaId: String): Flow<List<String>>

    /** Xoá lịch sử của các truyện đã chọn (Tủ truyện → "Đang đọc" ở Giai đoạn 7). */
    @Query("DELETE FROM reading_history WHERE userId = :userId AND mangaId IN (:mangaIds)")
    suspend fun deleteByManga(userId: String, mangaIds: List<String>)

    @Query("DELETE FROM reading_history")
    suspend fun deleteAll()
}
