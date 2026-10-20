package com.waka.comic.core.network

import com.waka.comic.core.network.dto.StatisticsResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * `GET /statistics/manga?manga[]=`: thống kê của nhiều truyện trong một lần gọi (tránh N+1).
 * Không gắn `@RequiresAuth`, giống `MangaApi.getStatistics` (D1). [XÁC MINH R3] chưa kiểm chứng khi chưa đăng nhập;
 * nơi gọi phải coi lỗi là "không có số liệu", không làm hỏng danh sách.
 */
interface StatisticsApi {
    @GET("statistics/manga")
    suspend fun getStatisticsBatch(@Query("manga[]") ids: List<String>): StatisticsResponseDto
}
