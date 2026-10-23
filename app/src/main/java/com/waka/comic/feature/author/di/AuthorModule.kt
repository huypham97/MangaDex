package com.waka.comic.feature.author.di

import com.waka.comic.feature.author.data.AuthorRepositoryImpl
import com.waka.comic.feature.author.domain.repository.AuthorRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class AuthorModule {
    @Binds
    abstract fun bindAuthorRepository(impl: AuthorRepositoryImpl): AuthorRepository
}
