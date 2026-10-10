package com.waka.comic.core.session

/**
 * Cặp token OAuth. Chỉ nằm trong [SessionStorage] (mã hoá) và bộ nhớ – KHÔNG lưu vào Room.
 * `toString()` được che để token không lọt vào log/crash report.
 */
data class AuthTokens(
    val accessToken: String,
    val refreshToken: String,
) {
    override fun toString(): String = "AuthTokens(accessToken=***, refreshToken=***)"
}
