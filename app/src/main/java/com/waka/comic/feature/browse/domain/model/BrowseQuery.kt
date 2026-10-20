package com.waka.comic.feature.browse.domain.model

/** Mục được mở từ "Tất cả" ở Home. `RECENT` và giá trị lạ không được hỗ trợ → [LATEST] (B09-12, X-9). */
enum class BrowseCategory {
    LATEST, COMPLETED, RECOMMENDED;

    companion object {
        /** [value] là tên `HomeCategory` truyền qua `BrowseRoute(category)`. */
        fun fromRoute(value: String?): BrowseCategory =
            entries.firstOrNull { it.name == value } ?: LATEST
    }
}

/** Giá trị gửi lên API: `status[]=ongoing|completed`. */
enum class BrowseStatus(val apiValue: String) {
    ONGOING("ongoing"),
    COMPLETED("completed"),
}

/**
 * Truy vấn của màn Browse. [status] và [tagId] chỉ có ý nghĩa với [BrowseCategory.RECOMMENDED]; các mục khác bỏ qua
 * (LATEST không lọc, COMPLETED cố định `completed`). [CẦN CHỐT Q5]
 */
data class BrowseQuery(
    val category: BrowseCategory,
    val status: BrowseStatus? = null,
    val tagId: String? = null,
)
