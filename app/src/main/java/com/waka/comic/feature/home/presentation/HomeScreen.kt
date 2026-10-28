package com.waka.comic.feature.home.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.pullToRefresh
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.waka.comic.R
import com.waka.comic.core.common.AppError
import com.waka.comic.core.common.UiState
import com.waka.comic.core.designsystem.component.AsyncContent
import com.waka.comic.core.designsystem.glass.GlassState
import com.waka.comic.core.designsystem.glass.glassBackdrop
import com.waka.comic.core.designsystem.glass.glassSource
import com.waka.comic.core.designsystem.glass.rememberGlassState
import com.waka.comic.core.designsystem.theme.WakaHomeAccent
import com.waka.comic.core.designsystem.theme.WakaHomeBackground
import com.waka.comic.core.designsystem.theme.WakaTheme
import com.waka.comic.feature.home.presentation.components.BannerCarousel
import com.waka.comic.feature.home.presentation.components.BannerSkeleton
import com.waka.comic.feature.home.presentation.components.BookRefreshIndicator
import com.waka.comic.feature.home.presentation.components.BookRefreshIndicatorSize
import com.waka.comic.feature.home.presentation.components.HomeBackdrop
import com.waka.comic.feature.home.presentation.components.HomeSection
import com.waka.comic.feature.home.presentation.components.MangaCarousel
import com.waka.comic.feature.home.presentation.model.HomeCategory
import com.waka.comic.feature.home.presentation.model.HomeUiState

/** Test tag của màn Trang chủ (UI test). */
const val HOME_SCREEN_TAG = "home_screen"

/** Chiều cao thanh trên cùng (neo cố định, danh sách cuộn lướt dưới thanh). */
private val TopBarHeight = 56.dp

/** Quãng kéo (dp) để đạt ngưỡng làm mới; cũng là độ trượt xuống của nội dung khi đang tải. */
private val PullThreshold = 80.dp

/** Cho kéo quá ngưỡng tối đa tới mức này (bội của ngưỡng) để có cảm giác đàn hồi. */
private const val MaxPullFraction = 1.4f

/** Quãng cuộn (dp) để hiệu ứng kính đạt đầy đủ. */
private val GlassFullScrollDp = 96.dp

/**
 * Màn Trang chủ: thanh trên cùng neo cố định, banner, rồi các carousel. Không chứa `Scaffold`/BottomBar
 * (do `MainShell` lo) và không tự điều hướng, mọi tương tác đi qua callback. Mỗi khối có Loading/Error riêng;
 * khối rỗng bị ẩn. Kéo-để-làm-mới kiểu Facebook: nội dung trượt xuống, icon sách hiện trong khoảng trống, đang tải thì hiện skeleton. Khi cuộn xuống, nền thanh trên chuyển dần từ trong suốt sang kính mờ (xem `core/designsystem/glass`).
 * Toggle "Thiếu nhi / Khác" và khối "Truyện kiểu mới" cố ý không có (thiếu API / chưa chốt).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onMangaClick: (String) -> Unit,
    onShowAll: (HomeCategory) -> Unit,
    onSearch: () -> Unit,
    onRefresh: () -> Unit,
    onRetryBanner: () -> Unit,
    onRetry: (HomeCategory) -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val glassState = rememberGlassState()
    val fullScrollPx = with(LocalDensity.current) { GlassFullScrollDp.toPx() }
    // Đọc ở giai đoạn vẽ (qua lambda) nên cuộn không gây recompose cả màn.
    val glassProgress = remember(listState, fullScrollPx) {
        derivedStateOf {
            if (listState.firstVisibleItemIndex > 0) 1f
            else (listState.firstVisibleItemScrollOffset / fullScrollPx).coerceIn(0f, 1f)
        }
    }
    val pullState = rememberPullToRefreshState()
    val density = LocalDensity.current
    val thresholdPx = with(density) { PullThreshold.toPx() }
    // Status bar: HomeScreen tự chừa (MainShell không chừa) để nền/backdrop tràn lên dưới status bar.
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val topBarPx = with(density) { (TopBarHeight + statusBarTop).toPx() }
    val indicatorPx = with(density) { BookRefreshIndicatorSize.toPx() }
    // Độ trượt xuống của nội dung = quãng kéo (giữ nguyên ở ngưỡng khi đang tải), cho phép kéo quá một chút.
    val pullOffsetPx = { pullState.distanceFraction.coerceIn(0f, MaxPullFraction) * thresholdPx }

    // Đang làm mới: mọi khối hiện khung xương (skeleton) thay cho nội dung cũ.
    val shown = if (uiState.isRefreshing) {
        uiState.copy(
            banner = UiState.Loading,
            latest = UiState.Loading,
            completed = UiState.Loading,
            recommended = UiState.Loading,
            recent = UiState.Loading,
        )
    } else {
        uiState
    }

    var bannerPage by remember { mutableIntStateOf(0) }
    val backdropUrl = (shown.banner as? UiState.Content)?.data?.getOrNull(bannerPage)?.coverUrl

    Box(
        modifier
            .fillMaxSize()
            .testTag(HOME_SCREEN_TAG)
    ) {
        // Vùng nội dung phía dưới thanh: nền + gradient + danh sách. Được ghi lại để làm mờ dưới thanh kính.
        Box(
            Modifier
                .fillMaxSize()
                .glassSource(glassState) // đứng trước background để bản ghi gồm cả nền đen
                .background(WakaHomeBackground)
                .pullToRefresh(
                    isRefreshing = uiState.isRefreshing,
                    state = pullState,
                    threshold = PullThreshold,
                    onRefresh = onRefresh,
                ),
        ) {
            // Nền đỉnh: ảnh banner hiện tại + đen 50% + tan về đen (xem HomeBackdrop).
            HomeBackdrop(imageUrl = backdropUrl)
            // Chỉ báo nằm giữa khoảng trống giữa thanh trên và nội dung đang trượt xuống (kiểu Facebook).
            BookRefreshIndicator(
                fraction = { pullState.distanceFraction },
                isRefreshing = uiState.isRefreshing,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .graphicsLayer {
                        translationY = topBarPx + (pullOffsetPx() - indicatorPx) / 2f
                    },
            )
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { translationY = pullOffsetPx() },
                // Chừa chỗ cho thanh nổi; nội dung vẫn cuộn lướt dưới thanh.
                contentPadding = PaddingValues(top = TopBarHeight + statusBarTop, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Khối đã tải xong mà rỗng → không thêm item (tránh để lại khoảng cách thừa).
                if (!shown.banner.isEmptyContent()) item(key = "banner") {
                    AsyncContent(
                        state = shown.banner,
                        onRetry = onRetryBanner,
                        loading = { BannerSkeleton() },
                        content = { banners ->
                            BannerCarousel(
                                banners = banners,
                                onBannerClick = onMangaClick,
                                onPageChange = { bannerPage = it },
                            )
                        },
                    )
                }

                if (!shown.latest.isEmptyContent()) item(key = "latest") {
                    HomeSection(
                        state = shown.latest,
                        title = stringResource(R.string.home_section_latest),
                        onShowAll = { onShowAll(HomeCategory.LATEST) },
                        onRetry = { onRetry(HomeCategory.LATEST) },
                    ) { MangaCarousel(it, onMangaClick) }
                }
                if (!shown.completed.isEmptyContent()) item(key = "completed") {
                    HomeSection(
                        state = shown.completed,
                        title = stringResource(R.string.home_section_completed),
                        onShowAll = { onShowAll(HomeCategory.COMPLETED) },
                        onRetry = { onRetry(HomeCategory.COMPLETED) },
                    ) { MangaCarousel(it, onMangaClick) }
                }
                if (!shown.recommended.isEmptyContent()) item(key = "recommended") {
                    HomeSection(
                        state = shown.recommended,
                        title = stringResource(R.string.home_section_recommended),
                        onShowAll = { onShowAll(HomeCategory.RECOMMENDED) },
                        onRetry = { onRetry(HomeCategory.RECOMMENDED) },
                    ) { MangaCarousel(it, onMangaClick) }
                }
                if (uiState.showRecent && !shown.recent.isEmptyContent()) {
                    item(key = "recent") {
                        HomeSection(
                            state = shown.recent,
                            title = stringResource(R.string.home_section_recent),
                            onShowAll = null,
                            onRetry = { onRetry(HomeCategory.RECENT) },
                        ) { MangaCarousel(it, onMangaClick) }
                    }
                }
            }
        }

        // Thanh trên cùng: vẽ sau vùng nội dung, neo ở y = 0, nền kính hiện dần theo mức cuộn.
        HomeTopBar(
            onSearch = onSearch,
            glassState = glassState,
            glassProgress = { glassProgress.value },
            modifier = Modifier.align(Alignment.TopCenter),
        )
    }
}

/**
 * Thanh trên cùng neo cố định: chữ WAKA ở trái, icon tìm kiếm ở phải.
 * [CẦN CHỐT: chưa có file logo, tạm dùng chữ; ảnh UI có mũi tên back nhưng Home là tab gốc nên bỏ.]
 */
@Composable
private fun HomeTopBar(
    onSearch: () -> Unit,
    glassState: GlassState,
    glassProgress: () -> Float,
    modifier: Modifier = Modifier,
) {
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(TopBarHeight + statusBarTop)
            .glassBackdrop(glassState, glassProgress, tint = WakaHomeBackground.copy(alpha = 0.45f))
            .padding(top = statusBarTop, start = 16.dp, end = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.login_logo),
            color = WakaHomeAccent,
            fontSize = 24.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.sp,
        )
        IconButton(onClick = onSearch) {
            Icon(Icons.Filled.Search, contentDescription = stringResource(R.string.home_search_cd))
        }
    }
}

private fun UiState<List<*>>.isEmptyContent(): Boolean = this is UiState.Content && data.isEmpty()

@Preview(showBackground = true, backgroundColor = 0xFF000000, heightDp = 1100)
@Composable
private fun HomeScreenContentPreview() {
    WakaTheme {
        HomeScreen(HomeSampleData.content(), {}, {}, {}, {}, {}, {})
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000, heightDp = 900)
@Composable
private fun HomeScreenLoadingPreview() {
    WakaTheme { HomeScreen(HomeUiState(), {}, {}, {}, {}, {}, {}) }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000, heightDp = 900)
@Composable
private fun HomeScreenMixedPreview() {
    WakaTheme {
        HomeScreen(
            HomeSampleData.content(showRecent = false).copy(
                banner = UiState.Content(emptyList()),
                latest = UiState.Error(AppError.Network),
                completed = UiState.Content(emptyList()),
            ),
            {}, {}, {}, {}, {}, {},
        )
    }
}
