package com.waka.comic.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Qualifier
import javax.inject.Singleton

/** DataStore riêng của Reader (khác DataStore session mã hoá), không bị xoá khi đăng xuất. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ReaderStore

@Singleton
class ReaderPreferences @Inject constructor(
    @ReaderStore private val dataStore: DataStore<Preferences>,
) {
    /** Độ sáng 0..1; `null` = người dùng chưa chỉnh lần nào → theo độ sáng hệ thống. */
    val brightness: Flow<Float?> = dataStore.data.map { it[BRIGHTNESS_KEY] }

    suspend fun setBrightness(value: Float) {
        dataStore.edit { it[BRIGHTNESS_KEY] = value.coerceIn(MIN_BRIGHTNESS, 1f) }
    }

    companion object {
        /** Tránh đặt 0 làm tối đen màn hình, người dùng không thấy gì để chỉnh lại. */
        const val MIN_BRIGHTNESS = 0.02f
        private val BRIGHTNESS_KEY = floatPreferencesKey("reader_brightness")
    }
}