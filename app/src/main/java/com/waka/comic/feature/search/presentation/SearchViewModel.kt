package com.waka.comic.feature.search.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.map
import com.waka.comic.core.common.Resource
import com.waka.comic.core.common.UiState
import com.waka.comic.core.image.CoverSize
import com.waka.comic.core.image.ImageUrlBuilder
import com.waka.comic.core.model.MangaListItem
import com.waka.comic.feature.search.domain.model.AuthorItem
import com.waka.comic.feature.search.domain.model.SearchHistoryItem
import com.waka.comic.feature.search.domain.repository.SearchHistoryRepository
import com.waka.comic.feature.search.domain.repository.SearchRepository
import com.waka.comic.feature.search.presentation.SearchViewModel.Companion.MAX_QUERY_LENGTH
import com.waka.comic.feature.search.presentation.SearchViewModel.Companion.SUGGEST_DEBOUNCE_MS
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

/**
 * Tìm kiếm. `query`, `submittedQuery`, `tab` nằm trong `SavedStateHandle` nên sống qua process death (B10-16).
 *
 * - Gợi ý: chuẩn hoá → chờ [SUGGEST_DEBOUNCE_MS] → 1 request; gõ tiếp thì `flatMapLatest` huỷ cả lần chờ lẫn request cũ
 *   (B10-8). Cùng hiệu quả với `debounce(400)` nhưng phát `Loading` ngay khi gõ (khỏi nháy "không có kết quả").
 * - Query rỗng/khoảng trắng → không gọi API (B10-3). 1 ký tự vẫn tìm (B10-4). Tối đa [MAX_QUERY_LENGTH] ký tự (B10-5).
 * - Kết quả chỉ chạy sau khi submit; tab Tác giả chỉ tải khi mở lần đầu và giữ cache (`cachedIn`).
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val repository: SearchRepository,
    private val historyRepository: SearchHistoryRepository,
    private val images: ImageUrlBuilder,
) : ViewModel() {

    /**
     * Từ khóa đang gõ dở (mặc định là "")
     */
    private val query = savedStateHandle.getStateFlow(KEY_QUERY, "")

    /**
     * Từ khóa thực sự đã nhấn Tìm kiếm (mặc định là null)
     */
    private val submitted = savedStateHandle.getStateFlow<String?>(KEY_SUBMITTED, null)

    /**
     * Tab hiện tại (Manga, Tác giả, Toàn bộ...).
     */
    private val tabName = savedStateHandle.getStateFlow(KEY_TAB, SearchTab.ALL.name)

    /**
     * kích hoạt gọi lại API gợi ý nếu xảy ra lỗi mạng trước đó
     */
    private val retryTick = MutableStateFlow(0)
    private var lastSuggestedQuery: String? = null

    /**
     * Tự động gọi API lấy danh sách gợi ý khi người dùng đang gõ chữ
     */
    private val suggestions: StateFlow<UiState<List<SearchItemUi>>> =
        combine(query.map(::normalize).distinctUntilChanged(), retryTick) { q, _ -> q }
            .flatMapLatest { q ->
                flow {
                    if (q.isEmpty() || submitted.value != null) {
                        emit(UiState.Content(emptyList()))
                        return@flow
                    }
                    emit(UiState.Loading)
                    if (q != lastSuggestedQuery) delay(SUGGEST_DEBOUNCE_MS.milliseconds) // retry cùng từ khoá thì không chờ
                    lastSuggestedQuery = q
                    emit(
                        when (val result = repository.suggest(q, SUGGEST_LIMIT)) {
                            is Resource.Success -> UiState.Content(result.data.map { it.toUi() })
                            is Resource.Error -> UiState.Error(result.error)
                        }
                    )
                }
            }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5_000),
                UiState.Content(emptyList()),
            )

    val uiState: StateFlow<SearchUiState> =
        combine(query, submitted, tabName, suggestions) { q, s, t, sg -> buildState(q, s, t, sg) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = buildState(
                    query.value,
                    submitted.value,
                    tabName.value,
                    UiState.Content(emptyList()),
                )
            )

    /** Kết quả truyện. `cachedIn` → xoay màn/Back từ Detail giữ nguyên (H10-8, B10-15). */
    val resultsManga: Flow<PagingData<SearchItemUi>> = submitted
        .flatMapLatest { q -> if (q == null) emptyFlow() else repository.searchManga(q) }
        .map { data -> data.map { it.toUi() } }
        .cachedIn(viewModelScope)

    /**
     * Kết quả tác giả, tải LƯỜI: với mỗi từ khoá đã submit, chỉ bắt đầu khi tab Tác giả được mở lần đầu, rồi giữ cache
     * dù đổi tab qua lại (B10-14, H10-12).
     */
    val resultsAuthors: Flow<PagingData<AuthorItem>> = submitted
        .flatMapLatest { q ->
            if (q == null) emptyFlow()
            else tabName
                .filter { it == SearchTab.AUTHORS.name }
                .take(1)
                .flatMapLatest { repository.searchAuthors(q) }
        }
        .cachedIn(viewModelScope)

    private val discoverTick = MutableStateFlow(0)

    /**
     * Khối "TOP truyện tìm kiếm" + "Nên đọc" ở trạng thái Idle (API public). Chỉ tải khi màn đang hiển thị; hai request
     * chạy song song. Cả hai lỗi → Error (có nút thử lại), một lỗi → phần còn lại vẫn hiện.
     */
    val discover: StateFlow<UiState<SearchDiscover>> = discoverTick
        .flatMapLatest {
            flow {
                emit(UiState.Loading)
                val (top, recommended) = coroutineScope {
                    val t = async { repository.getTopManga(DISCOVER_LIMIT) }
                    val r = async { repository.getRecommendedManga(DISCOVER_LIMIT) }
                    t.await() to r.await()
                }
                emit(
                    if (top is Resource.Error && recommended is Resource.Error) {
                        UiState.Error(top.error)
                    } else {
                        UiState.Content(
                            SearchDiscover(
                                top = (top as? Resource.Success)?.data.orEmpty().map { it.toUi() },
                                recommended = (recommended as? Resource.Success)?.data.orEmpty()
                                    .map { it.toUi() },
                            )
                        )
                    }
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    fun retryDiscover() {
        discoverTick.value += 1
    }

    /** Lịch sử tìm kiếm (Room, mới nhất trước). Chỉ hiển thị ở trạng thái Idle. */
    val history: StateFlow<List<SearchHistoryItem>> = historyRepository.observeHistory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /**
     * Thay thế ký tự xuống dòng \r, \n thành khoảng trắng.
     * Nếu người dùng gõ nội dung khác hoàn toàn với từ khóa đã submit trước đó,
     * hệ thống sẽ đặt submitted = null để ẩn kết quả cũ đi và quay lại chế độ hiển thị Gợi ý.
     */
    fun onQueryChange(text: String) {
        val clean = limit(text.replace('\r', ' ').replace('\n', ' '))
        // H10-11: gõ khác từ khoá đã submit → về Suggesting, kết quả cũ không còn hiển thị.
        if (submitted.value != null && normalize(clean) != submitted.value) {
            savedStateHandle[KEY_SUBMITTED] = null
        }
        savedStateHandle[KEY_QUERY] = clean
    }

    /** Enter/nút tìm: bỏ qua debounce. Rỗng thì bỏ qua (B10-3). */
    fun onSubmit() {
        val q = normalize(query.value)
        if (q.isEmpty()) return
        // Nếu chuỗi hợp lệ, gán giá trị vào savedStateHandle cho cả KEY_QUERY và KEY_SUBMITTED để kích hoạt tải kết quả chính thức
        savedStateHandle[KEY_QUERY] = q
        savedStateHandle[KEY_SUBMITTED] = q
        saveHistory(q)
    }

    /** Chạm chip lịch sử: điền từ khoá và tìm ngay (đồng thời đưa lên đầu lịch sử). */
    fun onHistoryClick(keyword: String) {
        savedStateHandle[KEY_QUERY] = normalize(keyword)
        onSubmit()
    }

    fun onClearHistory() {
        viewModelScope.launch { runRoom { historyRepository.clearHistory() } }
    }

    private fun saveHistory(keyword: String) {
        viewModelScope.launch { runRoom { historyRepository.addKeyword(keyword) } }
    }

    /** Lỗi ghi/xoá Room không được làm sập app (lịch sử chỉ là tiện ích). */
    private inline fun runRoom(block: () -> Unit) {
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // TODO: logging
        }
    }

    /** Nút X (H10-9). */
    fun onClear() {
        // Đưa query về rỗng và xóa trạng thái submitted. Giao diện quay lại trạng thái trống ban đầu.
        savedStateHandle[KEY_SUBMITTED] = null
        savedStateHandle[KEY_QUERY] = ""
    }

    /**
     * Cập nhật tên tab hiện tại vào savedStateHandle
     */
    fun onTabSelected(tab: SearchTab) {
        savedStateHandle[KEY_TAB] = tab.name
    }

    /** Tăng retryTick để ép buộc luồng gợi ý chạy lại. **/
    fun retrySuggestions() {
        retryTick.value += 1
    }

    private fun buildState(
        q: String,
        s: String?,
        t: String,
        sg: UiState<List<SearchItemUi>>,
    ): SearchUiState {
        val mode = when {
            s != null -> SearchMode.Results
            normalize(q).isEmpty() -> SearchMode.Idle
            else -> SearchMode.Suggesting
        }
        return SearchUiState(
            query = q,
            mode = mode,
            tab = SearchTab.entries.firstOrNull { it.name == t } ?: SearchTab.ALL,
            suggestions = sg,
        )
    }

    private fun MangaListItem.toUi() =
        SearchItemUi(this, images.cover(cover, CoverSize.Medium))

    /** Loại bỏ khoảng trắng thừa ở hai đầu và gộp nhiều khoảng trắng liên tiếp ở giữa thành một khoảng trắng duy nhất nhờ Regex \\s+. **/
    private fun normalize(text: String) = limit(text.replace(WHITESPACE, " ").trim()).trim()

    /** Cắt ở [MAX_QUERY_LENGTH], không để lại nửa cặp surrogate (emoji, B10-6). */
    private fun limit(text: String): String {
        if (text.length <= MAX_QUERY_LENGTH) return text
        val cut = text.substring(0, MAX_QUERY_LENGTH)
        return if (cut.last().isHighSurrogate()) cut.dropLast(1) else cut
    }

    private companion object {
        const val KEY_QUERY = "searchQuery"
        const val KEY_SUBMITTED = "searchSubmitted"
        const val KEY_TAB = "searchTab"
        const val SUGGEST_DEBOUNCE_MS = 400L
        const val SUGGEST_LIMIT = 10
        const val DISCOVER_LIMIT = 10
        const val MAX_QUERY_LENGTH = 100
        val WHITESPACE = Regex("\\s+")
    }
}