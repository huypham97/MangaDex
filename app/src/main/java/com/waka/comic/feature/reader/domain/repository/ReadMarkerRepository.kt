package com.waka.comic.feature.reader.domain.repository

import com.waka.comic.core.common.Resource

/** Đồng bộ "đã đọc" lên server. Cần đăng nhập; chỉ gọi khi LoggedIn. */
interface ReadMarkerRepository {
    suspend fun markRead(mangaId: String, chapterId: String): Resource<Unit>
}