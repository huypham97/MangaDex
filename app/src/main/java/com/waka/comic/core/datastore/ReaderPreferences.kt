package com.waka.comic.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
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
    val readerMode: Flow<String?> = dataStore.data.map { it[MODE_KEY] }
    val background: Flow<String?> = dataStore.data.map { it[BACKGROUND_KEY] }
    val lockRotation: Flow<Boolean> = dataStore.data.map { it[LOCK_ROTATION_KEY] ?: false }
    val keepScreenOn: Flow<Boolean> = dataStore.data.map { it[KEEP_SCREEN_ON_KEY] ?: true }
    val volumeKeysPaging: Flow<Boolean> = dataStore.data.map { it[VOLUME_KEYS_KEY] ?: false }

    suspend fun setBrightness(value: Float) {
        dataStore.edit { it[BRIGHTNESS_KEY] = value.coerceIn(MIN_BRIGHTNESS, 1f) }
    }

    suspend fun setReaderMode(name: String) {
        dataStore.edit { it[MODE_KEY] = name }
    }

    suspend fun setBackground(name: String) {
        dataStore.edit { it[BACKGROUND_KEY] = name }
    }

    suspend fun setLockRotation(value: Boolean) {
        dataStore.edit { it[LOCK_ROTATION_KEY] = value }
    }

    suspend fun setKeepScreenOn(value: Boolean) {
        dataStore.edit { it[KEEP_SCREEN_ON_KEY] = value }
    }

    suspend fun setVolumeKeysPaging(value: Boolean) {
        dataStore.edit { it[VOLUME_KEYS_KEY] = value }
    }

    companion object {
        /** Tránh đặt 0 làm tối đen màn hình, người dùng không thấy gì để chỉnh lại. */
        const val MIN_BRIGHTNESS = 0.02f
        private val BRIGHTNESS_KEY = floatPreferencesKey("reader_brightness")
        private val MODE_KEY = stringPreferencesKey("reader_mode")
        private val BACKGROUND_KEY = stringPreferencesKey("reader_background")
        private val LOCK_ROTATION_KEY = booleanPreferencesKey("reader_lock_rotation")
        private val KEEP_SCREEN_ON_KEY = booleanPreferencesKey("reader_keep_screen_on")
        private val VOLUME_KEYS_KEY = booleanPreferencesKey("reader_volume_keys")
    }
}