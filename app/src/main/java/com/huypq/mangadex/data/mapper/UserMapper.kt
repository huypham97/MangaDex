package com.huypq.mangadex.data.mapper

import com.huypq.mangadex.data.remote.dto.UserDto
import com.huypq.mangadex.domain.model.User

/** Maps the API representation of a user to the domain [User]. */
fun UserDto.toDomain(): User = User(
    id = id,
    username = attributes.username,
    roles = attributes.roles,
)