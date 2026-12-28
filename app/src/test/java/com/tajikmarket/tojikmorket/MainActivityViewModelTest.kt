package com.tajikmarket.tojikmorket

import app.cash.turbine.test
import com.tajikmarket.tojikmorket.core.model.ThemeMode
import com.tajikmarket.tojikmorket.core.model.UserSession
import com.tajikmarket.tojikmorket.core.testing.FakeAuthRepository
import com.tajikmarket.tojikmorket.core.testing.FakeThemeRepository
import com.tajikmarket.tojikmorket.core.testing.TestDispatcherRule
import com.tajikmarket.tojikmorket.core.testing.TestFixtures
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class MainActivityViewModelTest {
    @get:Rule
    val dispatcherRule = TestDispatcherRule()

    @Test
    fun emitsUnauthenticatedStateAndThemeMode() =
        runTest {
            val authRepo = FakeAuthRepository()
            val themeRepo = FakeThemeRepository(ThemeMode.LIGHT)
            val viewModel = MainActivityViewModel(authRepo, themeRepo)

            viewModel.uiState.test {
                val state = expectMostRecentItem()
                assertTrue(state is MainActivityUiState.Success)
                state as MainActivityUiState.Success
                assertEquals(false, state.isAuthenticated)
                assertEquals(ThemeMode.LIGHT, state.themeMode)
                assertEquals(0, authRepo.refreshProfileCallCount)

                themeRepo.setThemeMode(ThemeMode.DARK)
                val updated = awaitItem() as MainActivityUiState.Success
                assertEquals(ThemeMode.DARK, updated.themeMode)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun refreshesProfileOnceWhenAuthenticated() =
        runTest {
            val authRepo =
                FakeAuthRepository(
                    initialSession =
                        UserSession(
                            isAuthenticated = true,
                            keeperProfile = TestFixtures.sampleKeeperProfile,
                            themeMode = ThemeMode.DARK,
                            cachedDailyStorageFee = 10.0,
                            cachedCurrency = "TJS",
                        ),
                )
            val themeRepo = FakeThemeRepository(ThemeMode.DARK)
            val viewModel = MainActivityViewModel(authRepo, themeRepo)

            viewModel.uiState.test {
                val state = expectMostRecentItem() as MainActivityUiState.Success
                assertTrue(state.isAuthenticated)
                assertEquals(1, authRepo.refreshProfileCallCount)

                themeRepo.setThemeMode(ThemeMode.LIGHT)
                awaitItem()
                assertEquals(1, authRepo.refreshProfileCallCount)
                cancelAndIgnoreRemainingEvents()
            }
        }
}
