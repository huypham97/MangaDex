package com.waka.comic.core.common

import androidx.compose.runtime.Immutable

/** Trạng thái của một khối dữ liệu tải bất đồng bộ trên màn hình. */
@Immutable
sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Content<T>(val data: T) : UiState<T>
    data class Error(val error: AppError) : UiState<Nothing>
}
