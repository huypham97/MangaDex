package com.waka.comic.core.database

import androidx.room.Database
import androidx.room.RoomDatabase

/**
 * Room database của app (PBI-21). Chỉ 2 bảng đã được PO duyệt: `search_history`, `reading_history`.
 * Token KHÔNG nằm ở đây. `exportSchema = true` (schema xuất ra `app/schemas`) để review migration; chính sách
 * migration: xem `DatabaseModule` (D6).
 */
@Database(
    entities = [SearchHistoryEntity::class, ReadingHistoryEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun searchHistoryDao(): SearchHistoryDao
    abstract fun readingHistoryDao(): ReadingHistoryDao
}
