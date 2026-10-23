package com.waka.comic.feature.author.domain.model

import androidx.paging.PagingData
import com.waka.comic.core.model.MangaListItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

/** Tác phẩm của một tác giả: danh sách phân trang + [total] (null khi chưa có trang nào về). */
data class AuthorWorks(
    val items: Flow<PagingData<MangaListItem>>,
    val total: StateFlow<Int?>,
)
