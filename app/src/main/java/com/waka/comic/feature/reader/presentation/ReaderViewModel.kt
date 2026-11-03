package com.waka.comic.feature.reader.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.waka.comic.core.common.Resource
import com.waka.comic.core.common.UiState
import com.waka.comic.core.database.ReadingHistoryDao
import com.waka.comic.core.datastore.ReaderPreferences
import com.waka.comic.core.image.ImageUrlBuilder
import com.waka.comic.core.session.AuthState
import com.waka.comic.core.session.SessionManager
import com.waka.comic.core.session.isSameSession
import com.waka.comic.feature.detail.domain.repository.DetailRepository
import com.waka.comic.feature.reader.domain.model.ChapterPages
import com.waka.comic.feature.reader.domain.repository.ReaderRepository
import com.waka.comic.feature.reader.domain.usecase.GetChapterPagesUseCase
import com.waka.comic.feature.reader.domain.usecase.RecordChapterReadUseCase
import com.waka.comic.feature.reader.domain.usecase.ResolveChapterNavigationUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Clock
import java.util.concurrent.CancellationException
import javax.inject.Inject

/**
 * Tải ba thứ song song, độc lập: ảnh chương (at-home), thông tin chương + Prev/Next/Mục lục, và tên truyện.
 * Không ghi read marker (D10, PBI-23).
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ReaderViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getChapterPages: GetChapterPagesUseCase,
    private val resolveChapterNavigation: ResolveChapterNavigationUseCase,
    private val readerRepository: ReaderRepository,
    private val detailRepository: DetailRepository,
    private val readerPreferences: ReaderPreferences,
    private val recordChapterRead: RecordChapterReadUseCase,
    private val readingHistoryDao: ReadingHistoryDao,
    private val sessionManager: SessionManager,
    private val images: ImageUrlBuilder,
    private val clock: Clock,
) : ViewModel() {

    private val chapterId: String = checkNotNull(savedStateHandle["chapterId"])
    private val mangaId: String = checkNotNull(savedStateHandle["mangaId"])

    private val _uiState = MutableStateFlow(ReaderUiState())
    val uiState: StateFlow<ReaderUiState> = _uiState.asStateFlow()

    /** Lần tải at-home gần nhất, để kiểm tra hết hạn 15 phút (D4). */
    private var lastPages: ChapterPages? = null

    /** Đã ghi nhận chương này chưa: Thử lại/tải lại không gửi trùng. */
    private var readRecorded = false

    /** Chỉ tra/khôi phục vị trí một lần cho mỗi lần mở Reader (Thử lại/tải lại không cuộn lại). */
    private var positionResolved = false

    /** Id chương đã đọc theo API; chỉ tải khi LoggedIn. Lỗi → giữ nguyên phần Room, không báo (D5). */
    private val apiReadIds = MutableStateFlow<Set<String>>(emptySet())

    init {
        loadChapter()
        observeBrightness()
        observeSettings()
        observeReadChapters()
    }

    /**
     * PBI-24 (D3): Mục lục làm mờ chương đã đọc. `readIds = Room ∪ API`: hiện ngay từ Room, API về sau thì gộp thêm.
     * Chưa đăng nhập → rỗng, không query Room, không gọi API (D4).
     */
    private fun observeReadChapters() {
        val roomIds: Flow<Set<String>> = sessionManager.authState
            .map { (it as? AuthState.LoggedIn)?.userId }
            .distinctUntilChanged()
            .flatMapLatest { userId ->
                if (userId == null) {
                    flowOf(emptySet())
                } else {
                    readingHistoryDao.observeReadChapterIds(userId, mangaId).map { it.toSet() }
                }
            }
        viewModelScope.launch {
            combine(sessionManager.authState, roomIds, apiReadIds) { auth, room, api ->
                if (auth is AuthState.LoggedIn) room + api else emptySet()
            }.collect { ids -> _uiState.update { it.copy(readChapterIds = ids) } }
        }
        viewModelScope.launch {
            sessionManager.authState.distinctUntilChanged(::isSameSession).collectLatest { auth ->
                apiReadIds.value = emptySet()
                if (auth is AuthState.LoggedIn) {
                    (readerRepository.getReadChapterIds(mangaId) as? Resource.Success)?.let {
                        apiReadIds.value = it.data.toSet()
                    }
                }
            }
        }
    }

    fun loadChapter() {
        viewModelScope.launch {
            _uiState.update { it.copy(pages = UiState.Loading) }
            coroutineScope {
                launch { loadPages() }
                launch { loadChapterAndNavigation() }
                launch { loadMangaInfo() }
            }
        }
    }

    private suspend fun loadPages() {
        val state = when (val result = getChapterPages(chapterId)) {
            is Resource.Success -> {
                lastPages = result.data
                recordReadIfNeeded(result.data)
                val savedPage = resolveSavedPage(result.data.data.size)
                _uiState.update {
                    it.copy(
                        pages = UiState.Content(result.data.toUi()),
                        restoredPage = savedPage,
                        positionReady = true,
                    )
                }
                return
            }

            is Resource.Error -> UiState.Error(result.error)
        }
        _uiState.update { it.copy(pages = state) }
    }

    private fun recordReadIfNeeded(pages: ChapterPages) {
        if (readRecorded || pages.data.isEmpty()) return
        readRecorded = true
        viewModelScope.launch {
            // Số chương để Tủ truyện hiện "Đang đọc: Chương N". Chưa có thì lấy nhanh; lỗi → null, vẫn ghi lịch sử.
            val number = _uiState.value.chapter?.number
                ?: (readerRepository.getChapter(chapterId) as? Resource.Success)?.data?.number
            recordChapterRead(mangaId, chapterId, number)
        }
    }

    /**
     * Vị trí đọc dở từ Room (chỉ khi LoggedIn, cùng điều kiện ghi lịch sử). Trả index > 0 hợp lệ, ngược lại null.
     * D2: `index >= tổng trang` (chương bị giảm trang) → bỏ qua, mở từ đầu. Lỗi đọc Room → coi như không có.
     * Gọi TRƯỚC khi ghi nhận chương xong cũng không sao: `RecordChapterReadUseCase` giữ nguyên `lastPageIndex`.
     */
    private suspend fun resolveSavedPage(pageCount: Int): Int? {
        if (positionResolved) return null
        positionResolved = true
        val userId = (sessionManager.authState.value as? AuthState.LoggedIn)?.userId ?: return null
        val saved = try {
            readingHistoryDao.getLastPageIndex(userId, chapterId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        } ?: return null
        return saved.takeIf { it in 1 until pageCount }
    }

    /** Màn đã cuộn xong tới [ReaderUiState.restoredPage]: xoá để không cuộn lại khi xoay màn/recompose. */
    fun onRestoreHandled() = _uiState.update { it.copy(restoredPage = null) }

    /**
     * D1: lưu index mục đầu tiên đang thấy khi người dùng back hoặc app dừng (ON_STOP). Chỉ khi LoggedIn và đã tra xong vị
     * trí cũ (tránh ghi 0 đè lên giá trị đã lưu). Chạy với `NonCancellable` để không bị huỷ khi ViewModel bị dọn ngay sau Back.
     */
    fun saveReadingPosition(pageIndex: Int) {
        val state = _uiState.value
        if (!state.positionReady || state.restoredPage != null) return
        val count = (state.pages as? UiState.Content)?.data?.pages?.size ?: return
        val userId = (sessionManager.authState.value as? AuthState.LoggedIn)?.userId ?: return
        val index = pageIndex.coerceIn(0, (count - 1)).coerceAtLeast(0)
        viewModelScope.launch {
            try {
                readingHistoryDao.updateLastPage(userId, chapterId, index)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // TODO: logging
            }
        }
    }

    private suspend fun loadChapterAndNavigation() {
        val chapter = (readerRepository.getChapter(chapterId) as? Resource.Success)?.data
        _uiState.update { it.copy(chapter = chapter) }
        // Không có chương (lỗi mạng) thì language null → lọc mọi ngôn ngữ, vẫn dùng được.
        val navigation = (resolveChapterNavigation(
            chapterId = chapterId,
            mangaId = mangaId,
            language = chapter?.language,
        ) as? Resource.Success)?.data
        _uiState.update { it.copy(navigation = navigation) }
    }

    private suspend fun loadMangaInfo() {
        val manga = (detailRepository.getManga(mangaId) as? Resource.Success)?.data ?: return
        _uiState.update { it.copy(mangaTitle = manga.title, lastChapter = manga.lastChapter) }
    }

    /** Lấy lại at-home mà không đổi sang Loading (giữ vị trí cuộn; key ảnh theo tên file nên danh sách không reset). */
    private fun refreshPagesSilently() {
        viewModelScope.launch {
            val result = getChapterPages(chapterId) as? Resource.Success ?: return@launch
            lastPages = result.data
            _uiState.update { it.copy(pages = UiState.Content(result.data.toUi())) }
        }
    }

    /** Quay lại app sau một lúc: nếu at-home quá 14 phút thì lấy lại trước khi ảnh kế tiếp bị lỗi (D4). */
    fun onResume() {
        if (lastPages?.isExpired(clock.millis()) == true) refreshPagesSilently()
    }

    /** Người dùng bấm Thử lại ở một ảnh (D14): URL cũ hết hạn thì lấy at-home mới, ảnh tự nạp lại bằng URL mới. */
    fun onPageRetry() {
        if (lastPages?.isExpired(clock.millis()) == true) refreshPagesSilently()
    }

    fun retryChapter() = loadChapter()

    private fun ChapterPages.toUi() = ReaderPagesUi(
        pages = data.map { fileName ->
            ReaderPageUi(
                fileName = fileName,
                url = images.chapterPage(baseUrl, hash, fileName),
            )
        },
        fetchedAtMillis = fetchedAtMillis,
    )

    // ---- Controls (D7) ----

    fun onTapScreen() = _uiState.update {
        val visible = !it.isControlsVisible
        it.copy(isControlsVisible = visible, panel = if (visible) it.panel else ReaderPanel.None)
    }

    /** Tự ẩn sau 3 giây, trừ khi đang mở slider độ sáng hoặc Mục lục. */
    fun onAutoHideControls() = _uiState.update {
        if (it.panel == ReaderPanel.None && !it.isDrawerVisible) it.copy(isControlsVisible = false) else it
    }

    fun onToggleBrightnessPanel() = _uiState.update {
        it.copy(panel = if (it.panel == ReaderPanel.Brightness) ReaderPanel.None else ReaderPanel.Brightness)
    }

    fun onOpenDrawer() =
        _uiState.update { it.copy(isDrawerVisible = true, panel = ReaderPanel.None) }

    fun onDismissDrawer() = _uiState.update { it.copy(isDrawerVisible = false) }

    // ---- Brightness (D8) ----

    private fun observeBrightness() {
        viewModelScope.launch {
            readerPreferences.brightness.collect { saved ->
                if (saved != null) _uiState.update { it.copy(brightness = saved) }
            }
        }
    }

    /** Kéo slider: cập nhật ngay trên màn hình; lưu bền khi thả tay ([onBrightnessChangeFinished]). */
    fun onBrightnessChange(value: Float) = _uiState.update {
        it.copy(
            brightness = value.coerceIn(
                ReaderPreferences.MIN_BRIGHTNESS,
                1f,
            )
        )
    }

    fun onBrightnessChangeFinished() {
        val value = _uiState.value.brightness ?: return
        viewModelScope.launch { readerPreferences.setBrightness(value) }
    }

    // ---- Settings Reader (Datastore) ----

    private fun observeSettings() {
        viewModelScope.launch {
            readerPreferences.readerMode.collect { name ->
                val mode = ReaderMode.entries.firstOrNull { it.name == name } ?: ReaderMode.VERTICAL
                _uiState.update { it.copy(readerMode = mode) }
            }
        }
        viewModelScope.launch {
            readerPreferences.background.collect { name ->
                val bg = ReaderBackground.entries.firstOrNull { it.name == name }
                    ?: ReaderBackground.BLACK
                _uiState.update { it.copy(background = bg) }
            }
        }
        viewModelScope.launch {
            readerPreferences.lockRotation.collect { v ->
                _uiState.update {
                    it.copy(lockRotation = v)
                }
            }
        }
        viewModelScope.launch {
            readerPreferences.keepScreenOn.collect { v ->
                _uiState.update {
                    it.copy(keepScreenOn = v)
                }
            }
        }
        viewModelScope.launch {
            readerPreferences.volumeKeysPaging.collect { v ->
                _uiState.update {
                    it.copy(volumeKeysPaging = v)
                }
            }
        }
    }

    fun onOpenSettings() =
        _uiState.update { it.copy(isSettingsVisible = true, panel = ReaderPanel.None) }

    fun onDismissSettings() = _uiState.update { it.copy(isSettingsVisible = false) }

    fun onReaderModeChange(mode: ReaderMode) {
        _uiState.update { it.copy(readerMode = mode) }
        viewModelScope.launch { readerPreferences.setReaderMode(mode.name) }
    }

    fun onBackgroundChange(bg: ReaderBackground) {
        _uiState.update { it.copy(background = bg) }
        viewModelScope.launch { readerPreferences.setBackground(bg.name) }
    }

    fun onLockRotationChange(value: Boolean) {
        _uiState.update { it.copy(lockRotation = value) }
        viewModelScope.launch { readerPreferences.setLockRotation(value) }
    }

    fun onKeepScreenOnChange(value: Boolean) {
        _uiState.update { it.copy(keepScreenOn = value) }
        viewModelScope.launch { readerPreferences.setKeepScreenOn(value) }
    }

    fun onVolumeKeysChange(value: Boolean) {
        _uiState.update { it.copy(volumeKeysPaging = value) }
        viewModelScope.launch { readerPreferences.setVolumeKeysPaging(value) }
    }
}
