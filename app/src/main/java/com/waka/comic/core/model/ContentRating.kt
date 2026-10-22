package com.waka.comic.core.model

/** `MangaAttributes.contentRating` của MangaDex. */
enum class ContentRating {
    SAFE, SUGGESTIVE, EROTICA, PORNOGRAPHIC;

    companion object {
        fun fromApi(value: String?): ContentRating? = when (value) {
            "safe" -> SAFE
            "suggestive" -> SUGGESTIVE
            "erotica" -> EROTICA
            "pornographic" -> PORNOGRAPHIC
            else -> null
        }
    }
}