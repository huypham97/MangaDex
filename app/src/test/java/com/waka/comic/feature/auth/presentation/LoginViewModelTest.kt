package com.waka.comic.feature.auth.presentation

import app.cash.turbine.test
import com.waka.comic.core.common.AppError
import com.waka.comic.core.common.Resource
import com.waka.comic.core.session.SessionManager
import com.waka.comic.feature.auth.domain.usecase.LoginFieldError
import com.waka.comic.feature.auth.domain.usecase.LoginUseCase
import com.waka.comic.feature.auth.presentation.login.LoginEvent
import com.waka.comic.feature.auth.presentation.login.LoginViewModel
import com.waka.comic.testutil.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule(StandardTestDispatcher())

    private val sessionManager = mockk<SessionManager>()
    private fun viewModel() = LoginViewModel(LoginUseCase(sessionManager))

    @Test
    fun `submit with empty password shows field error and does not call login`() = runTest {
        val vm = viewModel()
        vm.onUsernameChange("alice")

        vm.onSubmit()
        advanceUntilIdle()

        assertEquals(LoginFieldError.PasswordEmpty, vm.uiState.value.fieldError)
        assertFalse(vm.uiState.value.isSubmitting)
        coVerify(exactly = 0) { sessionManager.login(any(), any()) }
    }

    @Test
    fun `submit with empty username shows field error`() = runTest {
        val vm = viewModel()
        vm.onPasswordChange("password1")

        vm.onSubmit()

        assertEquals(LoginFieldError.UsernameEmpty, vm.uiState.value.fieldError)
    }

    @Test
    fun `double tap sends only one login request`() = runTest {
        val gate = CompletableDeferred<Unit>()
        coEvery { sessionManager.login(any(), any()) } coAnswers {
            gate.await()
            Resource.Success(Unit)
        }
        val vm = viewModel()
        vm.onUsernameChange("alice")
        vm.onPasswordChange("password1")

        vm.onSubmit()
        vm.onSubmit()
        advanceUntilIdle()
        assertTrue(vm.uiState.value.isSubmitting)

        gate.complete(Unit)
        advanceUntilIdle()

        coVerify(exactly = 1) { sessionManager.login("alice", "password1") }
        assertFalse(vm.uiState.value.isSubmitting)
    }

    @Test
    fun `success emits event once and clears the password from state`() = runTest {
        coEvery { sessionManager.login(any(), any()) } returns Resource.Success(Unit)
        val vm = viewModel()
        vm.onUsernameChange("alice")
        vm.onPasswordChange("password1")

        vm.events.test {
            vm.onSubmit()
            advanceUntilIdle()
            assertEquals(LoginEvent.Success, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
        assertEquals("", vm.uiState.value.password)
    }

    @Test
    fun `failure keeps the username, clears the password and shows the error`() = runTest {
        coEvery { sessionManager.login(any(), any()) } returns Resource.Error(AppError.InvalidCredentials)
        val vm = viewModel()
        vm.onUsernameChange("alice")
        vm.onPasswordChange("password1")

        vm.onSubmit()
        advanceUntilIdle()

        val state = vm.uiState.value
        assertEquals(AppError.InvalidCredentials, state.submitError)
        assertEquals("alice", state.username)
        assertEquals("", state.password)
        assertFalse(state.isSubmitting)
    }

    @Test
    fun `typing clears the previous errors`() = runTest {
        coEvery { sessionManager.login(any(), any()) } returns Resource.Error(AppError.Network)
        val vm = viewModel()
        vm.onUsernameChange("alice")
        vm.onPasswordChange("password1")
        vm.onSubmit()
        advanceUntilIdle()

        vm.onPasswordChange("x")

        assertNull(vm.uiState.value.submitError)
        assertNull(vm.uiState.value.fieldError)
    }
}
