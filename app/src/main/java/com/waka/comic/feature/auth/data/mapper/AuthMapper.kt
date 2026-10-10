package com.waka.comic.feature.auth.data.mapper

import com.waka.comic.core.network.dto.UserMeResponseDto
import com.waka.comic.feature.auth.domain.model.UserProfile

internal fun UserMeResponseDto.toDomain(): UserProfile =
    UserProfile(id = data.id, username = data.attributes.username)
