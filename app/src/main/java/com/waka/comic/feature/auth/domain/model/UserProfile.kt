package com.waka.comic.feature.auth.domain.model

/**
 * Thông tin tài khoản lấy từ `GET /user/me`. Chỉ có field mà API trả về:
 * KHÔNG có email, avatar, số điện thoại... (xem PBI-06).
 */
data class UserProfile(
    val id: String,
    val username: String,
)
