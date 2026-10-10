package com.waka.comic.feature.auth.domain

import com.waka.comic.core.common.AppError
import com.waka.comic.core.common.Resource
import com.waka.comic.core.session.AuthState
import com.waka.comic.core.session.AuthTokens
import com.waka.comic.core.session.SessionCleaner
import com.waka.comic.core.session.SessionManagerImpl
import com.waka.comic.feature.auth.domain.model.UserProfile
import com.waka.comic.feature.auth.domain.repository.AuthRepository
import com.waka.comic.feature.auth.domain.usecase.LoginFieldError
import com.waka.comic.feature.auth.domain.usecase.LoginUseCase
import com.waka.comic.testutil.FakeSessionStorage
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Dùng `SessionManagerImpl` thật (storage giả, repository mock) để kiểm tra luồng end-to-end của use case. */
class LoginUseCaseTest {

    private val repo = mockk<AuthRepository>()
    private val manager = SessionManagerImpl(FakeSessionStorage(), mockk<SessionCleaner>(relaxed = true), repo)
    private val useCase = LoginUseCase(manager)

    // ---------- validate (PBI-01 v6: chỉ bắt buộc không để trống, không áp độ dài) ----------

    @Test
    fun `validate rejects blank username`() {
        val v = useCase.validate("   ", "password1")
        assertEquals(LoginFieldError.UsernameEmpty, v.username)
        assertNull(v.password)
    }

    @Test
    fun `validate rejects empty password`() {
        val v = useCase.validate("alice", "")
        assertNull(v.username)
        assertEquals(LoginFieldError.PasswordEmpty, v.password)
    }

    @Test
    fun `validate does not impose any length limit`() {
        assertTrue(useCase.validate("a", "1").isValid)
        assertTrue(useCase.validate("a".repeat(500), "p".repeat(5000)).isValid)
    }

    @Test
    fun `validate accepts an email, spaces inside the password and emoji`() {
        assertTrue(useCase.validate("alice@example.com", "p a s s 😀").isValid)
    }

    @Test
    fun `password made only of spaces is not empty`() {
        assertTrue(useCase.validate("alice", "   ").isValid)
    }

    // ---------- invoke ----------

    @Test
    fun `invalid input never reaches the api`() = runTest {
        val result = useCase("", "")

        assertEquals(Resource.Error(AppError.InvalidInput), result)
        coVerify(exactly = 0) { repo.login(any(), any()) }
    }

    @Test
    fun `login ok trims the username but not the password`() = runTest {
        coEvery { repo.login("alice", "  pw ") } returns Resource.Success(AuthTokens("a1", "r1"))
        coEvery { repo.getMe() } returns Resource.Success(UserProfile("u1", "alice"))

        val result = useCase("  alice  ", "  pw ")

        assertEquals(Resource.Success(Unit), result)
        assertEquals(AuthState.LoggedIn("u1"), manager.authState.value)
    }

    @Test
    fun `wrong credentials return InvalidCredentials and stay signed out`() = runTest {
        coEvery { repo.login(any(), any()) } returns Resource.Error(AppError.InvalidCredentials)

        val result = useCase("alice", "password1")

        assertEquals(Resource.Error(AppError.InvalidCredentials), result)
        assertTrue(manager.authState.value !is AuthState.LoggedIn)
    }

    @Test
    fun `client config error is passed through`() = runTest {
        coEvery { repo.login(any(), any()) } returns Resource.Error(AppError.ClientConfig)

        assertEquals(Resource.Error(AppError.ClientConfig), useCase("alice", "password1"))
    }

    @Test
    fun `login succeeds even when user me fails`() = runTest {
        coEvery { repo.login(any(), any()) } returns Resource.Success(AuthTokens("a1", "r1"))
        coEvery { repo.getMe() } returns Resource.Error(AppError.Network)

        val result = useCase("alice", "password1")

        assertEquals(Resource.Success(Unit), result)
        assertEquals(AuthState.LoggedIn(null), manager.authState.value)
    }
}
