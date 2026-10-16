package com.waka.comic.feature.reader.domain.usecase

import com.waka.comic.core.common.Resource
import com.waka.comic.core.common.map
import com.waka.comic.feature.reader.domain.model.ChapterPages
import com.waka.comic.feature.reader.domain.repository.ReaderRepository
import java.time.Clock
import javax.inject.Inject

/**
 * Lấy at-home của chương và đóng dấu `fetchedAtMillis` (D15) để biết khi nào cần lấy lại (15 phút, D4).
 * Chương không có ảnh vẫn là Success với `data` rỗng (UI hiện màn chương rỗng, D5).
 */
class GetChapterPagesUseCase @Inject constructor(
    private val repository: ReaderRepository,
    private val clock: Clock,
) {
    suspend operator fun invoke(chapterId: String): Resource<ChapterPages> =
        repository.getAtHomeServer(chapterId).map { server ->
            ChapterPages(
                chapterId = chapterId,
                baseUrl = server.baseUrl,
                hash = server.hash,
                data = server.data,
                dataServer = server.dataServer,
                fetchedAtMillis = clock.millis(),
            )
        }
}