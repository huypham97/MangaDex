package com.waka.comic.core.model

/** Trạng thái phát hành của truyện theo MangaDex (`attributes.status`). */
enum class MangaStatus {
    ONGOING, COMPLETED, HIATUS, CANCELLED;

    companion object {
        /** Giá trị API: `ongoing` / `completed` / `hiatus` / `cancelled`. Giá trị lạ → null (UI ẩn dòng này). */
        fun fromApi(value: String?): MangaStatus? = when (value) {
            "ongoing" -> ONGOING
            "completed" -> COMPLETED
            "hiatus" -> HIATUS
            "cancelled" -> CANCELLED
            else -> null
        }
    }
}