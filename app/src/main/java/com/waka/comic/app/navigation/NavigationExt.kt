package com.waka.comic.app.navigation

import androidx.lifecycle.Lifecycle
import androidx.navigation.NavController

/**
 * Chống double navigation (B09-21): chỉ điều hướng khi màn hiện tại đang `RESUMED`. Bấm hai lần nhanh thì lần
 * hai rơi vào lúc màn đang chuyển (chưa RESUMED) nên bị bỏ. Dùng `NavController` gốc (kể cả khi bấm từ Home
 * trong `MainShell`, vì entry hiện tại của NavHost gốc là `Main`).
 */
fun NavController.navigateIfResumed(navigate: NavController.() -> Unit) {
    if (currentBackStackEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED) navigate()
}