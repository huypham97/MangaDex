package com.waka.comic.feature.reader.domain.usecase

import com.waka.comic.core.database.ReadingHistoryDao
import com.waka.comic.core.database.ReadingHistoryEntity
import com.waka.comic.core.session.AuthState
import com.waka.comic.core.session.SessionManager
import com.waka.comic.feature.reader.domain.repository.ReadMarkerRepository
import kotlinx.coroutines.CancellationException
import java.time.Clock
import javax.inject.Inject

/**
 * Ghi nhận chương đã đọc (PBI-23), gọi khi Reader tải ảnh thành công và có ảnh (D1).
 *
 * 1. Chỉ khi LoggedIn (D2); LoggedOut thì không ghi Room, không gọi API.
 * 2. Ghi Room `reading_history` TRƯỚC (D3): `upsert` nên đọc lại chỉ cập nhật `readAt`, không nhân đôi dòng.
 *    `userId` là khoá nên chưa biết `userId` (D12: `/user/me` chưa về) thì bỏ qua bước Room.
 * 3. Gọi `POST /manga/{id}/read` SAU Room (D4). Lỗi mạng/server bị bỏ qua, không retry, không hàng đợi (D5).
 * Mỗi bước bọc riêng để lỗi bước này không chặn bước kia; `CancellationException` luôn ném lại.
 */
class RecordChapterReadUseCase @Inject constructor(
    private val readingHistoryDao: ReadingHistoryDao,
    private val readMarkerRepository: ReadMarkerRepository,
    private val sessionManager: SessionManager,
    private val clock: Clock,
) {
    suspend operator fun invoke(
        mangaId: String,
        chapterId: String,
        chapterNumber: String? = null,
    ) {
        val authState = sessionManager.authState.value as? AuthState.LoggedIn ?: return

        authState.userId?.let { userId ->
            ignoringFailure {
                val now = clock.millis()
                readingHistoryDao.insertIfAbsent(
                    ReadingHistoryEntity(
                        userId = userId,
                        mangaId = mangaId,
                        chapterId = chapterId,
                        readAt = now,
                        chapterNumber = chapterNumber,
                    )
                )
                readingHistoryDao.touch(userId, chapterId, now, chapterNumber)
            }
        }
        ignoringFailure { readMarkerRepository.markRead(mangaId, chapterId) }
    }

    private inline fun ignoringFailure(block: () -> Unit) {
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // TODO: logging
        }
    }
}