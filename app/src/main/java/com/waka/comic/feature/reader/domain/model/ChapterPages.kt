package com.waka.comic.feature.reader.domain.model

import androidx.compose.runtime.Immutable

/** Máy chủ ảnh at-home của một chương (chưa đóng dấu thời gian). */
@Immutable
data class AtHomeServer(
    val baseUrl: String,
    val hash: String,
    val data: List<String>,
    val dataServer: List<String>,
)

/** [fetchedAtMillis]: lúc lấy at-home, dùng để biết `baseUrl` sắp hết hạn 15 phút (D4, D15). */
@Immutable
data class ChapterPages(
    val chapterId: String,
    val baseUrl: String,
    val hash: String,
    val data: List<String>,
    val dataServer: List<String>,
    val fetchedAtMillis: Long,
) {
    /** Quá hạn an toàn (14 phút, chừa 1 phút so với giới hạn 15 phút của server) ở thời điểm [nowMillis]. */
    fun isExpired(nowMillis: Long): Boolean = nowMillis - fetchedAtMillis >= EXPIRY_MILLIS

    companion object {
        const val EXPIRY_MILLIS = 14 * 60 * 1000L
    }
}
