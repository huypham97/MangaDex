package com.waka.comic.feature.detail.domain.repository

import com.waka.comic.core.common.Resource

/**
 * Theo dõi truyện (đồng bộ server, Q1). Chỉ gọi khi đã đăng nhập.
 * TODO(PBI-15): chuyển lên dùng chung khi làm Tủ truyện (B16-20: đồng bộ Tủ truyện nằm ngoài phạm vi).
 */
interface FollowRepository {
    /** 200 → true, 404 → false (KHÔNG phải lỗi). Mã khác → [Resource.Error]. */
    suspend fun isFollowing(mangaId: String): Resource<Boolean>

    suspend fun follow(mangaId: String): Resource<Unit>

    suspend fun unfollow(mangaId: String): Resource<Unit>
}