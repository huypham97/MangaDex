package com.waka.comic.core.designsystem.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.waka.comic.R
import com.waka.comic.core.designsystem.theme.WakaTheme

const val ExpandableTextTag = "expandable_text"
const val ExpandableTextToggleTag = "expandable_text_toggle"

/**
 * Văn bản thu gọn [collapsedMaxLines] dòng; mũi tên CHỈ hiện khi văn bản thật sự dài hơn số dòng đó. Rỗng/null thì ẩn cả khối.
 * Trạng thái mở rộng lưu theo [text] (`rememberSaveable`). [title] tuỳ chọn (vd. "Nội dung truyện").
 */
@Composable
fun ExpandableText(
    text: String?,
    modifier: Modifier = Modifier,
    title: String? = null,
    collapsedMaxLines: Int = 4,
    expandCd: String = stringResource(R.string.detail_expand_cd),
    collapseCd: String = stringResource(R.string.detail_collapse_cd),
) {
    if (text.isNullOrBlank()) return
    var expanded by rememberSaveable(text) { mutableStateOf(false) }
    var overflows by remember(text) { mutableStateOf(false) }

    Column(modifier
        .fillMaxWidth()
        .testTag(ExpandableTextTag)) {
        if (title != null) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Justify,
            maxLines = if (expanded) Int.MAX_VALUE else collapsedMaxLines,
            overflow = TextOverflow.Ellipsis,
            onTextLayout = { if (!expanded) overflows = it.hasVisualOverflow },
            modifier = Modifier.padding(top = if (title != null) 12.dp else 0.dp),
        )
        if (overflows || expanded) {
            IconButton(
                onClick = { expanded = !expanded },
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .testTag(ExpandableTextToggleTag),
            ) {
                Icon(
                    imageVector = if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                    contentDescription = if (expanded) collapseCd else expandCd,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000, heightDp = 200)
@Composable
private fun ExpandableTextCollapsedPreview() {
    WakaTheme {
        ExpandableText(
            text = "Đoạn mô tả dài để kiểm tra trạng thái thu gọn. ".repeat(12),
            modifier = Modifier.padding(16.dp),
            title = "Mô tả",
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000, heightDp = 200)
@Composable
private fun ExpandableTextShortPreview() {
    WakaTheme {
        ExpandableText(
            text = "Mô tả ngắn.",
            modifier = Modifier.padding(16.dp),
            title = "Mô tả"
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000, heightDp = 200)
@Composable
private fun ExpandableTextEmptyPreview() {
    WakaTheme { ExpandableText(text = null, modifier = Modifier.padding(16.dp), title = "Mô tả") }
}
