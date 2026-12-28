package com.tajikmarket.tojikmorket.feature.auth

import app.cash.turbine.test
import com.tajikmarket.tojikmorket.core.testing.FakeAuthRepository
import com.tajikmarket.tojikmorket.core.testing.TestDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class LoginViewModelTest {
    @get:Rule
    val dispatcherRule = TestDispatcherRule()

    @Test
    fun submitWithEmptyFieldsShowsRequiredErrors() =
        runTest {
            val viewModel = LoginViewModel(FakeAuthRepository())
            viewModel.uiState.test {
                awaitItem()
                viewModel.onSubmit()
                val state = awaitItem()
                assertEquals(LoginFieldError.REQUIRED, state.phoneError)
                assertEquals(LoginFieldError.REQUIRED, state.passwordError)
                assertFalse(state.loginSucceeded)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun submitWithInvalidPhoneShowsInvalidPhoneError() =
        runTest {
            val authRepo = FakeAuthRepository()
            val viewModel = LoginViewModel(authRepo)
            viewModel.uiState.test {
                awaitItem()
                viewModel.onPhoneChanged("12345")
                awaitItem()
                viewModel.onPasswordChanged("secret")
                awaitItem()
                viewModel.onSubmit()
                val state = awaitItem()
                assertEquals(LoginFieldError.INVALID_PHONE, state.phoneError)
                assertNull(state.passwordError)
                assertNull(authRepo.lastLoginPhone)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun submitWithValidCredentialsNormalizesPhoneAndEmitsSuccess() =
        runTest {
            val authRepo = FakeAuthRepository()
            val viewModel = LoginViewModel(authRepo)
            viewModel.uiState.test {
                awaitItem()
                viewModel.onPhoneChanged("+992 90-000-00-01")
                awaitItem()
                viewModel.onPasswordChanged("secret")
                awaitItem()
                viewModel.onSubmit()
                val successState = expectMostRecentItem()
                assertTrue(successState.loginSucceeded)
                assertFalse(successState.isLoading)
                assertEquals("992900000001", authRepo.lastLoginPhone)
                assertEquals("secret", authRepo.lastLoginPassword)

                viewModel.onLoginSuccessConsumed()
                assertFalse(awaitItem().loginSucceeded)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun submitWithWrongPasswordShowsErrorBanner() =
        runTest {
            val authRepo =
                FakeAuthRepository().apply {
                    loginResult = FakeAuthRepository.invalidCredentialsError()
                }
            val viewModel = LoginViewModel(authRepo)
            viewModel.uiState.test {
                awaitItem()
                viewModel.onPhoneChanged("900000001")
                awaitItem()
                viewModel.onPasswordChanged("wrong")
                awaitItem()
                viewModel.onSubmit()
                val errorState = expectMostRecentItem()
                assertFalse(errorState.loginSucceeded)
                assertFalse(errorState.isLoading)
                assertEquals("Invalid phone number or password.", errorState.errorMessage)
                cancelAndIgnoreRemainingEvents()
            }
        }
}
