package com.waka.comic.feature.detail.di

import com.waka.comic.feature.detail.data.DetailRepositoryImpl
import com.waka.comic.feature.detail.data.repository.ChapterRepositoryImpl
import com.waka.comic.feature.detail.data.repository.FollowRepositoryImpl
import com.waka.comic.feature.detail.domain.repository.ChapterRepository
import com.waka.comic.feature.detail.domain.repository.DetailRepository
import com.waka.comic.feature.detail.domain.repository.FollowRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class DetailModule {
    @Binds
    abstract fun bindDetailRepository(impl: DetailRepositoryImpl): DetailRepository

    @Binds
    abstract fun bindChapterRepository(impl: ChapterRepositoryImpl): ChapterRepository

    @Binds
    abstract fun bindFollowRepository(impl: FollowRepositoryImpl): FollowRepository
}