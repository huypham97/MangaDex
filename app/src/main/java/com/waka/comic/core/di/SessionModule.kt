package com.waka.comic.core.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStoreFile
import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeyTemplates
import com.google.crypto.tink.RegistryConfiguration
import com.google.crypto.tink.aead.AeadConfig
import com.google.crypto.tink.integration.android.AndroidKeysetManager
import com.waka.comic.core.session.EncryptedSessionStorage
import com.waka.comic.core.session.SessionCleaner
import com.waka.comic.core.session.SessionCleanerImpl
import com.waka.comic.core.session.SessionManager
import com.waka.comic.core.session.SessionManagerImpl
import com.waka.comic.core.session.SessionStorage
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** Cung cấp storage mã hoá (Tink + Keystore + DataStore), [SessionManager] và [SessionCleaner]. */
@Module
@InstallIn(SingletonComponent::class)
abstract class SessionModule {

    @Binds
    abstract fun bindSessionStorage(impl: EncryptedSessionStorage): SessionStorage

    @Binds
    abstract fun bindSessionManager(impl: SessionManagerImpl): SessionManager

    @Binds
    abstract fun bindSessionCleaner(impl: SessionCleanerImpl): SessionCleaner

    companion object {
        private const val DATASTORE_NAME = "session"
        private const val KEYSET_NAME = "waka_session_keyset"
        private const val KEYSET_PREFS = "waka_session_keyset_prefs"
        private const val MASTER_KEY_URI = "android-keystore://waka_session_master_key"

        @Provides
        @Singleton
        fun provideSessionDataStore(@ApplicationContext context: Context): DataStore<Preferences> =
            PreferenceDataStoreFactory.create(
                corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
                produceFile = { context.preferencesDataStoreFile(DATASTORE_NAME) },
            )

        /**
         * AES-256-GCM, keyset được bọc bởi khoá master trong Android Keystore.
         * [CẦN CHỐT: nếu Keystore hỏng/không khả dụng (một số thiết bị/ROM), `build()` ném exception →
         *  cần chính sách: reset keyset và yêu cầu đăng nhập lại, hay chặn app.]
         */
        @Provides
        @Singleton
        fun provideAead(@ApplicationContext context: Context): Aead {
            AeadConfig.register()
            val keysetHandle = AndroidKeysetManager.Builder()
                .withSharedPref(context, KEYSET_NAME, KEYSET_PREFS)
                .withKeyTemplate(KeyTemplates.get("AES256_GCM"))
                .withMasterKeyUri(MASTER_KEY_URI)
                .build()
                .keysetHandle
            return keysetHandle.getPrimitive(RegistryConfiguration.get(), Aead::class.java)
        }
    }
}
