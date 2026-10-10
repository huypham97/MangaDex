package com.waka.comic.core.di

import com.waka.comic.core.network.MangaApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import java.time.Clock
import javax.inject.Singleton

/** Các API/dịch vụ dùng chung giữa nhiều feature. */
@Module
@InstallIn(SingletonComponent::class)
object CoreDataModule {

    @Provides
    @Singleton
    fun provideMangaApi(@ApiServer retrofit: Retrofit): MangaApi = retrofit.create(MangaApi::class.java)

    /** Đồng hồ UTC; test thay bằng `Clock.fixed(...)`. */
    @Provides
    fun provideClock(): Clock = Clock.systemUTC()
}
