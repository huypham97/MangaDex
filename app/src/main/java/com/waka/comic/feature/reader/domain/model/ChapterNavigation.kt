package com.waka.comic.feature.reader.domain.model

import androidx.compose.runtime.Immutable
import com.waka.comic.core.model.Chapter

/**
 * Điều hướng quanh chương đang đọc. [chapters] là danh sách chương đọc được, cũ → mới, cùng ngôn ngữ, đã loại chương
 * không khả dụng/`externalUrl` và gộp trùng số chương (dùng cho cả Prev/Next và Mục lục).
 * Không tìm thấy chương hiện tại trong danh sách thì [previousId], [nextId] null và [isFirst], [isLast] false (chưa biết).
 */
@Immutable
data class ChapterNavigation(
    val previousId: String?,
    val nextId: String?,
    val isFirst: Boolean,
    val isLast: Boolean,
    val chapters: List<Chapter>,
)
