package com.waka.comic.core.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import kotlinx.coroutines.CancellationException

/** Một trang theo offset: [items] của trang và [total] toàn bộ phía server. */
class OffsetPage<T>(val items: List<T>, val total: Int)

/**
 * Phân trang kiểu `limit/offset` của MangaDex. Khoá trang = offset. Hết dữ liệu khi `offset + đã tải >= total`.
 * Lỗi được ném ra dạng Throwable (đã chuẩn hoá ở UI bằng `ErrorMapper`).
 */
class OffsetPagingSource<T : Any>(
    private val fetch: suspend (offset: Int, limit: Int) -> OffsetPage<T>,
) : PagingSource<Int, T>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, T> {
        val offset = params.key ?: 0
        return try {
            val page = fetch(offset, params.loadSize)
            val next = offset + page.items.size
            LoadResult.Page(
                data = page.items,
                prevKey = null,
                nextKey = next.takeIf { page.items.isNotEmpty() && it < page.total }
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }

    /** Làm mới thì tải lại từ đầu (danh sách chương không cần giữ vị trí tương đối). */
    override fun getRefreshKey(state: PagingState<Int, T>): Int? = null
}