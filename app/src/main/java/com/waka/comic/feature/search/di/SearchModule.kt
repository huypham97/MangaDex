package com.waka.comic.feature.search.di

import com.waka.comic.feature.search.data.SearchHistoryRepositoryImpl
import com.waka.comic.feature.search.data.SearchRepositoryImpl
import com.waka.comic.feature.search.domain.repository.SearchHistoryRepository
import com.waka.comic.feature.search.domain.repository.SearchRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class SearchModule {
    @Binds
    abstract fun bindSearchRepository(impl: SearchRepositoryImpl): SearchRepository

    @Binds
    abstract fun bindSearchHistoryRepository(impl: SearchHistoryRepositoryImpl): SearchHistoryRepository
}