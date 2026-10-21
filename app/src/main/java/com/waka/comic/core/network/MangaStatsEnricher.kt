package com.waka.comic.core.network

import com.waka.comic.core.model.MangaListItem
import kotlinx.coroutines.CancellationException
import javax.inject.Inject

/**
 * Gắn lượt theo dõi và điểm đánh giá vào một trang truyện bằng MỘT lần gọi statistics batch (tránh N+1).
 * Lỗi (mạng/401/429/5xx) hoặc thiếu mục → giữ null, không làm hỏng trang. `CancellationException` luôn ném lại.
 * [XÁC MINH R3]: statistics không ghi `security: []`; đang gọi không token như Detail (D1).
 */
class MangaStatsEnricher @Inject constructor(
    private val statisticsApi: StatisticsApi,
) {
    suspend fun enrich(items: List<MangaListItem>): List<MangaListItem> {
        if (items.isEmpty()) return items
        return try {
            val stats = statisticsApi.getStatisticsBatch(items.map { it.id }).statistics
            items.map { item ->
                val s = stats[item.id] ?: return@map item
                item.copy(follows = s.follows, ratingAverage = s.rating.average)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            items
        }
    }
}