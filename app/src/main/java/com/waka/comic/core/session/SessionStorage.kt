package com.waka.comic.core.session

/**
 * Nơi lưu token an toàn (D2). Đọc đồng bộ từ cache trong bộ nhớ để `AuthInterceptor`
 * không phải I/O trên mỗi request; ghi/xoá/nạp từ đĩa là `suspend`.
 */
interface SessionStorage {
    /** Token hiện có trong bộ nhớ (null nếu chưa nạp hoặc chưa đăng nhập). */
    fun getTokens(): AuthTokens?

    /** Lưu token (mã hoá xuống đĩa) rồi cập nhật cache. */
    suspend fun saveTokens(tokens: AuthTokens)

    /** Xoá token khỏi bộ nhớ và đĩa. Cache luôn được xoá kể cả khi ghi đĩa lỗi. */
    suspend fun clear()

    /** Nạp token từ đĩa vào cache; dữ liệu hỏng/không giải mã được → coi như không có token. */
    suspend fun loadFromDisk()
}
