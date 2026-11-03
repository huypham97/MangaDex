package com.waka.comic.feature.reader.presentation.components

import androidx.compose.animation.core.animate
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

const val ReaderMinScale = 1f
const val ReaderMaxScale = 3f
const val ReaderDoubleTapScale = 2f

/**
 * Trạng thái zoom/pan của Reader (Phase 8.2). [scale] ∈ [1, 3]; [offsetX] là độ dời ngang khi đã zoom (bị chặn theo biên
 * ảnh). Pan DỌC không dùng offset mà cuộn danh sách ([onScrollBy]) để vẫn đọc tiếp được khi đang zoom.
 * Zoom lấy tâm màn hình làm gốc (không theo điểm chụm) cho đơn giản. [CẦN CHỐT]
 */
@Stable
class ReaderZoomState(private val scope: CoroutineScope) {
    var scale by mutableFloatStateOf(ReaderMinScale)
        private set
    var offsetX by mutableFloatStateOf(0f)
        private set

    /** Độ dời dọc: chỉ dùng ở chế độ lật trang (trang vừa khung hình). Chế độ dọc thì cuộn danh sách. */
    var offsetY by mutableFloatStateOf(0f)
        private set
    private var animation: Job? = null

    val isZoomed: Boolean get() = scale > ReaderMinScale

    internal fun transform(
        zoom: Float,
        pan: Offset,
        widthPx: Float,
        heightPx: Float,
        onScrollBy: ((Float) -> Unit)?
    ) {
        animation?.cancel() // Nếu đang chạy animation nhấn đúp mà người dùng chạm tay vào thì dừng animation ngay lập tức.

        // Tính tỷ lệ zoom mới: Lấy scale cũ nhân với hệ số zoom mới.
        // .coerceIn(1f, 3f) để đảm bảo scale không bao giờ nhỏ hơn 100% hoặc lớn hơn 300%.
        scale = (scale * zoom).coerceIn(ReaderMinScale, ReaderMaxScale)

        // Tính vị trí X mới: Lấy vị trí cũ cộng thêm khoảng cách ngón tay vừa kéo (pan.x).
        // Hàm clamp() dùng để giữ ảnh không bị kéo bay ra ngoài màn hình (giải thích ở dưới).
        offsetX = clamp(offsetX + pan.x, widthPx)

        // Xử lý trục Y (Chiều dọc):
        if (onScrollBy != null) {
            // Nếu đang ở chế độ đọc cuộn dọc (Webtoon), thay vì dịch chuyển ảnh,
            // ta dùng lệnh này để cuộn danh sách truyện đi xuống.
            onScrollBy(-pan.y / scale)
        } else {
            // Nếu ở chế độ lật trang ngang, ta dịch chuyển ảnh theo chiều dọc bình thường.
            offsetY = clamp(offsetY + pan.y, heightPx)
        }
    }

    /** Về 1x (đổi trang/đổi chế độ đọc). */
    fun reset() {
        animation?.cancel()
        scale = ReaderMinScale
        offsetX = 0f
        offsetY = 0f
    }

    /** D1: double-tap bật/tắt zoom 2x ⇄ 1x có hiệu ứng. */
    fun toggle(widthPx: Float, heightPx: Float) {
        animation?.cancel()
        val from = scale
        // Nếu đang phóng to thì mục tiêu là thu nhỏ về 1f. Nếu đang ở 1f thì phóng lên 2f.
        val target = if (isZoomed) ReaderMinScale else ReaderDoubleTapScale

        // Chạy một luồng ngầm để làm hiệu ứng tăng/giảm scale mượt mà
        animation = scope.launch {
            animate(from, target) { value, _ ->
                scale = value
                offsetX = clamp(offsetX, widthPx)
                offsetY = clamp(offsetY, heightPx)
            }
            if (!isZoomed) reset() // Nếu thu nhỏ về 1f thì đưa mọi vị trí lệch (offset) về 0.
        }
    }

    private fun clamp(value: Float, sizePx: Float): Float {
        // Tính xem khi phóng to lên thì phần ảnh thừa ra ngoài màn hình là bao nhiêu
        val max = (scale - 1f) * sizePx / 2f
        // Nếu không phóng to (max <= 0), vị trí dịch chuyển phải bằng 0 (nằm chính giữa).
        // Ngược lại, giới hạn vị trí kéo trong khoảng từ [-max đến max] để không lộ khoảng trống đen.
        return if (max <= 0f) 0f else value.coerceIn(-max, max)
    }
}

@Composable
fun rememberReaderZoomState(): ReaderZoomState {
    val scope = rememberCoroutineScope()
    return remember { ReaderZoomState(scope) }
}

/**
 * Pinch để zoom, kéo để pan khi đã zoom. Xử lý ở pass Initial và CHỈ tiêu thụ sự kiện khi có từ 2 ngón hoặc đang zoom,
 * nên một ngón ở mức 1x vẫn để `LazyColumn`/`HorizontalPager` cuộn/lật bình thường. [onScrollBy] != null: pan dọc cuộn danh sách;
 * null: pan dọc dời ảnh ([ReaderZoomState.offsetY]).
 */
fun Modifier.readerZoomGestures(state: ReaderZoomState, onScrollBy: ((Float) -> Unit)?): Modifier =
    pointerInput(state, onScrollBy) { // Tạo một vùng lắng nghe sự kiện chạm
        awaitEachGesture { // Chờ đợi mỗi khi có một chu kỳ chạm (từ lúc đặt ngón tay xuống đến khi nhấc lên)
            // Chờ ngón tay đầu tiên chạm xuống màn hình.
            // PointerEventPass.Initial nghĩa là chúng ta xin quyền ưu tiên xử lý TRƯỚC các View con.
            awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            do {
                // Đọc sự kiện chạm liên tục khi ngón tay di chuyển
                val event = awaitPointerEvent(PointerEventPass.Initial)
                // Đếm xem có bao nhiêu ngón tay đang chạm màn hình
                val pressed = event.changes.count { it.pressed }

                // ĐIỀU KIỆN QUAN TRỌNG: Chỉ xử lý nếu có từ 2 ngón tay trở lên (đang zoom)
                // HOẶC màn hình đang ở trạng thái phóng to (state.isZoomed = true)
                if (pressed >= 2 || state.isZoomed) {
                    val zoom =
                        event.calculateZoom() // Lấy hệ số co giãn ngón tay (ví dụ: banh ra là > 1f, chụm lại là < 1f)
                    val pan = event.calculatePan() // Lấy khoảng cách ngón tay di chuyển (X và Y)

                    if (zoom != 1f || pan != Offset.Zero) {
                        // Gửi các thông số này vào class ReaderZoomState ở Phần 1 để tính toán giá trị mới
                        state.transform(
                            zoom,
                            pan,
                            size.width.toFloat(),
                            size.height.toFloat(),
                            onScrollBy
                        )

                        // TIÊU THỤ SỰ KIỆN: Dòng này báo cho hệ thống biết cử chỉ này đã được xử lý ở đây.
                        // Các thành phần khác (như HorizontalPager lật trang) sẽ BỊ KHÓA, không bị lật trang nhầm khi đang zoom.
                        event.changes.forEach { if (it.positionChanged()) it.consume() }
                    }
                }
            } while (event.changes.any { it.pressed })
        }
    }
