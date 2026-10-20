package com.waka.comic.feature.browse.di

import com.waka.comic.feature.browse.data.BrowseRepositoryImpl
import com.waka.comic.feature.browse.domain.repository.BrowseRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class BrowseModule {
    @Binds
    abstract fun bindBrowseRepository(impl: BrowseRepositoryImpl): BrowseRepository
}
