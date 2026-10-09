package com.huypq.mangadex.core.auth

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.crypto.tink.Aead
import com.google.crypto.tink.aead.AeadConfig
import com.google.crypto.tink.aead.AeadKeyTemplates
import com.google.crypto.tink.integration.android.AndroidKeysetManager
import com.google.crypto.tink.subtle.Base64
import com.huypq.mangadex.core.common.DispatcherProvider
import com.huypq.mangadex.core.common.Logger
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.security.GeneralSecurityException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Stores [AuthTokens] encrypted with a Tink AEAD key kept in the Android Keystore, then persists
 * only the ciphertext in a Preferences DataStore. Plaintext tokens never reach disk.
 */
@Singleton
class EncryptedTokenStore @Inject constructor(
    @ApplicationContext private val context: Context,
    private val dispatcherProvider: DispatcherProvider,
    private val logger: Logger,
) : TokenStore {
    override suspend fun read(): AuthTokens? = withContext(dispatcherProvider.io) {
        val preferences = context.tokenDataStore.data.first()
        val accessToken = preferences[ACCESS_TOKEN_KEY]
        val refreshToken = preferences[REFRESH_TOKEN_KEY]
        if (accessToken == null || refreshToken == null) return@withContext null

        val plainAccess = decryptOrNull(accessToken)
        val plainRefresh = decryptOrNull(refreshToken)

        when {
            plainAccess is DecryptResult.Ok -> {
                val refresh = (plainRefresh as? DecryptResult.Ok)?.value ?: return@withContext null
                AuthTokens(accessToken = plainAccess.value, refreshToken = refresh)
            }

            plainAccess is DecryptResult.Unavailable || plainRefresh is DecryptResult.Unavailable -> {
                logger.w(TAG, "Token pair could not be read: the Keystore-backed key is unavailable.")
                null
            }

            else -> {
                logger.w(TAG, "Stored token pair could not be decrypted; clearing it.")
                erase()
                null
            }
        }
    }

    override suspend fun save(tokens: AuthTokens) {
        withContext(dispatcherProvider.io) {
            context.tokenDataStore.edit { preferences ->
                preferences[ACCESS_TOKEN_KEY] = encrypt(tokens.accessToken)
                preferences[REFRESH_TOKEN_KEY] = encrypt(tokens.refreshToken)
            }
        }
    }

    override suspend fun clear() = withContext(dispatcherProvider.io) { erase() }

    private fun decryptOrNull(cipherText: String): DecryptResult {
        val aead = aeadOrNull() ?: return DecryptResult.Unavailable

        val cipherBytes = try {
            Base64.decode(cipherText, Base64.NO_WRAP)
        } catch (e: IllegalArgumentException) {
            logger.w(TAG, "Stored token is not valid Base64.", e)
            return DecryptResult.Corrupt
        }

        return try {
            DecryptResult.Ok(String(aead.decrypt(cipherBytes, ASSOCIATED_DATA), Charsets.UTF_8))
        } catch (e: GeneralSecurityException) {
            logger.w(TAG, "Stored token failed authentication.", e)
            DecryptResult.Corrupt
        }
    }

    private suspend fun erase() {
        runCatching { context.tokenDataStore.edit { it.clear() } }
            .onFailure { logger.w(TAG, "Could not erase the token store.", it) }
    }

    private fun encrypt(plainText: String): String = Base64.encodeToString(
        aead().encrypt(plainText.toByteArray(Charsets.UTF_8), ASSOCIATED_DATA),
        Base64.NO_WRAP,
    )

    private fun aead(): Aead = aeadOrNull() ?: error("Keystore-backed AEAD is unavailable.")

    /** Builds the AEAD lazily and caches it; `null` when the Keystore key cannot be used. */
    private fun aeadOrNull(): Aead? = cachedAead ?: synchronized(keysetLock) {
        cachedAead ?: runCatching {
            AeadConfig.register()
            AndroidKeysetManager.Builder()
                .withSharedPref(context, KEYSET_NAME, KEYSET_PREF_FILE)
                .withKeyTemplate(AeadKeyTemplates.AES256_GCM)
                .withMasterKeyUri(MASTER_KEY_URI)
                .build()
                .keysetHandle
                .getPrimitive(Aead::class.java)
        }.onFailure { logger.w(TAG, "Failed to get Aead", it) }
            .getOrNull()
            .also { cachedAead = it }
    }

    private val keysetLock = Any()

    @Volatile
    private var cachedAead: Aead? = null

    /** Outcome of trying to decrypt one stored string. */
    private sealed interface DecryptResult {
        /** Decryption succeeded. */
        data class Ok(val value: String) : DecryptResult

        /** The ciphertext is damaged or was encrypted with a different key; safe to discard. */
        object Corrupt : DecryptResult

        /** The Keystore key is temporarily unavailable; keep the data for a later attempt. */
        object Unavailable : DecryptResult
    }

    private companion object {
        const val TAG = "EncryptedTokenStore"
        const val KEYSET_NAME = "mangadex_token_keyset"
        const val KEYSET_PREF_FILE = "mangadex_token_keyset_prefs"
        const val MASTER_KEY_URI = "android-keystore://mangadex_token_master_key"
        val ACCESS_TOKEN_KEY = stringPreferencesKey("access_token")
        val REFRESH_TOKEN_KEY = stringPreferencesKey("refresh_token")
        val ASSOCIATED_DATA: ByteArray? = null
    }
}

/** Preferences file holding only the encrypted access and refresh token strings. */
private val Context.tokenDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "mangadex_secure_tokens",
)