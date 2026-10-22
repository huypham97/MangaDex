package com.waka.comic.core.follow

import com.waka.comic.core.common.Resource
import com.waka.comic.core.common.safeApiCall
import com.waka.comic.core.network.ErrorMapper
import com.waka.comic.core.network.FollowApi
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import javax.inject.Inject

class FollowRepositoryImpl @Inject constructor(
    private val api: FollowApi,
    private val eventBus: FollowEventBus,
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
            .also { if (it is Resource.Success) eventBus.emit(FollowEvent.Followed(mangaId)) }

    override suspend fun unfollow(mangaId: String): Resource<Unit> =
        safeApiCall { api.unfollow(mangaId).close() }
            .also { if (it is Resource.Success) eventBus.emit(FollowEvent.Unfollowed(mangaId)) }

    private companion object {
        const val HTTP_NOT_FOUND = 404
    }
}