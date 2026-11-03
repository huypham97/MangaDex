package com.waka.comic.core.designsystem.theme

import androidx.compose.ui.graphics.Color

/*
 * Design tokens WAKA. Giá trị lấy bằng cách đo pixel trên ảnh màn Login trong MangaDex.zip.
 * [CẦN CHỐT: hex chính xác từ file design gốc; các màn Trang chủ đo được nền #000000 / card #1C1C1E,
 *  khác nền Login #121212 → cần PO/Design thống nhất một giá trị `background`.]
 */

/** Nền màn (đo ở ảnh Login). */
val WakaBackground = Color(0xFF121212)

/** Card/surface (đo ở các màn Trang chủ). */
val WakaSurface = Color(0xFF1C1C1E)

/** Nền ô nhập liệu. */
val WakaFieldContainer = Color(0xFF2C2B30)

/** Accent xanh ngọc: nút chính dùng gradient [WakaAccentStart] → [WakaAccentEnd]. KHÔNG phải vàng cam như giả định ban đầu. */
val WakaAccent = Color(0xFF00C99F)
val WakaAccentStart = Color(0xFF01C3A0)
val WakaAccentEnd = Color(0xFF00D6A3)

/** Chữ trên nút accent (ảnh: trắng/sáng). */
val WakaOnAccent = Color(0xFFFFFFFF)

val WakaTextPrimary = Color(0xFFFFFFFF)

/** Chữ phụ (mô tả dưới logo). */
val WakaTextSecondary = Color(0xFFB3B3B3)

/** Chữ gợi ý (placeholder) và icon trong ô nhập. */
val WakaTextHint = Color(0xFF919095)

/** Màu báo lỗi (đo ở dòng lỗi, có thể lệch do khử răng cưa). */
val WakaError = Color(0xFFF40002)

/** Viền nhạt (nút social/ô phụ). */
val WakaOutline = Color(0xFF2D2D2D)

/*
 * Màu riêng của màn Trang chủ, đo pixel từ ảnh "Trang chủ truyện tranh 3" (MangaDex.zip).
 * Home dùng nền #000000 (khác nền Login #121212) nên tách riêng, không đổi [WakaBackground].
 */

/** Nền màn Trang chủ. */
val WakaHomeBackground = Color(0xFF000000)

/** Panel chứa mỗi carousel (card bo góc). */
val WakaHomePanel = Color(0xFF1C1C1E)

/** Đầu gradient nâu ở đỉnh màn Trang chủ, tan dần về [WakaHomeBackground]. */
val WakaHomeGradientTop = Color(0xFF422E1D)

/** Accent cam của Trang chủ ("Tất cả", chấm chỉ báo banner). Khác [WakaAccent] xanh ngọc của Login. */
val WakaHomeAccent = Color(0xFFFFB340)

/*
 * Màu riêng của màn Chi tiết truyện, đo từ ảnh "Chi tiết 1" (MangaDex.zip).
 */

/** Gradient ngang của nút "ĐỌC TỪ ĐẦU"/"ĐỌC MỚI NHẤT": vàng → cam. */
val WakaDetailButtonStart = Color(0xFFFFC83D)
val WakaDetailButtonEnd = Color(0xFFFF9A1F)

/** Chữ tối trên nút gradient cam. */
val WakaDetailButtonText = Color(0xFF1C1C1E)

/*
 * Nền Reader (Phase 8.3): Đen / Xám / Trắng. Đen trùng nền Trang chủ.
 */
val WakaReaderBgBlack = Color(0xFF000000)
val WakaReaderBgGray = Color(0xFF3A3A3C)
val WakaReaderBgWhite = Color(0xFFFFFFFF)
