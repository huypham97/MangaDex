package com.waka.comic.feature.library.domain.model

import androidx.compose.runtime.Immutable
import com.waka.comic.core.model.MangaListItem

/**
 * Một truyện trong "Đang đọc" (PBI-25).
 * [manga] null khi không lấy được thông tin từ API (offline/lỗi): UI hiện tiêu đề dự phòng nhưng vẫn mở được Detail.
 * [readCount] = số chương đã đọc trong Room (x). [totalChapters] = `lastChapter` của API (y); null nếu thiếu/không phải số.
 */
@Immutable
data class ReadingItem(
    val mangaId: String,
    val manga: MangaListItem?,
    val readCount: Int,
    val totalChapters: Int?,
    val currentChapter: String? = null,
)
