package com.waka.comic.feature.detail.presentation.components

import androidx.compose.foundation.background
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.waka.comic.R
import com.waka.comic.core.designsystem.theme.WakaHomeBackground
import com.waka.comic.core.designsystem.theme.WakaTheme

private const val CollapsedMaxLines = 4

/** "Nội dung truyện": thu gọn 4 dòng (D8); mũi tên chỉ hiện khi mô tả thực sự dài hơn 4 dòng. Rỗng thì ẩn cả khối (D15). */
@Composable
fun ExpandableDescription(description: String?, modifier: Modifier = Modifier) {
    if (description.isNullOrBlank()) return
    var expanded by rememberSaveable(description) { mutableStateOf(false) }
    var overflows by remember(description) { mutableStateOf(false) }

    Column(modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.detail_description_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Justify,
            maxLines = if (expanded) Int.MAX_VALUE else CollapsedMaxLines,
            overflow = TextOverflow.Ellipsis,
            onTextLayout = { if (!expanded) overflows = it.hasVisualOverflow },
            modifier = Modifier.padding(top = 12.dp),
        )
        if (overflows || expanded) {
            IconButton(
                onClick = { expanded = !expanded },
                modifier = Modifier.align(Alignment.CenterHorizontally),
            ) {
                Icon(
                    imageVector = if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                    contentDescription = stringResource(
                        if (expanded) R.string.detail_collapse_cd else R.string.detail_expand_cd,
                    ),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Preview
@Composable
fun ExpandableDescriptionPreview() {
    WakaTheme {
        ExpandableDescription(
            description = "Gol D. Roger was known as the 'Pirate King', the strongest and most infamous being to have " +
                    "sailed the Grand Line...Gol D. Roger was known as the 'Pirate King', the strongest and most infamous being " +
                    "to have sailed the Grand Line...Gol D. Roger was known as the 'Pirate King', the strongest and most infamous" +
                    " being to have sailed the Grand Line...",
            modifier = Modifier.background(WakaHomeBackground),
        )
    }
}