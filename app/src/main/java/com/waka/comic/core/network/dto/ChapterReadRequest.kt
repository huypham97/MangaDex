package com.waka.comic.core.network.dto

import kotlinx.serialization.Serializable

/** Body của `POST /manga/{id}/read`. Chỉ gửi `chapterIdsRead` (không có `chapterIdsUnread`). */
@Serializable
data class ChapterReadRequest(val chapterIdsRead: List<String>)
