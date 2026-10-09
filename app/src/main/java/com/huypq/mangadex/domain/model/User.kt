package com.huypq.mangadex.domain.model

/**
 * A MangaDex user as the rest of the app works with it.
 *
 * @property id unique user id.
 * @property username display name.
 * @property roles role names granted to the user.
 */
data class User(
    val id: String,
    val username: String,
    val roles: List<String> = emptyList(),
)
