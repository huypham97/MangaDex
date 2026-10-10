package com.waka.comic.feature.auth.domain

import com.waka.comic.core.common.Resource
import com.waka.comic.core.session.AuthState
import com.waka.comic.core.session.AuthTokens
import com.waka.comic.core.session.SessionCleaner
import com.waka.comic.core.session.SessionManagerImpl
import com.waka.comic.feature.auth.domain.model.UserProfile
import com.waka.comic.feature.auth.domain.repository.AuthRepository
import com.waka.comic.feature.auth.domain.usecase.LogoutUseCase
import com.waka.comic.testutil.FakeSessionStorage
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

/** Logout (PBI-07 v6) chỉ xoá local: không có API logout nên không còn nhánh 503/mất mạng. */
class LogoutUseCaseTest {

    private val repo = mockk<AuthRepository>()
    private val cleaner = mockk<SessionCleaner>(relaxed = true)
    private val manager = SessionManagerImpl(FakeSessionStorage(), cleaner, repo)
    private val useCase = LogoutUseCase(manager)

    private suspend fun signIn() {
        coEvery { repo.login(any(), any()) } returns Resource.Success(AuthTokens("a1", "r1"))
        coEvery { repo.getMe() } returns Resource.Success(UserProfile("u1", "alice"))
        manager.login("alice", "password1")
    }

    @Test
    fun `logout succeeds, clears local data and signs out`() = runTest {
        signIn()

        assertEquals(Resource.Success(Unit), useCase())

        assertEquals(AuthState.LoggedOut, manager.authState.value)
        coVerify(exactly = 1) { cleaner.clear() }
    }

    @Test
    fun `logout still succeeds when the user profile was never loaded`() = runTest {
        coEvery { repo.login(any(), any()) } returns Resource.Success(AuthTokens("a1", "r1"))
        coEvery { repo.getMe() } returns Resource.Error(com.waka.comic.core.common.AppError.Network)
        manager.login("alice", "password1")

        assertEquals(Resource.Success(Unit), useCase())

        assertEquals(AuthState.LoggedOut, manager.authState.value)
    }
}
