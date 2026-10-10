package com.waka.comic.core.session

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeyTemplates
import com.google.crypto.tink.KeysetHandle
import com.google.crypto.tink.RegistryConfiguration
import com.google.crypto.tink.aead.AeadConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/** Dùng Tink thật (JVM) + DataStore thật trên file tạm; `Aead` khác nhau mô phỏng khoá Keystore bị mất. */
class EncryptedSessionStorageTest {

    @get:Rule
    val tmp = TemporaryFolder()

    private lateinit var scope: CoroutineScope
    private lateinit var dataStore: DataStore<Preferences>
    private val tokens = AuthTokens("session-token", "refresh-token")

    private fun newAead(): Aead {
        AeadConfig.register()
        return KeysetHandle.generateNew(KeyTemplates.get("AES256_GCM"))
            .getPrimitive(RegistryConfiguration.get(), Aead::class.java)
    }

    @Before
    fun setUp() {
        scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        dataStore = PreferenceDataStoreFactory.create(scope = scope) {
            File(tmp.root, "session.preferences_pb")
        }
    }

    @After
    fun tearDown() {
        scope.cancel()
    }

    @Test
    fun `saved tokens are readable from cache and after a restart`() = runBlocking {
        val aead = newAead()
        val first = EncryptedSessionStorage(dataStore, aead)
        first.saveTokens(tokens)
        assertEquals(tokens, first.getTokens())

        val afterRestart = EncryptedSessionStorage(dataStore, aead) // cache rỗng như vừa mở app
        assertNull(afterRestart.getTokens())
        afterRestart.loadFromDisk()
        assertEquals(tokens, afterRestart.getTokens())
    }

    @Test
    fun `stored value is encrypted and does not contain the raw token`() = runBlocking {
        EncryptedSessionStorage(dataStore, newAead()).saveTokens(tokens)

        val raw = dataStore.data.first()[EncryptedSessionStorage.TOKENS_KEY].orEmpty()

        assertFalse(raw.isEmpty())
        assertFalse(raw.contains("session-token"))
        assertFalse(raw.contains("refresh-token"))
    }

    @Test
    fun `clear removes cache and disk`() = runBlocking {
        val aead = newAead()
        val storage = EncryptedSessionStorage(dataStore, aead)
        storage.saveTokens(tokens)

        storage.clear()

        assertNull(storage.getTokens())
        val reloaded = EncryptedSessionStorage(dataStore, aead).apply { loadFromDisk() }
        assertNull(reloaded.getTokens())
    }

    @Test
    fun `corrupt stored value yields no tokens and is cleaned up`() = runBlocking {
        dataStore.edit { it[EncryptedSessionStorage.TOKENS_KEY] = "!!!not-valid-base64-or-ciphertext!!!" }
        val storage = EncryptedSessionStorage(dataStore, newAead())

        storage.loadFromDisk()

        assertNull(storage.getTokens())
        assertNull(dataStore.data.first()[EncryptedSessionStorage.TOKENS_KEY])
    }

    @Test
    fun `value encrypted with another key cannot be read`() = runBlocking {
        EncryptedSessionStorage(dataStore, newAead()).saveTokens(tokens)
        val storageWithOtherKey = EncryptedSessionStorage(dataStore, newAead())

        storageWithOtherKey.loadFromDisk()

        assertNull(storageWithOtherKey.getTokens())
    }
}
