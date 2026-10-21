package com.waka.comic.app.navigation

import kotlinx.serialization.Serializable

/*
 * Route type-safe (Navigation 2.8). Hai cấp:
 *  - NavHost gốc (AppNavHost): Main (shell có Bottom Tab) và Login.
 *  - NavHost trong MainShell: mỗi tab là một nested graph (XxxGraph) chứa màn gốc của tab (XxxTab),
 *    để PBI sau thêm màn con vào đúng tab và giữ back stack riêng.
 */

/** Shell chứa Bottom Tab. */
@Serializable
data object Main

/** Màn Login, đẩy lên trên Main; pop để quay về đúng tab đã kích hoạt (R6). */
@Serializable
data object Login

/** Chi tiết truyện, full-screen (không BottomBar). Nội dung thật: PBI-12. */
@Serializable
data class DetailRoute(val mangaId: String)

/** Đọc truyện, full-screen (không BottomBar). Nội dung thật: Step 1.4. */
@Serializable
data class ReaderRoute(val chapterId: String, val mangaId: String)

/** Danh sách theo mục; [category] là tên `HomeCategory`. Nội dung thật: PBI-09. */
@Serializable
data class BrowseRoute(val category: String)

/** Tìm kiếm, full-screen. Nội dung thật: PBI-10. */
@Serializable
data object SearchRoute

/** Tác giả. Chỉ là placeholder ở Giai đoạn 2 (PBI-17 làm sau). */
@Serializable
data class AuthorRoute(val authorId: String)

@Serializable
data object HomeGraph

@Serializable
data object HomeTab

@Serializable
data object LibraryGraph

@Serializable
data object LibraryTab

@Serializable
data object ProfileGraph

@Serializable
data object ProfileTab
