package com.waka.comic.core.common

/**
 * Chọn một chuỗi từ object đa ngôn ngữ của MangaDex (`{"en": "...", "ja-ro": "..."}`).
 * Thứ tự: ngôn ngữ ưu tiên (vi → en) → ngôn ngữ gốc → phần tử đầu → [fallback].
 * [CẦN CHỐT: quy tắc chọn ngôn ngữ hiển thị – đây là đề xuất của ARCHITECTURE, chưa được PO xác nhận.]
 */
fun Map<String, String>.pickLocalized(
    originalLanguage: String? = null,
    preferred: List<String> = listOf("vi", "en"),
    fallback: String = "",
): String {
    for (lang in preferred) this[lang]?.takeIf { it.isNotBlank() }?.let { return it }
    originalLanguage?.let { lang -> this[lang]?.takeIf { it.isNotBlank() }?.let { return it } }
    return values.firstOrNull { it.isNotBlank() } ?: fallback
}
