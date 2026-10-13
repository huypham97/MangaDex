package com.waka.comic.feature.detail.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.waka.comic.R
import com.waka.comic.core.model.MangaStatus

@Composable
fun MangaStatus.toDisplayText(): String = when (this) {
    MangaStatus.ONGOING -> stringResource(R.string.manga_status_ongoing)
    MangaStatus.COMPLETED -> stringResource(R.string.manga_status_completed)
    MangaStatus.HIATUS -> stringResource(R.string.manga_status_hiatus)
    MangaStatus.CANCELLED -> stringResource(R.string.manga_status_cancelled)
}