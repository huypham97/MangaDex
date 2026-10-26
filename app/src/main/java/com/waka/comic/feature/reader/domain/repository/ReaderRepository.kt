package com.waka.comic.feature.reader.domain.repository

import com.waka.comic.core.common.Resource
import com.waka.comic.core.model.Chapter
import com.waka.comic.feature.reader.domain.model.AtHomeServer

interface ReaderRepository {
    suspend fun getAtHomeServer(chapterId: String): Resource<AtHomeServer>

    suspend fun getChapter(chapterId: String): Resource<Chapter>

    /** `GET /manga/{id}/read` (cần Bearer, chỉ gọi khi LoggedIn): id các chương đã đọc, để gộp với Room (PBI-24). */
    suspend fun getReadChapterIds(mangaId: String): Resource<List<String>>

    /**
     * Toàn bộ chương của truyện theo thứ tự cũ → mới (`order[chapter]=asc`), lọc theo [language] nếu có,
     * bỏ chương không khả dụng. Tự lặp trang (500/trang) cho tới hết `total`.
     */
    suspend fun getChapterFeed(mangaId: String, language: String?): Resource<List<Chapter>>
}