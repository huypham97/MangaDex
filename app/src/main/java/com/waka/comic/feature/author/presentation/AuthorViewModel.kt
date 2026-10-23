package com.waka.comic.feature.author.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.map
import com.waka.comic.core.common.AppError
import com.waka.comic.core.common.Resource
import com.waka.comic.core.common.UiState
import com.waka.comic.core.image.CoverSize
import com.waka.comic.core.image.ImageUrlBuilder
import com.waka.comic.feature.author.domain.model.AuthorProfile
import com.waka.comic.feature.author.domain.repository.AuthorRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthorViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: AuthorRepository,
    private val images: ImageUrlBuilder,
) : ViewModel() {

    // Tên khoá = tên thuộc tính của `AuthorRoute(val authorId: String)` (B17-20).
    private val authorId: String = checkNotNull(savedStateHandle["authorId"])

    private val _profile = MutableStateFlow<UiState<AuthorProfile>>(UiState.Loading)
    val profile: StateFlow<UiState<AuthorProfile>> = _profile.asStateFlow()

    private val works = if (authorId.isBlank()) null else repository.getWorks(authorId)

    /**
     * Trích xuất và quan sát luồng PagingData bên trong Object
     *
     * - Trích xuất qua toán tử: `works?.items` (Nếu works null thì trả về luồng rỗng).
     * - `.map`: Ánh xạ dữ liệu thô sang dữ liệu UI (ví dụ đổi link ảnh bìa).
     * - `.cachedIn(viewModelScope)`: BẮT BUỘC PHẢI CÓ. Đóng băng dữ liệu phân trang trên RAM
     *   để khi người dùng xoay màn hình hoặc đi sang màn chi tiết rồi Back lại, dữ liệu không bị nạp lại từ đầu.
     */
    val items: Flow<PagingData<AuthorWorkUi>> = (works?.items ?: flowOf(PagingData.empty()))
        .map { data -> data.map { AuthorWorkUi(it, images.cover(it.cover, CoverSize.Medium)) } }
        .cachedIn(viewModelScope)

    /** Số tác phẩm (`total` của `/manga`); null khi chưa có (ẩn số, Q27). */
    val totalWorks: StateFlow<Int?> = works?.total ?: MutableStateFlow(null)

    private var profileJob: Job? = null

    init {
        retryProfile()
    }

    fun retryProfile() {
        profileJob?.cancel()
        if (authorId.isBlank()) {
            _profile.value = UiState.Error(AppError.Http(HTTP_NOT_FOUND))
            return
        }
        _profile.value = UiState.Loading
        profileJob = viewModelScope.launch {
            _profile.value = when (val result = repository.getAuthor(authorId)) {
                is Resource.Success -> UiState.Content(result.data)
                is Resource.Error -> UiState.Error(result.error)
            }
        }
    }

    private companion object {
        const val HTTP_NOT_FOUND = 404
    }
}