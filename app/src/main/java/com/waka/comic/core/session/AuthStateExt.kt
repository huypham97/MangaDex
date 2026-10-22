package com.waka.comic.core.session

/**
 * Hai trạng thái có thuộc CÙNG MỘT PHIÊN đăng nhập không (dùng với `distinctUntilChanged(::isSameSession)`).
 * `LoggedIn(null)` → `LoggedIn(id)` (D12: `/user/me` về muộn) là cùng phiên; `LoggedIn(a)` → `LoggedIn(b)` là phiên khác;
 * `LoggedOut`/`Unknown` ↔ `LoggedIn` là phiên khác.
 */
fun isSameSession(old: AuthState, new: AuthState): Boolean =
    old == new
            || (old is AuthState.LoggedIn
            && new is AuthState.LoggedIn
            && (old.userId == null || new.userId == null || old.userId == new.userId)
            )