package com.waka.comic.core.config

/**
 * Cờ cấu hình danh mục truyện, dùng chung Browse và Search (đặt ở `core` vì feature không import feature).
 * [CẦN CHỐT Q12]
 */
object CatalogConfig {
    /**
     * `true` thì thêm `hasAvailableChapters=1` vào mọi truy vấn danh sách. Mặc định tắt (Q12).
     */
    const val FILTER_AVAILABLE_CHAPTERS: Boolean = false

    /** Giá trị gửi lên API cho tham số `hasAvailableChapters`; null khi cờ tắt (không gửi). */
    val hasAvailableChaptersParam: String? = if (FILTER_AVAILABLE_CHAPTERS) "1" else null
}
