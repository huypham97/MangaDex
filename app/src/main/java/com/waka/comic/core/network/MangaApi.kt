package com.waka.comic.core.network

import com.waka.comic.core.network.dto.AtHomeResponseDto
import com.waka.comic.core.network.dto.ChapterEntityResponseDto
import com.waka.comic.core.network.dto.ChapterFeedResponseDto
import com.waka.comic.core.network.dto.ChapterReadRequest
import com.waka.comic.core.network.dto.MangaEntityResponseDto
import com.waka.comic.core.network.dto.MangaListResponseDto
import com.waka.comic.core.network.dto.ReadMarkersResponseDto
import com.waka.comic.core.network.dto.StatisticsResponseDto
import okhttp3.ResponseBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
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
        /** Tìm theo tiêu đề. Retrofit tự mã hoá UTF-8 (B10-6, B10-7). */
        @Query("title") title: String? = null,
        @Query("authors[]") authors: List<String>? = null,
        /** Mặc định `includedTagsMode=AND` phía server. */
        @Query("includedTags[]") includedTags: List<String>? = null,
        @Query("order[relevance]") orderRelevance: String? = null,
        /** `1`/`0`. Chỉ truyền khi `CatalogConfig.FILTER_AVAILABLE_CHAPTERS` bật (Q12). */
        @Query("hasAvailableChapters") hasAvailableChapters: String? = null,
        /** uuid tác giả HOẶC hoạ sĩ (màn Tác giả, Q23). Null thì không gửi. */
        @Query("authorOrArtist") authorOrArtist: String? = null,
    ): MangaListResponseDto

    /** `GET /manga/{id}`: chi tiết một truyện (kèm bìa và tác giả). */
    @GET("manga/{id}")
    suspend fun getManga(
        @Path("id") id: String,
        @Query("includes[]") includes: List<String> = CoverAndAuthor,
    ): MangaEntityResponseDto

    /** `GET /statistics/manga/{uuid}`: public (D1), dùng được khi chưa đăng nhập. */
    @GET("statistics/manga/{uuid}")
    suspend fun getStatistics(@Path("uuid") uuid: String): StatisticsResponseDto

    /**
     * `GET /manga/{id}/feed`: danh sách chương, phân trang theo offset. [translatedLanguage] null → mọi ngôn ngữ.
     * `includeUnavailable=1` (D4) để vẫn hiện chương không khả dụng (UI làm mờ).
     */
    @GET("manga/{id}/feed")
    suspend fun getFeed(
        @Path("id") id: String,
        @Query("limit") limit: Int,
        @Query("offset") offset: Int = 0,
        @Query("translatedLanguage[]") translatedLanguage: List<String>? = null,
        @Query("contentRating[]") contentRating: List<String> = SafeContentRatings,
        @Query("order[chapter]") orderChapter: String = "desc",
        @Query("includeUnavailable") includeUnavailable: String = "1",
    ): ChapterFeedResponseDto

    /** `GET /manga/{id}/read`: id các chương đã đọc. Cần Bearer, chỉ gọi khi đã đăng nhập (D8). */
    @RequiresAuth
    @GET("manga/{id}/read")
    suspend fun getReadMarkers(@Path("id") id: String): ReadMarkersResponseDto

    /**
     * `POST /manga/{id}/read`: đánh dấu chương đã đọc (PBI-23). Cần Bearer, chỉ gọi khi đã đăng nhập.
     * Trả [ResponseBody] để non-2xx ném `HttpException` (giống `FollowApi`); body không dùng.
     */
    @RequiresAuth
    @POST("manga/{id}/read")
    suspend fun markChapterRead(
        @Path("id") mangaId: String,
        @Body request: ChapterReadRequest,
    ): ResponseBody

    /** `GET /chapter/{id}`: thông tin một chương (số chương, tập, tên, ngôn ngữ...). */
    @GET("chapter/{id}")
    suspend fun getChapter(@Path("id") id: String): ChapterEntityResponseDto

    /**
     * `GET /at-home/server/{chapterId}`: máy chủ ảnh của chương. `baseUrl` chỉ dùng được cho đúng chương này
     * và 15 phút kể từ lúc trả về.
     */
    @GET("at-home/server/{chapterId}")
    suspend fun getAtHomeServer(@Path("chapterId") chapterId: String): AtHomeResponseDto
}
