package com.waka.comic.feature.search.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.waka.comic.R
import com.waka.comic.core.common.UiState
import com.waka.comic.core.common.asMessage
import com.waka.comic.core.designsystem.component.CoverImage
import com.waka.comic.core.designsystem.component.ErrorBlock
import com.waka.comic.core.designsystem.theme.WakaHomeAccent
import com.waka.comic.core.designsystem.theme.WakaHomePanel
import com.waka.comic.core.designsystem.theme.WakaTextHint
import com.waka.comic.core.designsystem.theme.WakaTheme
import com.waka.comic.feature.detail.presentation.toDisplayText
import com.waka.comic.feature.search.domain.model.SearchHistoryItem
import com.waka.comic.feature.search.presentation.SearchDiscover
import com.waka.comic.feature.search.presentation.SearchItemUi
import java.text.NumberFormat
import java.util.Locale

private val PanelShape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
private val TopCardWidth = 120.dp

/**
 * Search khi chưa gõ (theo ảnh UI): một khung bo góc trên chứa "Lịch sử tìm kiếm" (nếu có), "TOP truyện tìm kiếm"
 * (carousel có huy hiệu thứ hạng) và "Nên đọc" (danh sách có thông tin chi tiết).
 * // [CẦN CHỐT] "Nhà cung cấp" trong ảnh không có API tương ứng → bỏ; nút mic ở ô tìm kiếm cũng bỏ (chưa có tìm bằng giọng nói).
 */
@Composable
fun SearchIdleContent(
    history: List<SearchHistoryItem>,
    discover: UiState<SearchDiscover>,
    onHistoryChipClick: (String) -> Unit,
    onClearHistory: () -> Unit,
    onRetryDiscover: () -> Unit,
    onMangaClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .clip(PanelShape)
            .background(WakaHomePanel),
        contentPadding = PaddingValues(
            bottom = 16.dp + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
        )
    ) {
        if (history.isNotEmpty()) {
            item(key = "history") {
                SearchHistorySection(
                    history = history,
                    onChipClick = onHistoryChipClick,
                    onClearClick = onClearHistory,
                )
            }
        }
        when (discover) {
            is UiState.Loading -> item("loading") {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        Modifier.size(24.dp),
                        color = WakaHomeAccent,
                        strokeWidth = 2.dp,
                    )
                }
            }

            is UiState.Error -> item(key = "error") {
                ErrorBlock(message = discover.error.asMessage(), onRetry = onRetryDiscover)
            }

            is UiState.Content -> {
                if (discover.data.top.isNotEmpty()) {
                    item(key = "top_title") { SectionTitle(stringResource(R.string.search_top_title)) }
                    item(key = "top_row") {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            items(
                                discover.data.top.size,
                                key = { discover.data.top[it].item.id }) { index ->
                                val ui = discover.data.top[index]
                                TopCard(
                                    rank = index + 1,
                                    ui = ui,
                                    onClick = { onMangaClick(ui.item.id) },
                                )
                            }
                        }
                    }
                }
                if (discover.data.recommended.isNotEmpty()) {
                    item(key = "rec_title") { SectionTitle(stringResource(R.string.search_recommended_title)) }
                    items(discover.data.recommended, key = { "rec_" + it.item.id }) { ui ->
                        RecommendedRow(ui = ui, onClick = { onMangaClick(ui.item.id) })
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 12.dp)
    )
}

@Composable
fun TopCard(rank: Int, ui: SearchItemUi, onClick: () -> Unit) {
    Box(
        Modifier
            .width(TopCardWidth)
            .clickable(onClick = onClick)
    ) {
        CoverImage(
            url = ui.coverUrl,
            contentDescription = ui.item.title,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f)
                .clip(RoundedCornerShape(8.dp)),
        )
        Box(
            Modifier
                .padding(6.dp)
                .size(24.dp)
                .clip(CircleShape)
                .background(WakaHomeAccent),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = rank.toString(),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.background,
            )
        }
    }
}

@Composable
fun RecommendedRow(ui: SearchItemUi, onClick: () -> Unit) {
    val item = ui.item
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        CoverImage(
            url = ui.coverUrl,
            contentDescription = item.title,
            modifier = Modifier
                .width(100.dp)
                .aspectRatio(2f / 3f)
                .clip(RoundedCornerShape(8.dp)),
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            item.authors.joinToString(", ") { it.name }.ifBlank { null }?.let {
                LabeledLine(stringResource(R.string.search_label_author), it, highlight = true)
            }
            item.tags.take(MAX_TAGS).joinToString(", ") { it.name }.ifBlank { null }?.let {
                LabeledLine(stringResource(R.string.search_label_genre), it, highlight = true)
            }
            item.status?.let {
                LabeledLine(
                    stringResource(R.string.search_label_status),
                    it.toDisplayText(),
                    highlight = false,
                )
            }
            item.follows?.let {
                LabeledLine(
                    stringResource(R.string.search_label_follows),
                    NumberFormat.getIntegerInstance(Locale("vi", "VN")).format(it),
                    highlight = false,
                )
            }
        }
    }
}

/** "Nhãn: giá trị" — nhãn xám, giá trị màu nhấn (tác giả/thể loại) hoặc xám nhạt (tình trạng/lượt theo dõi), theo ảnh UI. */
@Composable
private fun LabeledLine(label: String, value: String, highlight: Boolean) {
    val valueColor = if (highlight) WakaHomeAccent else MaterialTheme.colorScheme.onSurfaceVariant
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(color = WakaTextHint)) { append("$label: ") }
            withStyle(SpanStyle(color = valueColor)) { append(value) }
        },
        style = MaterialTheme.typography.bodySmall,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
    )
}

private const val MAX_TAGS = 3

// ---------------------------------------------------------------------------------------------------------------
// Preview
// ---------------------------------------------------------------------------------------------------------------

private fun sampleDiscover(): SearchDiscover {
    val items = com.waka.comic.core.designsystem.preview.PreviewData.mangas(6).map { SearchItemUi(item = it, coverUrl = null) }
    return SearchDiscover(top = items.take(3), recommended = items.drop(3))
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun SearchIdleContentPreview() {
    WakaTheme {
        SearchIdleContent(
            history = listOf(
                SearchHistoryItem(keyword = "One Piece", createdAt = 1L),
                SearchHistoryItem(keyword = "Naruto", createdAt = 2L),
                SearchHistoryItem(keyword = "Solo Leveling", createdAt = 3L),
            ),
            discover = UiState.Content(sampleDiscover()),
            onHistoryChipClick = {},
            onClearHistory = {},
            onRetryDiscover = {},
            onMangaClick = {},
        )
    }
}

