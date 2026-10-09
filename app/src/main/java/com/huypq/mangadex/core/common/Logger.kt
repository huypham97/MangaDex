package com.huypq.mangadex.core.common

/** Minimal logging abstraction so core code does not depend directly on `android.util.Log`. */
interface Logger {
    /** Logs a debug message. */
    fun d(tag: String, message: String)

    /** Logs a warning; [throwable] is included in the log when present. */
    fun w(tag: String, message: String, throwable: Throwable? = null)
}