package com.waka.comic.feature.home.domain.usecase

import com.waka.comic.core.common.Resource
import com.waka.comic.core.model.Manga
import com.waka.comic.feature.home.domain.repository.HomeRepository
import java.time.Clock
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import javax.inject.Inject

/**
 * Banner Trang chủ: lấy tối đa [BANNER_LIMIT] truyện mới nhiều theo dõi nhất. `createdAtSince = now(UTC) − N ngày`,
 * N = 30 → 60 → 90 cho tới khi đủ (D7). Hết 90 ngày vẫn thiếu thì trả số đang có (0 → UI ẩn khối).
 * Lỗi giữa chừng mà đã có kết quả từ mốc trước thì giữ kết quả đó, không làm mất banner.
 */
class LoadHomeBannersUseCase @Inject constructor(
    private val repository: HomeRepository,
    private val clock: Clock,
) {
    suspend operator fun invoke(): Resource<List<Manga>> {
        var best: List<Manga> = emptyList()
        for (days in WINDOWS_DAYS) {
            when (val result = repository.getBanners(sinceUtc(days), BANNER_LIMIT)) {
                is Resource.Success -> {
                    if (result.data.size >= BANNER_LIMIT) return result
                    if (result.data.size > best.size) best = result.data
                }
                is Resource.Error -> return if (best.isNotEmpty()) Resource.Success(best) else result
            }
        }
        return Resource.Success(best)
    }

    private fun sinceUtc(days: Long): String =
        FORMATTER.format(clock.instant().minus(days, ChronoUnit.DAYS))

    private companion object {
        const val BANNER_LIMIT = 5
        val WINDOWS_DAYS = listOf(30L, 60L, 90L)
        val FORMATTER: DateTimeFormatter = DateTimeFormatter
            .ofPattern("yyyy-MM-dd'T'HH:mm:ss")
            .withZone(ZoneOffset.UTC)
    }
}
