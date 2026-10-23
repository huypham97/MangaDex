package com.waka.comic.feature.detail.presentation.components

import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.waka.comic.R
import com.waka.comic.core.designsystem.component.ExpandableText
import com.waka.comic.core.designsystem.theme.WakaHomeBackground
import com.waka.comic.core.designsystem.theme.WakaTheme

private const val CollapsedMaxLines = 4

/** "Nội dung truyện": thu gọn 4 dòng (D8); mũi tên chỉ hiện khi mô tả thực sự dài hơn 4 dòng. Rỗng thì ẩn cả khối (D15). */
@Composable
fun ExpandableDescription(description: String?, modifier: Modifier = Modifier) {
    ExpandableText(
        text = description,
        modifier = modifier,
        title = stringResource(R.string.detail_description_title),
        collapsedMaxLines = CollapsedMaxLines,
    )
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