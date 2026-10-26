package com.waka.comic.feature.reader.di

import com.waka.comic.feature.reader.data.ReadMarkerRepositoryImpl
import com.waka.comic.feature.reader.data.ReaderRepositoryImpl
import com.waka.comic.feature.reader.domain.repository.ReadMarkerRepository
import com.waka.comic.feature.reader.domain.repository.ReaderRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class ReaderModule {
    @Binds
    abstract fun bindReaderRepository(impl: ReaderRepositoryImpl): ReaderRepository

    @Binds
    abstract fun bindReadMarkerRepository(impl: ReadMarkerRepositoryImpl): ReadMarkerRepository
}