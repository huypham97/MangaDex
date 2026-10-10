package com.waka.comic.core.network

/**
 * Đánh dấu method Retrofit cần `Authorization: Bearer` (api.yaml: endpoint không có `security: []`,
 * như `/user/me`, `/manga/{id}/follow`...). [AuthInterceptor] chỉ gắn token cho các method này, vì
 * tài liệu MangaDex yêu cầu không gửi token khi API không cần.
 */
@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
annotation class RequiresAuth
