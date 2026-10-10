package com.waka.comic.core.session

import app.cash.turbine.test
import com.waka.comic.core.common.AppError
import com.waka.comic.core.common.Resource
import com.waka.comic.feature.auth.domain.model.UserProfile
import com.waka.comic.feature.auth.domain.repository.AuthRepository
import com.waka.comic.testutil.FakeSessionStorage
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionManagerTest {

    private val tokens = AuthTokens("s1", "r1")
    private val user = UserProfile(id = "u1", username = "alice")

    private val repo = mockk<AuthRepository>()
    private val cleaner = mockk<SessionCleaner>(relaxed = true)

    private fun manager(storage: FakeSessionStorage = FakeSessionStorage()) =
        SessionManagerImpl(storage, cleaner, repo)

    // ---------- init ----------

    @Test
    fun `init without stored tokens becomes LoggedOut and does not call the api`() = runTest {
        val m = manager()

        m.init()

        assertEquals(AuthState.LoggedOut, m.authState.value)
        coVerify(exactly = 0) { repo.getMe() }
    }

    @Test
    fun `init with valid tokens becomes LoggedIn with user id`() = runTest {
        coEvery { repo.getMe() } returns Resource.Success(user)
        val m = manager(FakeSessionStorage(tokens))

        m.init()

        assertEquals(AuthState.LoggedIn("u1"), m.authState.value)
    }

    @Test
    fun `init offline with tokens keeps LoggedIn without clearing (D14)`() = runTest {
        coEvery { repo.getMe() } returns Resource.Error(AppError.Network)
        val m = manager(FakeSessionStorage(tokens))

        m.init()

        assertEquals(AuthState.LoggedIn(null), m.authState.value)
        coVerify(exactly = 0) { cleaner.clear() }
    }

    @Test
    fun `init with unauthorized user me expires the session`() = runTest {
        coEvery { repo.getMe() } returns Resource.Error(AppError.Unauthorized())
        val m = manager(FakeSessionStorage(tokens))

        m.init()

        assertEquals(AuthState.LoggedOut, m.authState.value)
        coVerify(exactly = 1) { cleaner.clear() }
    }

    @Test
    fun `init runs only once (D13)`() = runTest {
        val storage = FakeSessionStorage()
        val m = manager(storage)

        m.init()
        m.init()

        assertEquals(1, storage.loadCalls)
    }

    // ---------- login ----------

    @Test
    fun `login success saves tokens and emits LoggedIn with user id`() = runTest {
        val storage = FakeSessionStorage()
        coEvery { repo.login("alice", "password1") } returns Resource.Success(tokens)
        coEvery { repo.getMe() } returns Resource.Success(user)
        val m = manager(storage)

        val result = m.login("alice", "password1")

        assertEquals(Resource.Success(Unit), result)
        assertEquals(tokens, storage.getTokens())
        assertEquals(tokens, m.currentTokens())
        assertEquals(AuthState.LoggedIn("u1"), m.authState.value)
        assertTrue(m.isLoggedIn())
    }

    @Test
    fun `login still LoggedIn when user me fails (D12)`() = runTest {
        coEvery { repo.login(any(), any()) } returns Resource.Success(tokens)
        coEvery { repo.getMe() } returns Resource.Error(AppError.Timeout)
        val m = manager()

        val result = m.login("alice", "password1")

        assertEquals(Resource.Success(Unit), result)
        assertEquals(AuthState.LoggedIn(null), m.authState.value)
    }

    @Test
    fun `login with wrong credentials fails and stays signed out`() = runTest {
        val storage = FakeSessionStorage()
        coEvery { repo.login(any(), any()) } returns Resource.Error(AppError.InvalidCredentials)
        val m = manager(storage)
        m.init()

        val result = m.login("alice", "wrong-pass")

        assertEquals(Resource.Error(AppError.InvalidCredentials), result)
        assertNull(storage.getTokens())
        assertEquals(AuthState.LoggedOut, m.authState.value)
    }

    // ---------- logout ----------

    private suspend fun loggedInManager(): SessionManagerImpl {
        coEvery { repo.login(any(), any()) } returns Resource.Success(tokens)
        coEvery { repo.getMe() } returns Resource.Success(user)
        return manager().also { it.login("alice", "password1") }
    }

    @Test
    fun `logout clears local data and emits LoggedOut without any network call`() = runTest {
        val m = loggedInManager()

        val result = m.logout()

        assertEquals(Resource.Success(Unit), result)
        assertEquals(AuthState.LoggedOut, m.authState.value)
        coVerify(exactly = 1) { cleaner.clear() }
        coVerify(exactly = 1) { repo.login(any(), any()) } // chỉ lần đăng nhập; logout không gọi thêm API nào
    }

    @Test
    fun `logout emits no session expired event`() = runTest {
        val m = loggedInManager()

        m.authEvents.test {
            m.logout()
            expectNoEvents()
        }
    }

    // ---------- expire ----------

    @Test
    fun `expire clears data and emits LoggedOut`() = runTest {
        val m = loggedInManager()

        m.expire()

        assertEquals(AuthState.LoggedOut, m.authState.value)
        coVerify(exactly = 1) { cleaner.clear() }
    }

    @Test
    fun `expire emits SessionExpired once`() = runTest {
        val m = loggedInManager()

        m.authEvents.test {
            m.expire()
            assertEquals(AuthEvent.SessionExpired, awaitItem())
            expectNoEvents()
        }
    }

    // ---------- state flow ----------

    @Test
    fun `auth state starts Unknown and emits LoggedOut after init`() = runTest {
        val m = manager()

        m.authState.test {
            assertEquals(AuthState.Unknown, awaitItem())
            m.init()
            assertEquals(AuthState.LoggedOut, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `onUserResolved fills only a LoggedIn null state`() = runTest {
        coEvery { repo.login(any(), any()) } returns Resource.Success(tokens)
        coEvery { repo.getMe() } returns Resource.Error(AppError.Network)
        val m = manager()

        m.onUserResolved("ignored") // đang Unknown → không đổi
        assertEquals(AuthState.Unknown, m.authState.value)

        m.login("alice", "password1")
        m.onUserResolved("u1")
        assertEquals(AuthState.LoggedIn("u1"), m.authState.value)

        m.onUserResolved("other") // đã có userId → không bị ghi đè
        assertEquals(AuthState.LoggedIn("u1"), m.authState.value)
    }
}
