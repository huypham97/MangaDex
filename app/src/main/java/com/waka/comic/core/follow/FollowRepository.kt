package com.waka.comic.core.follow

import com.waka.comic.core.common.Resource

/**
 * Theo dõi truyện (đồng bộ server, Q1). Chỉ gọi khi đã đăng nhập.
 * // [CẦN CHỐT Q18] Dùng chung Detail (♥) và Tủ truyện nên nằm ở `core/follow`.
 */
interface FollowRepository {
    /** 200 → true, 404 → false (KHÔNG phải lỗi). Mã khác → [Resource.Error]. */
    suspend fun isFollowing(mangaId: String): Resource<Boolean>

    /** Thành công → phát [FollowEvent.Followed]. Lỗi → không phát gì. */
    suspend fun follow(mangaId: String): Resource<Unit>

    /** Thành công → phát [FollowEvent.Unfollowed]. Lỗi → không phát gì. */
    suspend fun unfollow(mangaId: String): Resource<Unit>
}