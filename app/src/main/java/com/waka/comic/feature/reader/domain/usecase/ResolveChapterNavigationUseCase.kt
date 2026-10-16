package com.waka.comic.feature.reader.domain.usecase

import com.waka.comic.core.common.Resource
import com.waka.comic.core.common.map
import com.waka.comic.core.model.Chapter
import com.waka.comic.feature.reader.domain.model.ChapterNavigation
import com.waka.comic.feature.reader.domain.repository.ReaderRepository
import javax.inject.Inject

/**
 * Tìm chương trước/sau từ feed `order[chapter]=asc` (D16). So với spec: lọc theo ngôn ngữ của chương đang đọc, bỏ chương
 * không khả dụng/`externalUrl`, gộp các bản trùng số chương (nhiều nhóm dịch), và lặp trang khi truyện có > 500 chương.
 */
class ResolveChapterNavigationUseCase @Inject constructor(
    private val repository: ReaderRepository,
) {
    suspend operator fun invoke(
        chapterId: String,
        mangaId: String,
        language: String?,
    ): Resource<ChapterNavigation> = repository.getChapterFeed(mangaId, language).map { feed ->
        val readable = dedupeByNumber(
            chapters = feed.filter { it.externalUrl == null && !it.isUnavailable },
            currentId = chapterId,
        )
        val index = readable.indexOfFirst { it.id == chapterId }
        if (index < 0) {
            ChapterNavigation(null, null, isFirst = false, isLast = false, chapters = readable)
        } else {
            ChapterNavigation(
                previousId = readable.getOrNull(index - 1)?.id,
                nextId = readable.getOrNull(index + 1)?.id,
                isFirst = index == 0,
                isLast = index == readable.lastIndex,
                chapters = readable,
            )
        }
    }

    /** Mỗi số chương giữ một bản (ưu tiên bản đang đọc, nếu không thì bản đầu); chương không có số giữ nguyên hết. */
    private fun dedupeByNumber(chapters: List<Chapter>, currentId: String): List<Chapter> {
        val chosenByNumber = chapters.filter { it.number != null }
            .groupBy { it.number }
            .mapValues { (_, group) -> group.firstOrNull { it.id == currentId } ?: group.first() }
        val emitted = mutableSetOf<String?>()
        return chapters.filter { chapter ->
            val number = chapter.number ?: return@filter true
            chosenByNumber[number]?.id == chapter.id && emitted.add(number)
        }
    }
}