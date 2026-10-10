package com.waka.comic.feature.home

/**
 * Bật khối "Nội dung vừa xem" (D4). Tắt ở Giai đoạn 1 vì PBI-23 (ghi lịch sử đọc vào Room) chưa có,
 * bật lại khi PBI-23/25 xong. Khối chỉ hiện khi LoggedIn (D3).
 */
const val HOME_RECENT_ENABLED = false
