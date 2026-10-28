package com.waka.comic.feature.library.presentation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemKey
import com.waka.comic.R
import com.waka.comic.core.common.AppError
import com.waka.comic.core.common.asMessage
import com.waka.comic.core.designsystem.component.ChipOption
import com.waka.comic.core.designsystem.component.ConfirmDialog
import com.waka.comic.core.designsystem.component.EmptyView
import com.waka.comic.core.designsystem.component.FullScreenError
import com.waka.comic.core.designsystem.component.LabeledPullToRefresh
import com.waka.comic.core.designsystem.component.MangaListRow
import com.waka.comic.core.designsystem.component.ScrollableTabs
import com.waka.comic.core.designsystem.component.skeletonPulse
import com.waka.comic.core.designsystem.preview.previewPagingItems
import com.waka.comic.core.designsystem.preview.sampleLibraryItems
import com.waka.comic.core.designsystem.theme.WakaHomeAccent
import com.waka.comic.core.designsystem.theme.WakaHomeBackground
import com.waka.comic.core.designsystem.theme.WakaHomeGradientTop
import com.waka.comic.core.designsystem.theme.WakaHomePanel
import com.waka.comic.core.designsystem.theme.WakaTheme
import com.waka.comic.core.network.ErrorMapper
import com.waka.comic.core.paging.PagingFooter
import com.waka.comic.feature.library.presentation.components.LibraryHeader
import com.waka.comic.feature.library.presentation.components.LibrarySelectionHeader
import com.waka.comic.feature.library.presentation.components.LibraryTestTags
import com.waka.comic.feature.library.presentation.components.ReadingTab

private val PanelShape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)

/**
 * Tủ truyện (stateless). Loading → skeleton, Error → [FullScreenError], rỗng → [EmptyView].
 * Lỗi phiên (Unauthorized/SessionExpired) KHÔNG hiện Error: vẽ rỗng để `AuthGate` chuyển sang Login Gate (B15-5u).
 * Khi `refresh` đang Loading/Error thì không vẽ dữ liệu cũ của lần tải trước, trừ khi người dùng chủ động kéo làm mới.
 */
@Composable
fun LibraryScreen(
    uiState: LibraryUiState,
    items: LazyPagingItems<LibraryItemUi>,
    reading: ReadingState,
    onTabSelect: (LibraryTab) -> Unit,
    snackbarHostState: SnackbarHostState,
    onMangaClick: (String) -> Unit,
    onEnterSelection: () -> Unit,
    onExitSelection: () -> Unit,
    onToggle: (String) -> Unit,
    onToggleAll: (List<String>) -> Unit,
    onConfirmDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }
    var pulling by remember { mutableStateOf(false) }
    val refresh = items.loadState.refresh
    LaunchedEffect(refresh) { if (refresh !is LoadState.Loading) pulling = false }

    // Back thoát chế độ chọn; đang xóa thì nuốt Back, không hủy lô giữa chừng (B15-27).
    BackHandler(enabled = uiState.selectionActive) { if (!uiState.deleting) onExitSelection() }

    val onFollowing = uiState.tab == LibraryTab.Following
    val readingIds = (reading as? ReadingState.Content)?.items.orEmpty().map { it.mangaId }
    // ID truyện thực tế đã được load về
    val loadedIds = if (onFollowing) items.itemSnapshotList.items.map { it.item.id } else readingIds
    // Có phải tất cả các truyện đang thấy trên màn hình đều đã được người dùng tích chọn hay chưa
    val allSelected = loadedIds.isNotEmpty() && loadedIds.all { it in uiState.selectedIds }
    val sessionError = (refresh as? LoadState.Error)?.error?.let(ErrorMapper::map)
        .let { it is AppError.Unauthorized || it is AppError.SessionExpired }

    Box(
        modifier
            .fillMaxSize()
            .background(WakaHomeBackground)
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(200.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            WakaHomeGradientTop,
                            WakaHomeBackground,
                        )
                    )
                )
        )
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            if (uiState.selectionActive) {
                LibrarySelectionHeader(
                    allSelected = allSelected,
                    selectedCount = uiState.selectedIds.size,
                    deleteEnabled = uiState.selectedIds.isNotEmpty(),
                    enabled = !uiState.deleting,
                    onToggleAll = { onToggleAll(loadedIds) },
                    onDelete = { showDeleteDialog = true },
                    onClose = onExitSelection,
                )
            } else {
                val hasItems = if (onFollowing) items.itemCount > 0 else readingIds.isNotEmpty()
                LibraryHeader(
                    showEdit = hasItems,
                    onEdit = onEnterSelection,
                )
            }
            if (visibleTabs.size > 1) {
                val tabs = listOf(
                    ChipOption(
                        LibraryTab.Reading.name,
                        stringResource(R.string.library_tab_reading)
                    ),
                    ChipOption(
                        LibraryTab.Following.name,
                        stringResource(R.string.library_tab_following)
                    ),
                )
                ScrollableTabs(
                    tabs = tabs,
                    selectedId = uiState.tab.name,
                    equalWidth = true,
                    // Đang chọn/xoá thì khoá chuyển tab (chế độ chọn chỉ thuộc "Đang theo dõi").
                    onSelect = { id ->
                        if (!uiState.selectionActive && !uiState.deleting) {
                            LibraryTab.entries.firstOrNull { it.name == id }?.let(onTabSelect)
                        }
                    },
                )
            }
            if (!onFollowing) {
                ReadingTab(
                    state = reading,
                    selectionActive = uiState.selectionActive,
                    selectedIds = uiState.selectedIds,
                    onItemClick = onMangaClick,
                    onToggle = onToggle,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(PanelShape)
                        .background(WakaHomePanel),
                )
            } else {
                LabeledPullToRefresh(
                    isRefreshing = pulling,
                    onRefresh = {
                        pulling = true
                        items.refresh()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(PanelShape)
                        .background(WakaHomePanel),
                ) {
                    when {
                        sessionError -> Box(Modifier.fillMaxSize())
                        refresh is LoadState.Loading -> SkeletonRows()
                        refresh is LoadState.Error && items.itemCount == 0 -> FullScreenError(
                            message = ErrorMapper.map(refresh.error).asMessage(),
                            onRetry = { items.retry() },
                        )

                        items.itemCount == 0 && refresh is LoadState.NotLoading -> EmptyView(
                            message = stringResource(R.string.library_empty),
                            icon = {
                                Icon(
                                    Icons.AutoMirrored.Filled.LibraryBooks,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(56.dp),
                                )
                            },
                        )

                        else -> LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(vertical = 8.dp),
                        ) {
                            items(
                                count = items.itemCount,
                                key = items.itemKey { it.item.id }) { index ->
                                items[index]?.let { ui ->
                                    val id = ui.item.id
                                    val subtitle =
                                        ui.item.authors.joinToString(", ") { it.name }
                                            .ifBlank { null }
                                    if (uiState.selectionActive) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Checkbox(
                                                checked = id in uiState.selectedIds,
                                                onCheckedChange = { onToggle(id) },
                                                colors = CheckboxDefaults.colors(checkedColor = WakaHomeAccent),
                                                modifier = Modifier.padding(start = 8.dp),
                                            )
                                            MangaListRow(
                                                coverUrl = ui.coverUrl,
                                                title = ui.item.title,
                                                subtitle = subtitle,
                                                onClick = { onToggle(id) },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag(LibraryTestTags.Row),
                                            )
                                        }
                                    } else {
                                        MangaListRow(
                                            coverUrl = ui.coverUrl,
                                            title = ui.item.title,
                                            subtitle = subtitle,
                                            onClick = { onMangaClick(id) },
                                            modifier = Modifier.testTag(LibraryTestTags.Row),
                                        )
                                    }
                                }
                            }
                            item(key = "footer") {
                                PagingFooter(
                                    loadState = items.loadState.append,
                                    onRetry = { items.retry() },
                                )
                            }
                        }
                    }
                }
            }
        }

        SnackbarHost(snackbarHostState, Modifier.align(Alignment.BottomCenter))

        if (uiState.deleting) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {},
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = WakaHomeAccent)
                    Text(
                        stringResource(R.string.library_deleting),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(top = 12.dp),
                    )
                }
            }
        }
    }

    if (showDeleteDialog) {
        ConfirmDialog(
            title = stringResource(R.string.library_delete_title),
            message = stringResource(R.string.library_delete_message),
            confirmLabel = stringResource(R.string.library_delete_confirm),
            dismissLabel = stringResource(R.string.library_delete_cancel),
            onConfirm = {
                showDeleteDialog = false
                onConfirmDelete()
            },
            onDismiss = { showDeleteDialog = false },
        )
    }
}

@Composable
fun SkeletonRows() {
    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        repeat(6) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
            ) {
                Box(
                    Modifier
                        .size(width = 56.dp, height = 80.dp)
                        .skeletonPulse()
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                )
                Column(Modifier.padding(start = 12.dp)) {
                    Box(
                        Modifier
                            .fillMaxWidth(0.6f)
                            .height(16.dp)
                            .skeletonPulse()
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                    )
                    Box(
                        Modifier
                            .padding(top = 8.dp)
                            .fillMaxWidth(0.3f)
                            .height(12.dp)
                            .skeletonPulse()
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000, heightDp = 800)
@Composable
private fun LibraryContentPreview() {
    WakaTheme {
        LibraryScreen(
            uiState = LibraryUiState(),
            items = previewPagingItems(sampleLibraryItems()),
            reading = ReadingState.Content(emptyList()),
            onTabSelect = {},
            snackbarHostState = remember { SnackbarHostState() },
            onMangaClick = {},
            onEnterSelection = {},
            onExitSelection = {},
            onToggle = {},
            onToggleAll = {},
            onConfirmDelete = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000, heightDp = 800)
@Composable
private fun LibrarySelectionMultiplePreview() {
    val items = sampleLibraryItems()
    WakaTheme {
        LibraryScreen(
            uiState = LibraryUiState(
                selectionActive = true,
                selectedIds = items.take(3).map { it.item.id }.toSet(),
            ),
            items = previewPagingItems(items),
            reading = ReadingState.Content(emptyList()),
            onTabSelect = {},
            snackbarHostState = remember { SnackbarHostState() },
            onMangaClick = {},
            onEnterSelection = {},
            onExitSelection = {},
            onToggle = {},
            onToggleAll = {},
            onConfirmDelete = {},
        )
    }
}