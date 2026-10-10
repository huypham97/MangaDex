package com.waka.comic.core.network

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json

/**
 * Cấu hình JSON dùng chung cho Retrofit và [ErrorMapper].
 * - `ignoreUnknownKeys`: API MangaDex có nhiều field ngoài phạm vi.
 * - `explicitNulls = false`: không gửi `"email": null` khi login bằng username (chỉ `password` bắt buộc).
 */
@OptIn(ExperimentalSerializationApi::class)
val WakaJson: Json = Json {
    ignoreUnknownKeys = true
    explicitNulls = false
}
