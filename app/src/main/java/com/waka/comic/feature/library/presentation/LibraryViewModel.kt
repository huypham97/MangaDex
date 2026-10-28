package com.waka.comic.feature.library.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.filter
import androidx.paging.map
import com.waka.comic.core.common.AppError
import com.waka.comic.core.common.Resource
import com.waka.comic.core.follow.FollowEvent
import com.waka.comic.core.follow.FollowEvents
import com.waka.comic.core.follow.FollowRepository
import com.waka.comic.core.image.CoverSize
import com.waka.comic.core.image.ImageUrlBuilder
import com.waka.comic.core.model.MangaListItem
import com.waka.comic.core.session.AuthState
import com.waka.comic.core.session.SessionManager
import com.waka.comic.core.session.isSameSession
import com.waka.comic.feature.library.domain.repository.LibraryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import java.util.concurrent.CancellationException
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject

/**
 * **LibraryViewModel (Quản lý màn hình Tủ truyện / Thư viện)**
 *
 * **Đặc điểm vòng đời:**
 * ViewModel này sống theo cấu trúc `NavBackStackEntry` của thanh Tab điều hướng. Điều này có nghĩa là
 * nó sẽ KHÔNG bị hủy (không chết) khi màn hình kiểm tra quyền đăng nhập (`AuthGate`) thay đổi nội dung.
 * Vì vậy, ViewModel bắt buộc phải có cơ chế tự động xóa sạch dữ liệu (Reset) khi phiên đăng nhập thay đổi,
 * tuyệt đối không được để lộ hay giữ lại dữ liệu giữa các tài khoản khác nhau (Ràng buộc bảo mật số 10).
 *
 * **Cơ chế nạp dữ liệu nguồn:**
 * - Mỗi khi phát hiện một phiên đăng nhập mới khác biệt (`isSameSession` trả về false) -> Khởi tạo một `Pager` mới.
 * - Nếu trạng thái là Đã đăng xuất (LoggedOut) hoặc Không xác định (Unknown) -> Trả về luồng rỗng, không gửi bất kỳ yêu cầu mạng nào lên Server.
 * - Nếu trạng thái chuyển từ `LoggedIn(null)` sang `LoggedIn(id)` nhưng bản chất vẫn là cùng một phiên -> Giữ nguyên, không tạo Pager mới để tiết kiệm tài nguyên. Hệ thống không sử dụng trực tiếp `userId` làm từ khóa quản lý luồng.
 *
 * **Xử lý sự cố phiên:**
 * Khi xảy ra các lỗi nghiêm trọng về phiên (như token hết hạn - SessionExpired, hoặc không có quyền - Unauthorized),
 * hệ thống không biến màn hình này thành giao diện báo lỗi (Error Screen). Thay vào đó, giao diện sẽ hiển thị như một danh sách rỗng,
 * tạo điều kiện cho lớp bọc bảo mật bên ngoài (`AuthGate`) tự động nhận diện và chuyển hướng người dùng về màn hình Đăng nhập (Login).
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val sessionManager: SessionManager,
    private val repository: LibraryRepository,
    private val followRepository: FollowRepository,
    followEvents: FollowEvents,
    private val images: ImageUrlBuilder,
) : ViewModel() {

    // Bộ đếm dùng để ép danh sách Paging phải tải lại từ đầu (Refresh)
    private val reloadTick = MutableStateFlow(0)

    /**
     * **Danh sách ID truyện đã xóa/bỏ theo dõi tạm thời trên RAM.**
     *
     * Giúp ẩn ngay mục truyện khỏi màn hình hiển thị mà không cần phải tốn thời gian gọi lại API mạng (Đáp ứng tiêu chuẩn UX nhanh R-1).
     * Giá trị này được cất giữ trong [SavedStateHandle] nên sẽ sống sót an toàn nếu ứng dụng bị hệ thống kill ngầm (Process Death).
     */
    val removedIds: StateFlow<Set<String>> = savedStateHandle
        .getStateFlow(KEY_REMOVED, arrayListOf<String>())
        .map { it.toSet() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = savedStateHandle.get<ArrayList<String>>(KEY_REMOVED).orEmpty().toSet()
        )

    // Lắng nghe trạng thái đăng nhập từ SessionManager, chỉ phát tín hiệu khi tài khoản thực sự thay đổi
    private val loggedIn: Flow<Boolean> = sessionManager.authState
        .distinctUntilChanged(::isSameSession)
        .map { it is AuthState.LoggedIn }

    // Luồng kết nối lấy dữ liệu phân trang thô từ Repository nếu trạng thái hợp lệ
    private val source: Flow<PagingData<MangaListItem>> =
        combine(loggedIn, reloadTick) { isLoggedIn, _ -> isLoggedIn }
            .flatMapLatest { isLoggedIn -> if (isLoggedIn) repository.getFollowing() else emptyFlow() }

    /**
     * **Danh sách truyện hiển thị chính thức trên Giao diện (Đã lọc bỏ các ID đã xóa).**
     *
     * - Toán tử `.cachedIn` tầng 1: Thực hiện đóng băng dữ liệu thô từ Server vào bộ nhớ đệm RAM.
     * - Toán tử `.combine(removedIds)`: Thực hiện lọc bỏ các truyện có ID nằm trong danh sách ẩn `removedIds`.
     * - Toán tử `.cachedIn` tầng 2: Giữ lại cấu trúc hiển thị sau khi đổi sang Object UI.
     *
     * **Mục đích tối ưu:** Nhờ việc đặt bộ cache trước khi thực hiện bộ lọc `.filter`, mỗi khi danh sách `removedIds`
     * thay đổi (người dùng bấm xóa), hệ thống chỉ việc lọc trực tiếp trên RAM, giao diện cập nhật tức thì, không bị chớp nháy
     * và giữ nguyên vẹn vị trí cuộn trang hiện tại (Scroll Position) mà không cần gọi lại một request mạng nào.
     */
    val items: Flow<PagingData<LibraryItemUi>> = source
        .cachedIn(viewModelScope)
        .combine(removedIds) { data, removed -> data.filter { it.id !in removed } }
        .map { data -> data.map { LibraryItemUi(it, images.cover(it.cover, CoverSize.Small)) } }
        .cachedIn(viewModelScope)

    // --- Biến quản lý Chế độ Chọn nhiều để xóa hàng loạt ---

    // Cờ xác định xem màn hình có đang mở chế độ tích chọn (Checkbox) hay không (Lưu trữ qua Process Death)
    private val selectionActive = savedStateHandle.getStateFlow(KEY_SELECTION, false)

    // Danh sách các ID truyện đang được người dùng tích dấu chọn (Lưu trữ qua Process Death)
    private val selectedIds = savedStateHandle.getStateFlow(KEY_SELECTED, arrayListOf<String>())

    /**
     * **Cờ báo trạng thái hệ thống đang gọi API xóa ngầm.**
     *
     * Cố tình KHÔNG lưu qua Process Death. Lý do: Tiến trình gọi API xóa ngầm sẽ bị chết theo khi Process của app bị kill.
     * Nếu ta cố tình lưu trạng thái `true` vào SavedStateHandle, khi app tái sinh, giao diện sẽ đọc giá trị cũ và tưởng hệ thống
     * vẫn đang bận, dẫn đến việc màn hình bị khóa cứng vĩnh viễn vì không còn Coroutine nào chạy để trả nó về `false` nữa.
     */
    private val deleting = MutableStateFlow(false)

    private val tab = savedStateHandle.getStateFlow(KEY_TAB, LibraryTab.Following.name)

    private fun tabOf(name: String?): LibraryTab =
        LibraryTab.entries.firstOrNull { it.name == name } ?: LibraryTab.Following

    /**
     * **Trạng thái tổng hợp duy nhất của Giao diện (Nguồn chân lý UDF).**
     * Gom toàn bộ các cờ điều khiển giao diện thành một luồng duy nhất để đẩy xuống cho Jetpack Compose vẽ màn hình.
     */
    val uiState: StateFlow<LibraryUiState> =
        combine(selectionActive, selectedIds, deleting, tab) { active, ids, busy, t ->
            LibraryUiState(active, ids.toSet(), busy, tabOf(t))
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = LibraryUiState(
                selectionActive = savedStateHandle[KEY_SELECTION] ?: false,
                selectedIds = savedStateHandle.get<ArrayList<String>>(KEY_SELECTED).orEmpty()
                    .toSet(),
                tab = tabOf(savedStateHandle[KEY_TAB]),
            ),
        )

    val reading: StateFlow<ReadingState> = sessionManager.authState
        .map { (it as? AuthState.LoggedIn)?.userId }
        .distinctUntilChanged()
        .flatMapLatest { userId ->
            if (userId == null) {
                flowOf<ReadingState>(ReadingState.Content(emptyList()))
            } else {
                repository.observeReading(userId).map { list ->
                    ReadingState.Content(
                        list.map {
                            ReadingItemUi(
                                mangaId = it.mangaId,
                                title = it.manga?.title,
                                coverUrl = it.manga?.let { m ->
                                    images.cover(
                                        m.cover,
                                        CoverSize.Small
                                    )
                                },
                                readCount = it.readCount,
                                totalChapters = it.totalChapters,
                                currentChapter = it.currentChapter,
                            )
                        }
                    )
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ReadingState.Loading)

    /** Đổi tab; khoá khi đang chọn/xoá ở "Đang theo dõi" (chế độ chọn chỉ thuộc tab đó). */
    fun onTabSelected(target: LibraryTab) {
        if (deleting.value || selectionActive.value) return
        savedStateHandle[KEY_TAB] = target.name
    }

    /**
     * D4: xoá các truyện đã chọn khỏi "Đang đọc" CHỈ trong Room (không gọi API). Room phát lại → danh sách này và
     * carousel Home tự cập nhật.
     */
    private fun deleteReadingSelected() {
        val userId = (sessionManager.authState.value as? AuthState.LoggedIn)?.userId ?: return
        val ids = uiState.value.selectedIds.toList()
        if (ids.isEmpty()) return
        deleting.value = true
        val epoch = sessionEpoch
        deleteJob = viewModelScope.launch {
            try {
                repository.removeFromReading(userId, ids)
                if (epoch == sessionEpoch) {
                    savedStateHandle[KEY_SELECTED] = ArrayList<String>()
                    savedStateHandle[KEY_SELECTION] = false
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (epoch == sessionEpoch) _events.trySend(
                    LibraryEvent.DeleteFailed(
                        ids.size,
                        null,
                    )
                )
            } finally {
                if (epoch == sessionEpoch) deleting.value = false
            }
        }
    }

    // Luồng sự kiện một lần dùng Channel để bắn thông báo lỗi (như hiện Snackbar) lên UI mà không lo bị lặp khi xoay màn hình
    private val _events = Channel<LibraryEvent>(Channel.BUFFERED)
    val events: Flow<LibraryEvent> = _events.receiveAsFlow()

    private var previousSession: AuthState = sessionManager.authState.value
    private var sessionEpoch = 0
    private var deleteJob: Job? = null

    /** Cờ báo dữ liệu bị cũ, cần phải reload từ Server khi màn hình hiển thị lại (ON_RESUME) */
    private var dirty = false

    /** Danh sách các ID đang nằm trong tiến trình xử lý xóa của CHÍNH màn hình này, dùng để lọc chống lặp sự kiện */
    private val ownDeletes = mutableSetOf<String>()

    init {
        // Khởi động các luồng lắng nghe thay đổi phiên và sự kiện toàn cục ngay khi khởi tạo ViewModel
        observeSessionChanges()
        observeFollowEvents(followEvents)
    }

    /** Ép hệ thống tải lại toàn bộ dữ liệu từ trang đầu tiên (Dùng cho tính năng vuốt để làm mới - Pull-to-refresh) */
    fun reload() {
        dirty = false
        reloadTick.value += 1
    }

    /** Đẩy các ID truyện vào danh sách ẩn tạm thời trên RAM ngay lập tức mà không cần gọi API mạng */
    fun markRemoved(ids: Collection<String>) {
        if (ids.isEmpty()) return
        savedStateHandle[KEY_REMOVED] = ArrayList(removedIds.value + ids)
    }

    // --- Nhóm hàm xử lý hành động Chọn nhiều (Selection Actions) ---

    /** Kích hoạt bật chế độ tích chọn nhiều hàng loạt */
    fun onEnterSelection() {
        if (deleting.value) return // Nếu hệ thống đang bận xóa ngầm thì khóa lệnh
        savedStateHandle[KEY_SELECTION] = true
    }

    /** Thoát chế độ tích chọn nhiều, xóa sạch mọi dấu tích chọn cũ */
    fun onExitSelection() {
        if (deleting.value) return // Tuyệt đối không cho phép bấm hủy khi lô xóa đang chạy giữa chừng
        savedStateHandle[KEY_SELECTION] = false
        savedStateHandle[KEY_SELECTED] = ArrayList<String>()
        flushDirty() // Kiểm tra xem có cần nạp lại dữ liệu cũ bị hoãn trước đó không
    }

    /** Bật hoặc Tắt dấu tích chọn (Checkbox) cho một mục truyện cụ thể */
    fun onToggle(id: String) {
        if (deleting.value || !selectionActive.value) return
        val current = uiState.value.selectedIds
        savedStateHandle[KEY_SELECTED] =
            ArrayList(if (id in current) current - id else current + id)
    }

    /**
     * Tính năng Chọn tất cả / Bỏ chọn tất cả.
     *
     * Để đảm bảo an toàn cho bộ nhớ, hàm này CHỈ thực hiện tích chọn trên danh sách các mục truyện thực tế ĐÃ TẢI về máy
     * và đang hiển thị trên màn hình (loadedIds do UI tính toán truyền xuống), không chọn các mục chưa tải trên Server.
     * Nếu toàn bộ các mục hiển thị đã được chọn -> Tiến hành gỡ bỏ chọn toàn bộ các mục đó.
     */
    fun onToggleAll(loadIds: List<String>) {
        if (deleting.value || !selectionActive.value || loadIds.isEmpty()) return
        val current = uiState.value.selectedIds
        val allSelected = loadIds.all { it in current }
        savedStateHandle[KEY_SELECTED] =
            ArrayList(if (allSelected) current - loadIds.toSet() else current + loadIds)
    }

    // --- Nhóm hàm xử lý hành động Xóa hàng loạt (Deletion Tác vụ ngầm) ---

    /** Người dùng xác nhận bấm nút "Đồng ý xóa" từ hộp thoại Pop-up */
    fun onConfirmDelete() {
        if (deleting.value) return // Khóa chống Spam: Người dùng sốt ruột bấm 2-3 lần liên tiếp chỉ chạy 1 lô duy nhất

        if (tabOf(savedStateHandle[KEY_TAB]) == LibraryTab.Reading) return deleteReadingSelected()

        val ids = uiState.value.selectedIds.toList()
        if (ids.isEmpty()) return
        deleting.value = true // Khóa giao diện, hiện vòng xoay Loading bận
        val epoch = sessionEpoch // Chụp lại mã kỷ nguyên phiên tại thời điểm này
        ownDeletes += ids // Đăng ký ID vào vùng loại trừ để chặn xử lý trùng lặp sự kiện
        // Khởi chạy tiến trình gọi API mạng ngầm dưới Background
        deleteJob = viewModelScope.launch {
            try {
                val outcome = runDeleteBatch(ids)
                if (epoch != sessionEpoch) return@launch // Nếu trong lúc chờ gọi mạng mà người dùng đổi tài khoản -> Hủy bỏ kết quả muộn của phiên cũ
                applyDeleteOutcome(outcome)
            } finally {
                // Khối finally luôn luôn chạy kể cả khi thành công, lỗi, hoặc bị hủy Coroutine
                ownDeletes.removeAll(ids.toSet()) // Giải phóng danh sách chặn chống lặp sự kiện
                // Trả lại quyền tương tác màn hình cho người dùng nếu vẫn cùng phiên
                if (epoch == sessionEpoch) deleting.value = false
            }
        }
    }

    // Lớp nội bộ dùng để đóng gói và phân loại kết quả trả về sau khi chạy xong cả lô API xóa
    private class BatchOutcome(
        val succeeded: List<String>,
        val failed: List<String>,
        val firstError: AppError?,
        val sessionLost: Boolean,
    )

    /**
     * Tiến trình gọi API xóa song song có kiểm soát.
     *
     * - Sử dụng Semaphore(3) để khống chế: Tại một thời điểm tối đa chỉ có 3 kết nối mạng gửi lên đồng thời, tránh nghẽn app.
     * - Áp dụng cơ chế dừng lô sớm (AtomicBoolean): Nếu mục thứ 1 báo lỗi mất phiên đăng nhập (401), hệ thống sẽ gạt cờ dừng ngay, các mục sau nằm trong hàng đợi sẽ tự động hủy lệnh, không gửi request lên Server vô ích nữa.
     * - Lỗi 404 Not Found được linh hoạt coi như Xóa thành công vì bản chất mục đó không còn tồn tại trên Server.
     */
    private suspend fun runDeleteBatch(ids: List<String>): BatchOutcome = coroutineScope {
        val gate = Semaphore(MAX_PARALLEL_DELETES)
        val sessionLost = AtomicBoolean(false)
        val results = ids.map { id ->
            async {
                gate.withPermit {
                    if (sessionLost.get()) return@withPermit Triple(
                        id,
                        false,
                        null,
                    ) // Cờ dừng lô đã bật: Quay xe, không gọi mạng nữa
                    when (val r = followRepository.unfollow(id)) {
                        is Resource.Success -> Triple(id, true, null)
                        is Resource.Error -> when {
                            // Mã 404: Truyện đã bị xóa ở thiết bị khác trước đó rồi -> Coi như thành công
                            r.error is AppError.Http && r.error.code == HTTP_NOT_FOUND ->
                                Triple(id, true, null)
                            // Mã 401 hoặc Hết hạn token -> Bật cờ sự cố để kích hoạt dừng khẩn cấp toàn bộ lô
                            r.error is AppError.Unauthorized || r.error is AppError.SessionExpired -> {
                                sessionLost.set(true)
                                Triple(id, false, null)
                            }
                            // Các lỗi kết nối mạng thông thường khác
                            else -> Triple(id, false, r.error)
                        }
                    }
                }
            }
        }.awaitAll() // Đợi toàn bộ các tiến trình xử lý xong và thu thập kết quả tổng hợp
        BatchOutcome(
            succeeded = results.filter { it.second }.map { it.first },
            failed = results.filter { !it.second }.map { it.first },
            firstError = results.firstNotNullOfOrNull { it.third },
            sessionLost = sessionLost.get(),
        )
    }

    /** Tiếp nhận kết quả tổng hợp của lô xóa để phân định cập nhật giao diện */
    private fun applyDeleteOutcome(outcome: BatchOutcome) {
        // Khóa bộ lọc ẩn vĩnh viễn cho các mục thực sự xóa thành công
        markRemoved(outcome.succeeded)
        // Giữ nguyên dấu tích chọn trên màn hình đối với các mục bị lỗi
        savedStateHandle[KEY_SELECTED] = ArrayList(outcome.failed)
        if (outcome.failed.isEmpty()) {
            // Xóa sạch sẽ thành công 100% -> Tự động đóng chế độ sửa
            savedStateHandle[KEY_SELECTION] = false
        } else if (!outcome.sessionLost) {
            // Có mục lỗi mạng thông thường -> Bắn sự kiện lên UI để hiển thị thanh Snackbar báo lỗi
            _events.trySend(LibraryEvent.DeleteFailed(outcome.failed.size, outcome.firstError))
        }
        // Nếu không phải lỗi mất phiên đăng nhập, bắt buộc gọi reload() để sắp xếp và làm mới lại chỉ số phân trang Paging
        if (!outcome.sessionLost) reload()
    }

    // --- Nhóm hàm xử lý Đồng bộ Dữ liệu giữa các Màn hình (Detail ↔ Library) ---

    /** Hàm được tầng UI (Compose) chủ động gọi mỗi khi người dùng quay trở lại màn hình này (Sự kiện ON_RESUME) */
    fun onResumed() = flushDirty()

    /** Kiểm tra điều kiện trì hoãn: Chỉ nạp lại danh sách từ mạng nếu dữ liệu đã cũ, và người dùng KHÔNG bận sửa/xóa */
    private fun flushDirty() {
        if (dirty && !selectionActive.value && !deleting.value) reload()
    }

    /** Lắng nghe luồng sự kiện thay đổi trạng thái theo dõi phát ra từ các màn hình khác (như màn Chi tiết truyện) */
    private fun observeFollowEvents(followEvents: FollowEvents) {
        viewModelScope.launch {
            followEvents.events.collect { event ->
                if (sessionManager.authState.value !is AuthState.LoggedIn) return@collect // Nếu chưa đăng nhập thì bỏ qua hoàn toàn
                when (event) {
                    is FollowEvent.Followed -> {
                        // Người dùng vừa bấm Theo dõi lại ở màn khác: Nếu ID này đang bị ẩn tạm thời trên RAM -> Gỡ ẩn ngay
                        if (event.mangaId in removedIds.value) {
                            savedStateHandle[KEY_REMOVED] =
                                ArrayList(removedIds.value - event.mangaId)
                        }
                        dirty = true // Đánh dấu dữ liệu cũ, cần nạp lại sau
                    }

                    is FollowEvent.Unfollowed -> {
                        if (event.mangaId in ownDeletes) return@collect // Nếu hành động Unfollow này do chính lô xóa của tôi tạo ra -> Bỏ qua
                        if (event.mangaId !in removedIds.value) {
                            markRemoved(listOf(event.mangaId)) // Ẩn ngay mục truyện khỏi màn hình Thư viện trên RAM
                            savedStateHandle[KEY_SELECTED] =
                                ArrayList(uiState.value.selectedIds - event.mangaId) // Gỡ bỏ tích chọn nếu có
                            dirty = true // Đánh dấu dữ liệu cũ, cần nạp lại sau
                        }
                    }
                }
            }
        }
    }

    /** Giám sát biến động tài khoản của hệ thống để tiến hành các biện pháp bảo mật dọn dẹp bộ nhớ */
    private fun observeSessionChanges() {
        viewModelScope.launch {
            sessionManager.authState.distinctUntilChanged(::isSameSession).collect { state ->
                val old = previousSession
                previousSession = state
                // Biện pháp thiết quân luật: Nếu đăng xuất hoặc đổi tài khoản khác -> Xóa sạch sành sanh mọi dữ liệu vùng đệm tài khoản cũ
                if (state is AuthState.LoggedOut || (old is AuthState.LoggedIn && !isSameSession(
                        old,
                        state,
                    ))
                ) {
                    clearSessionState()
                }
            }
        }
    }

    /** Biện pháp dọn dẹp triệt để vùng đệm, hủy bỏ tiến trình ngầm cũ để bảo vệ an toàn thông tin tài khoản */
    private fun clearSessionState() {
        sessionEpoch++ // Tăng mã kỷ nguyên để từ chối bất kỳ kết quả gọi mạng muộn nào của tài khoản cũ trả về
        deleteJob?.cancel() // Hủy ngay lập tức tiến trình gọi API xóa ngầm đang chạy dở
        deleteJob = null
        ownDeletes.clear()
        deleting.value = false
        dirty = false
        // Đưa toàn bộ các vùng lưu trữ của SavedStateHandle về mảng trống sạch sẽ cho người dùng mới
        savedStateHandle[KEY_REMOVED] = ArrayList<String>()
        savedStateHandle[KEY_SELECTION] = false
        savedStateHandle[KEY_SELECTED] = ArrayList<String>()
    }

    private companion object {
        const val KEY_REMOVED = "libraryRemovedIds"
        const val KEY_TAB = "libraryTab"
        const val KEY_SELECTION = "librarySelectionActive"
        const val KEY_SELECTED = "librarySelectedIds"
        const val MAX_PARALLEL_DELETES = 3 // Giới hạn tối đa 3 request gọi API song song
        const val HTTP_NOT_FOUND = 404
    }
}