package com.waka.comic.feature.author.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemKey
import com.waka.comic.R
import com.waka.comic.core.common.AppError
import com.waka.comic.core.common.UiState
import com.waka.comic.core.common.asMessage
import com.waka.comic.core.designsystem.component.EmptyView
import com.waka.comic.core.designsystem.component.ErrorBlock
import com.waka.comic.core.designsystem.component.ExpandableText
import com.waka.comic.core.designsystem.component.FullScreenError
import com.waka.comic.core.designsystem.component.MangaGridCard
import com.waka.comic.core.designsystem.component.skeletonPulse
import com.waka.comic.core.designsystem.preview.previewPagingItems
import com.waka.comic.core.designsystem.preview.sampleMangaListItems
import com.waka.comic.core.designsystem.theme.WakaHomeBackground
import com.waka.comic.core.designsystem.theme.WakaHomeGradientTop
import com.waka.comic.core.designsystem.theme.WakaHomePanel
import com.waka.comic.core.designsystem.theme.WakaTheme
import com.waka.comic.core.network.ErrorMapper
import com.waka.comic.core.paging.PagingFooter
import com.waka.comic.feature.author.domain.model.AuthorProfile
import com.waka.comic.feature.author.presentation.components.AuthorHeader
import com.waka.comic.feature.author.presentation.components.AuthorHeaderError
import com.waka.comic.feature.author.presentation.components.AuthorHeaderSkeleton
import com.waka.comic.feature.author.presentation.components.CloseButton

const val AuthorWorksTitleTag = "author_works_title"
private val GridPadding = 16.dp
private val PanelShape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
private val BackdropHeight = 240.dp
private const val BIO_MAX_LINES = 5

/**
 * Màn Tác giả (stateless). // Q29 (đã chốt): theme chính, cùng cấu trúc `BrowseScreen`: nền [WakaHomeBackground], gradient
 * [WakaHomeGradientTop] → nền ở đầu màn phía sau header, thân (bio + lưới) trong panel [WakaHomePanel] bo góc trên.
 *
 * Hồ sơ và tác phẩm độc lập: lỗi hồ sơ chỉ hiện ở vùng header, lưới vẫn hiển thị (B17-3u); lỗi tác phẩm chỉ ở vùng lưới (B17-4u).
 * Khi `refresh` đang Loading/Error thì KHÔNG vẽ dữ liệu cũ.
 */
@Composable
fun AuthorScreen(
    profile: UiState<AuthorProfile>,
    totalWorks: Int?,
    works: LazyPagingItems<AuthorWorkUi>,
    onClose: () -> Unit,
    onRetryProfile: () -> Unit,
    onMangaClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val gridState = rememberLazyGridState()
    val refresh = works.loadState.refresh
    val profileError = (profile as? UiState.Error)?.error

    // B17-1u: hồ sơ 404/403 và đồng thời cũng không có tác phẩm → lỗi toàn màn.
    val notAvailable =
        profileError is AppError.Http && (profileError.code == 404 || profileError.code == 403)
    val showFullError = notAvailable && refresh is LoadState.NotLoading && works.itemCount == 0

    Box(
        modifier
            .fillMaxSize()
            .background(WakaHomeBackground)
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(BackdropHeight)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            WakaHomeGradientTop,
                            WakaHomeBackground,
                        ),
                    ),
                ),
        )
        if (showFullError) {
            Column(
                Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
            ) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                    CloseButton(onClose)
                }
                FullScreenError(message = profileMessage(profileError), onRetry = onRetryProfile)
            }
        } else {
            Column(
                Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
            ) {
                when (profile) {
                    is UiState.Loading -> AuthorHeaderSkeleton(onClose)
                    is UiState.Error -> AuthorHeaderError(
                        profileMessage(profile.error),
                        onRetryProfile,
                        onClose,
                    )

                    is UiState.Content -> AuthorHeader(profile.data, onClose)
                }
                Column(
                    Modifier
                        .fillMaxSize()
                        .weight(1f)
                        .clip(PanelShape)
                        .background(WakaHomePanel),
                ) {
                    WorksGrid(
                        profile = profile,
                        totalWorks = totalWorks,
                        works = works,
                        gridState = gridState,
                        onMangaClick = onMangaClick,
                    )
                }
            }
        }
    }
}

@Composable
private fun profileMessage(error: AppError?): String =
    // 404 không kèm message server → chuỗi riêng; còn lại theo `asMessage()` (429 → error_rate_limited).
    if (error is AppError.Http && error.code == 404 && error.errors.isEmpty()) {
        stringResource(R.string.author_not_found)
    } else {
        error?.asMessage().orEmpty()
    }

@Composable
private fun WorksGrid(
    profile: UiState<AuthorProfile>,
    totalWorks: Int?,
    works: LazyPagingItems<AuthorWorkUi>,
    gridState: LazyGridState,
    onMangaClick: (String) -> Unit,
) {
    val refresh = works.loadState.refresh
    val bio = (profile as? UiState.Content)?.data?.biography
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        state = gridState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = GridPadding,
            end = GridPadding,
            top = GridPadding,
            bottom = GridPadding + WindowInsets.navigationBars.asPaddingValues()
                .calculateBottomPadding(),
        ),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(GridPadding),
    ) {
        if (!bio.isNullOrBlank()) {
            item(key = "bio", span = { GridItemSpan(maxLineSpan) }) {
                ExpandableText(text = bio, collapsedMaxLines = BIO_MAX_LINES)
            }
        }
        item(key = "works_title", span = { GridItemSpan(maxLineSpan) }) {
            Text(
                text = if (totalWorks != null) {
                    stringResource(R.string.author_works_title, totalWorks)
                } else {
                    stringResource(R.string.author_works_title_no_count)
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.testTag(AuthorWorksTitleTag),
            )
        }
        when {
            refresh is LoadState.Loading -> items(6, key = { "skeleton_$it" }) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .aspectRatio(2f / 3f)
                        .skeletonPulse()
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                )
            }

            refresh is LoadState.Error -> item(
                key = "works_error",
                span = { GridItemSpan(maxLineSpan) },
            ) {
                ErrorBlock(
                    message = ErrorMapper.map(refresh.error).asMessage(),
                    onRetry = { works.retry() },
                )
            }

            works.itemCount == 0 -> item(
                key = "works_empty",
                span = { GridItemSpan(maxLineSpan) },
            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(240.dp),
                ) {
                    EmptyView(message = stringResource(R.string.author_no_works))
                }
            }

            else -> {
                items(count = works.itemCount, key = works.itemKey { it.item.id }) { index ->
                    works[index]?.let { ui ->
                        MangaGridCard(
                            item = ui.item,
                            coverUrl = ui.coverUrl,
                            onClick = { onMangaClick(ui.item.id) },
                        )
                    }
                }
                item(key = "footer", span = { GridItemSpan(maxLineSpan) }) {
                    PagingFooter(loadState = works.loadState.append, onRetry = { works.retry() })
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000, heightDp = 900)
@Composable
private fun AuthorContentPreview() {
    WakaTheme {
        AuthorScreen(
            profile = UiState.Content(
                AuthorProfile(
                    id = "author-1",
                    name = "Tác giả Mẫu",
                    imageUrl = null,
                    biography = "Tiểu sử tác giả mẫu dùng cho preview.",
                )
            ),
            totalWorks = 8,
            works = previewPagingItems(sampleMangaListItems(8, "Tác phẩm").map {
                AuthorWorkUi(
                    it,
                    null
                )
            }),
            onClose = {},
            onRetryProfile = {},
            onMangaClick = {},
        )
    }
}
