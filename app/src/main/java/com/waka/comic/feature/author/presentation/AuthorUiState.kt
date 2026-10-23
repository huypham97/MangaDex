package com.waka.comic.feature.author.presentation

import androidx.compose.runtime.Immutable
import com.waka.comic.core.model.MangaListItem

/** Tác phẩm trong lưới: truyện + URL bìa đã ghép (`ImageUrlBuilder`). */
@Immutable
data class AuthorWorkUi(val item: MangaListItem, val coverUrl: String?)
