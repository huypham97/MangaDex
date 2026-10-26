package com.waka.comic.feature.home.domain.repository

import com.waka.comic.core.common.Resource
import com.waka.comic.core.model.Manga
import kotlinx.coroutines.flow.Flow

/** Nguồn dữ liệu cho từng khối Trang chủ. Mỗi khối gọi riêng để lỗi một khối không ảnh hưởng khối khác (D8). */
interface HomeRepository {
    /** Truyện mới ra, nhiều người theo dõi nhất; [createdAtSinceUtc] định dạng `yyyy-MM-dd'T'HH:mm:ss`. */
    suspend fun getBanners(createdAtSinceUtc: String, limit: Int = 5): Resource<List<Manga>>
    suspend fun getLatest(limit: Int = 10): Resource<List<Manga>>
    suspend fun getCompleted(limit: Int = 10): Resource<List<Manga>>
    suspend fun getRecommended(limit: Int = 10): Resource<List<Manga>>

    /** "Nội dung vừa xem" của [userId] (Room → `GET /manga?ids[]`). */
    suspend fun getRecent(userId: String, limit: Int = 10): Resource<List<Manga>>

    /** Id truyện vừa xem (Room), mới nhất trước. Phát lại mỗi khi lịch sử đổi (đọc chương mới, xoá khỏi "Đang đọc"). */
    fun observeRecentMangaIds(userId: String, limit: Int = 10): Flow<List<String>>

    /** Thông tin truyện theo [ids] bằng MỘT lần gọi batch, đúng thứ tự [ids]. [ids] rỗng thì không gọi API. */
    suspend fun getMangaByIds(ids: List<String>): Resource<List<Manga>>
}
