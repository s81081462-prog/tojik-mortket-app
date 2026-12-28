package com.tajikmarket.tojikmorket

import app.cash.turbine.test
import com.tajikmarket.tojikmorket.core.model.AppLanguage
import com.tajikmarket.tojikmorket.core.model.ThemeMode
import com.tajikmarket.tojikmorket.core.model.UserSession
import com.tajikmarket.tojikmorket.core.testing.FakeAuthRepository
import com.tajikmarket.tojikmorket.core.testing.FakeLanguageRepository
import com.tajikmarket.tojikmorket.core.testing.FakeThemeRepository
import com.tajikmarket.tojikmorket.core.testing.TestDispatcherRule
import com.tajikmarket.tojikmorket.core.testing.TestFixtures
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class MainActivityViewModelTest {
    @get:Rule
    val dispatcherRule = TestDispatcherRule()

    @Test
    fun emitsUnauthenticatedStateThemeModeDefaultLanguageAndSplash() =
        runTest {
            val authRepo = FakeAuthRepository()
            val themeRepo = FakeThemeRepository(ThemeMode.LIGHT)
            val languageRepo = FakeLanguageRepository()
            val viewModel = MainActivityViewModel(authRepo, themeRepo, languageRepo)

            viewModel.uiState.test {
                val state = expectMostRecentItem()
                assertTrue(state is MainActivityUiState.Success)
                state as MainActivityUiState.Success
                assertEquals(false, state.isAuthenticated)
                assertEquals(ThemeMode.LIGHT, state.themeMode)
                assertEquals(AppLanguage.TAJIK, state.appLanguage)
                assertTrue(state.showSplash)
                assertEquals(0, authRepo.refreshProfileCallCount)

                themeRepo.setThemeMode(ThemeMode.DARK)
                val updatedTheme = awaitItem() as MainActivityUiState.Success
                assertEquals(ThemeMode.DARK, updatedTheme.themeMode)

                viewModel.onLanguageSelected(AppLanguage.ENGLISH)
                val updatedLanguage = awaitItem() as MainActivityUiState.Success
                assertEquals(AppLanguage.ENGLISH, updatedLanguage.appLanguage)
                assertEquals(AppLanguage.ENGLISH, languageRepo.currentLanguage)

                viewModel.onSplashFinished()
                val afterSplash = awaitItem() as MainActivityUiState.Success
                assertFalse(afterSplash.showSplash)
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
            val languageRepo = FakeLanguageRepository()
            val viewModel = MainActivityViewModel(authRepo, themeRepo, languageRepo)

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
