package com.waka.comic.feature.detail.domain.repository

import com.waka.comic.core.common.Resource
import com.waka.comic.feature.detail.domain.model.MangaDetail
import com.waka.comic.feature.detail.domain.model.MangaStats

/** Dữ liệu màn Chi tiết; mọi API đều public nên dùng được khi chưa đăng nhập. */
interface DetailRepository {
    suspend fun getManga(mangaId: String): Resource<MangaDetail>

    suspend fun getStats(mangaId: String): Resource<MangaStats>

    /** Tổng số chương đọc được: ưu tiên tiếng Việt → Anh → mọi ngôn ngữ (lấy mức đầu tiên có chương). */
    suspend fun getChapterCount(mangaId: String): Resource<Int>
}
