package com.waka.comic.feature.detail.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.waka.comic.core.common.Resource
import com.waka.comic.core.common.UiState
import com.waka.comic.core.image.CoverSize
import com.waka.comic.core.image.ImageUrlBuilder
import com.waka.comic.feature.detail.domain.model.MangaDetail
import com.waka.comic.feature.detail.domain.repository.DetailRepository
import com.waka.comic.feature.detail.presentation.model.MangaDetailUi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: DetailRepository,
    private val images: ImageUrlBuilder,
) : ViewModel() {

    private val mangaId: String = checkNotNull(savedStateHandle["mangaId"])

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    init {
        retryManga()
        retryStats()
        retryChapters()
    }

    fun retryManga() {
        viewModelScope.launch {
            _uiState.update { it.copy(mangaState = UiState.Loading) }
            val state = repository.getManga(mangaId).toUiState { it.toUi() }
            _uiState.update { it.copy(mangaState = state) }
        }
    }

    fun retryStats() {
        viewModelScope.launch {
            _uiState.update { it.copy(statsState = UiState.Loading) }
            val state = repository.getStats(mangaId).toUiState { it }
            _uiState.update { it.copy(statsState = state) }
        }
    }

    fun retryChapters() {
        viewModelScope.launch {
            _uiState.update { it.copy(chaptersState = UiState.Loading) }
            val state = repository.getChapterCount(mangaId).toUiState { it }
            _uiState.update { it.copy(chaptersState = state) }
        }
    }

    private fun MangaDetail.toUi() = MangaDetailUi(
        id = id,
        title = title,
        description = description,
        status = status,
        tags = tags.map { it.name },
        authors = authors,
        coverUrl = images.cover(cover, CoverSize.Medium),
        lastChapter = lastChapter,
    )
}

private inline fun <T, R> Resource<T>.toUiState(transform: (T) -> R): UiState<R> = when (this) {
    is Resource.Success -> UiState.Content(transform(data))
    is Resource.Error -> UiState.Error(error)
}