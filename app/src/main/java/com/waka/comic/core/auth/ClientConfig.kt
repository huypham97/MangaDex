package com.waka.comic.core.auth

/**
 * `client_id` / `client_secret` của Personal Client (hướng P1: đọc từ cấu hình build, không commit).
 * `toString()` được che để secret không lọt vào log.
 */
class ClientConfig(
    val clientId: String,
    val clientSecret: String,
) {
    val isConfigured: Boolean get() = clientId.isNotBlank() && clientSecret.isNotBlank()

    override fun toString(): String = "ClientConfig(clientId=$clientId, clientSecret=***)"
}
