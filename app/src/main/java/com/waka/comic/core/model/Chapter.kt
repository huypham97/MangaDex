package com.waka.comic.core.model

import androidx.compose.runtime.Immutable

/**
 * Một chương trong danh sách. [number] giữ dạng chuỗi vì có chương lẻ ("10.5") hoặc không có số (null);
 * [pages] = 0 khi chưa có ảnh (Reader hiển thị màn riêng).
 */
@Immutable
data class Chapter(
    val id: String,
    val volume: String?,
    val number: String?,
    val title: String?,
    val pages: Int,
    val externalUrl: String?,
    val isUnavailable: Boolean,
    val language: String? = null,
)
