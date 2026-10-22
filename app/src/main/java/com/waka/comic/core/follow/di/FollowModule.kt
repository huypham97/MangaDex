package com.waka.comic.core.follow.di

import com.waka.comic.core.follow.FollowEventBus
import com.waka.comic.core.follow.FollowEvents
import com.waka.comic.core.follow.FollowRepository
import com.waka.comic.core.follow.FollowRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class FollowModule {
    @Binds
    abstract fun bindFollowRepository(impl: FollowRepositoryImpl): FollowRepository

    @Binds
    abstract fun bindFollowEvents(impl: FollowEventBus): FollowEvents
}