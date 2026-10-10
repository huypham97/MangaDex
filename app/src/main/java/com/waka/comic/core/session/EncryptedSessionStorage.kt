package com.waka.comic.core.session

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.google.crypto.tink.Aead
import kotlinx.coroutines.flow.first
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

/**
 * [SessionStorage] dùng Tink [Aead] (khoá nằm trong Android Keystore, xem `SessionModule`) +
 * DataStore Preferences. Token được serialize → mã hoá AEAD → Base64 → lưu một key duy nhất.
 * Cache `@Volatile` cho phép `AuthInterceptor` đọc đồng bộ.
 */
@Singleton
@OptIn(ExperimentalEncodingApi::class)
class EncryptedSessionStorage @Inject constructor(
    private val dataStore: DataStore<Preferences>,
    private val aead: Aead,
) : SessionStorage {

    @Volatile
    private var cachedTokens: AuthTokens? = null

    override fun getTokens(): AuthTokens? = cachedTokens

    override suspend fun saveTokens(tokens: AuthTokens) {
        val encoded = encrypt(tokens)
        dataStore.edit { it[TOKENS_KEY] = encoded }
        cachedTokens = tokens
    }

    override suspend fun clear() {
        cachedTokens = null // xoá bộ nhớ trước: dù ghi đĩa lỗi, request sau không còn gắn token
        dataStore.edit { it.remove(TOKENS_KEY) }
    }

    override suspend fun loadFromDisk() {
        val stored = try {
            dataStore.data.first()[TOKENS_KEY]
        } catch (e: IOException) {
            null // file DataStore hỏng: handler ở SessionModule thay bằng rỗng; ở đây coi như không có
        }
        val tokens = stored?.let { decryptOrNull(it) }
        cachedTokens = tokens
        if (stored != null && tokens == null) {
            // Dữ liệu hỏng / sai khoá → dọn để không lặp lại lỗi ở lần mở sau.
            dataStore.edit { it.remove(TOKENS_KEY) }
        }
    }

    private fun encrypt(tokens: AuthTokens): String {
        val plain = Json.encodeToString(StoredTokens(tokens.accessToken, tokens.refreshToken)).toByteArray(Charsets.UTF_8)
        return Base64.encode(aead.encrypt(plain, ASSOCIATED_DATA))
    }

    private fun decryptOrNull(encoded: String): AuthTokens? = try {
        val plain = aead.decrypt(Base64.decode(encoded), ASSOCIATED_DATA)
        val stored = Json.decodeFromString<StoredTokens>(plain.toString(Charsets.UTF_8))
        AuthTokens(stored.accessToken, stored.refreshToken)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        null // GeneralSecurityException, IllegalArgumentException (Base64), SerializationException...
    }

    @Serializable
    private data class StoredTokens(val accessToken: String, val refreshToken: String)

    internal companion object {
        val TOKENS_KEY = stringPreferencesKey("session_tokens")
        private val ASSOCIATED_DATA = "waka.session.v1".toByteArray(Charsets.UTF_8)
    }
}
