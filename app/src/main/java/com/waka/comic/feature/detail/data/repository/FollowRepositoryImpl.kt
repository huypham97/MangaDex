package com.waka.comic.feature.detail.data.repository

import com.waka.comic.core.common.Resource
import com.waka.comic.core.common.safeApiCall
import com.waka.comic.core.network.ErrorMapper
import com.waka.comic.core.network.FollowApi
import com.waka.comic.feature.detail.domain.repository.FollowRepository
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import javax.inject.Inject

// TODO(PBI-15): dùng chung với Tủ truyện.
class FollowRepositoryImpl @Inject constructor(
    private val api: FollowApi,
) : FollowRepository {

    override suspend fun isFollowing(mangaId: String): Resource<Boolean> = try {
        val response = api.isFollowing(mangaId)
        // `Response<T>` không ném HttpException: tự đọc mã HTTP (V5).
        val result = when {
            response.isSuccessful -> Resource.Success(true)
            response.code() == HTTP_NOT_FOUND -> Resource.Success(false) // 404 = chưa follow, không phải lỗi (H16-4)
            else -> Resource.Error(ErrorMapper.map(HttpException(response))) // 401 → Unauthorized, 429/5xx → Http
        }
        response.body()?.close()
        result
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Resource.Error(ErrorMapper.map(e))
    }

    override suspend fun follow(mangaId: String): Resource<Unit> =
        safeApiCall { api.follow(mangaId).close() }

    override suspend fun unfollow(mangaId: String): Resource<Unit> =
        safeApiCall { api.unfollow(mangaId).close() }

    private companion object {
        const val HTTP_NOT_FOUND = 404
    }
}