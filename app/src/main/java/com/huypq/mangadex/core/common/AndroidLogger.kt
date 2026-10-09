package com.huypq.mangadex.core.common

import android.util.Log
import javax.inject.Inject
import javax.inject.Singleton

/** [Logger] implementation that forwards to Android's [Log]. */
@Singleton
class AndroidLogger @Inject constructor() : Logger {
    override fun d(tag: String, message: String) {
        Log.d(tag, message)
    }

    override fun w(tag: String, message: String, throwable: Throwable?) {
        if (throwable == null) {
            Log.w(tag, message)
        } else {
            Log.w(tag, message, throwable)
        }
    }
}