package com.waka.comic.core.network

import com.waka.comic.core.network.dto.MangaListResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

/** Luôn truyền tường minh (D10): API mặc định cả `erotica`. */
val SafeContentRatings: List<String> = listOf("safe", "suggestive")

/** Kèm ảnh bìa và tác giả trong cùng một lần gọi. */
val CoverAndAuthor: List<String> = listOf("cover_art", "author")

/** Endpoint công khai (`security: []`) của `api.mangadex.org`, không gắn token. */
interface MangaApi {

    /** `GET /manga`: một endpoint, nhiều bộ lọc. Tham số null thì không gửi. Giá trị `order[...]`: `asc`/`desc`. */
    @GET("manga")
    suspend fun getMangaList(
        @Query("limit") limit: Int,
        @Query("offset") offset: Int = 0,
        @Query("contentRating[]") contentRating: List<String> = SafeContentRatings,
        @Query("includes[]") includes: List<String> = CoverAndAuthor,
        @Query("status[]") status: List<String>? = null,
        @Query("ids[]") ids: List<String>? = null,
        /** `YYYY-MM-DDTHH:MM:SS`, múi giờ UTC+0, không có hậu tố `Z`. */
        @Query("createdAtSince") createdAtSince: String? = null,
        @Query("order[latestUploadedChapter]") orderLatestUploadedChapter: String? = null,
        @Query("order[followedCount]") orderFollowedCount: String? = null,
        @Query("order[rating]") orderRating: String? = null,
    ): MangaListResponseDto
}
