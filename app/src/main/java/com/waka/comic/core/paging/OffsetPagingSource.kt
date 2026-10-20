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
    private val idOf: ((T) -> Any)? = null,
    private val maxOffset: Int? = null,
    private val fetch: suspend (offset: Int, limit: Int) -> OffsetPage<T>,
) : PagingSource<Int, T>() {

    private val seenIds = HashSet<Any>()

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, T> {
        val offset = params.key ?: 0
        val limit =
            if (maxOffset == null) params.loadSize else minOf(params.loadSize, maxOffset - offset)
        if (limit <= 0) return LoadResult.Page(emptyList(), prevKey = null, nextKey = null)
        return try {
            val page = fetch(offset, limit)
            val next = offset + page.items.size
            val hasMore =
                page.items.isNotEmpty() && next < page.total && (maxOffset == null || next < maxOffset)
            val data = dedupe(page.items)
            LoadResult.Page(data = data, prevKey = null, nextKey = next.takeIf { hasMore })
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }

    private fun dedupe(items: List<T>): List<T> {
        val idOf = idOf ?: return items
        val newIds = HashSet<Any>()
        val fresh = ArrayList<T>(items.size)
        for (item in items) {
            val id = idOf(item)
            if (id !in seenIds && newIds.add(id)) fresh.add(item)
        }
        seenIds.addAll(newIds)
        return fresh
    }

    /** Làm mới thì tải lại từ đầu (danh sách chương không cần giữ vị trí tương đối). */
    override fun getRefreshKey(state: PagingState<Int, T>): Int? = null
}