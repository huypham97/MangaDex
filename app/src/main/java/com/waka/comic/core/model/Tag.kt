package com.waka.comic.core.model

import androidx.compose.runtime.Immutable

/** Thẻ thể loại của truyện; [name] đã được chọn ngôn ngữ. */
@Immutable
data class Tag(val id: String, val name: String)
