package com.waka.comic.core.paging

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingSource
import androidx.paging.PagingState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import kotlinx.coroutines.delay

/**
 * `PagingSource` giả cho `@Preview`: trả về [data] ngay, trả lỗi khi có [error],
 * hoặc treo vô hạn khi [stayLoading] để mô phỏng trạng thái đang tải.
 */
internal class PreviewPagingSource<T : Any>(
    private val data: List<T>,
    private val error: Throwable?,
    private val stayLoading: Boolean,
) : PagingSource<Int, T>() {

    override fun getRefreshKey(state: PagingState<Int, T>): Int? = null

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, T> {
        if (stayLoading) delay(Long.MAX_VALUE)
        error?.let { return LoadResult.Error(it) }
        return LoadResult.Page(data = data, prevKey = null, nextKey = null)
    }
}

/** Tạo [LazyPagingItems] cho `@Preview` mà không cần ViewModel/network. */
@Composable
internal fun <T : Any> rememberPreviewPagingItems(
    data: List<T> = emptyList(),
    error: Throwable? = null,
    stayLoading: Boolean = false,
): LazyPagingItems<T> {
    val pager = remember(data, error, stayLoading) {
        Pager(PagingConfig(pageSize = 20, enablePlaceholders = false)) {
            PreviewPagingSource(data = data, error = error, stayLoading = stayLoading)
        }
    }
    return pager.flow.collectAsLazyPagingItems()
}
