package com.tajikmarket.tojikmorket.feature.home

import app.cash.turbine.test
import com.tajikmarket.tojikmorket.core.model.AppError
import com.tajikmarket.tojikmorket.core.model.AppLanguage
import com.tajikmarket.tojikmorket.core.model.ThemeMode
import com.tajikmarket.tojikmorket.core.testing.FakeAuthRepository
import com.tajikmarket.tojikmorket.core.testing.FakeLanguageRepository
import com.tajikmarket.tojikmorket.core.testing.FakeNetworkMonitor
import com.tajikmarket.tojikmorket.core.testing.FakeParcelRepository
import com.tajikmarket.tojikmorket.core.testing.FakeThemeRepository
import com.tajikmarket.tojikmorket.core.testing.TestDispatcherRule
import com.tajikmarket.tojikmorket.core.testing.TestFixtures
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class HomeViewModelTest {
    @get:Rule
    val dispatcherRule = TestDispatcherRule()

    @Test
    fun switchesTabsAndTogglesExpandableCard() =
        runTest {
            val viewModel = createViewModel()
            viewModel.uiState.test {
                expectMostRecentItem()
                viewModel.onToggleExpand(TestFixtures.activeParcel3Days.id)
                assertEquals(TestFixtures.activeParcel3Days.id, expectMostRecentItem().expandedParcelId)

                viewModel.onToggleExpand(TestFixtures.activeParcel3Days.id)
                assertNull(expectMostRecentItem().expandedParcelId)

                viewModel.onTabSelected(HomeTab.HANDED_OVER)
                assertEquals(HomeTab.HANDED_OVER, expectMostRecentItem().selectedTab)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun collapseExpandedParcelClearsExpandedParcelId() =
        runTest {
            val viewModel = createViewModel()
            viewModel.uiState.test {
                expectMostRecentItem()
                viewModel.onToggleExpand(TestFixtures.activeParcel3Days.id)
                assertEquals(TestFixtures.activeParcel3Days.id, expectMostRecentItem().expandedParcelId)

                viewModel.onCollapseExpandedParcel()
                assertNull(expectMostRecentItem().expandedParcelId)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun selectsThemeModeViaThemeRepository() =
        runTest {
            val themeRepo = FakeThemeRepository(ThemeMode.LIGHT)
            val viewModel = createViewModel(themeRepo = themeRepo)

            viewModel.onThemeModeSelected(ThemeMode.DARK)
            assertEquals(ThemeMode.DARK, themeRepo.currentMode)

            viewModel.onThemeModeSelected(ThemeMode.LIGHT)
            assertEquals(ThemeMode.LIGHT, themeRepo.currentMode)

            viewModel.onThemeModeSelected(ThemeMode.SYSTEM)
            assertEquals(ThemeMode.SYSTEM, themeRepo.currentMode)
        }

    @Test
    fun deliverSuccessMovesParcelToHandedOverAndEmitsSnackbar() =
        runTest {
            val parcelRepo =
                FakeParcelRepository(
                    initialParcels = listOf(TestFixtures.activeParcel3Days, TestFixtures.deliveredParcel),
                )
            val viewModel = createViewModel(parcelRepo = parcelRepo)

            viewModel.uiState.test {
                expectMostRecentItem()
                viewModel.onOpenDeliverDialog(TestFixtures.activeParcel3Days)
                viewModel.onPickupCodeChanged("1234")
                viewModel.onConfirmDeliver()

                val updated = expectMostRecentItem()
                assertNull(updated.deliverDialog)
                assertTrue(updated.activeParcels.isEmpty())
                assertEquals(2, updated.handedOverParcels.size)
                assertEquals(
                    HomeSnackbarEvent.Delivered(TestFixtures.activeParcel3Days.trackingCode),
                    updated.snackbarEvent,
                )
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun invalidPickupCodeShowsInlineErrorAndKeepsDialogOpen() =
        runTest {
            val parcelRepo =
                FakeParcelRepository(initialParcels = listOf(TestFixtures.activeParcel3Days)).apply {
                    deliverError = AppError.ApiError(400, "INVALID_PICKUP_CODE", "Wrong pickup code.")
                }
            val viewModel = createViewModel(parcelRepo = parcelRepo)

            viewModel.uiState.test {
                expectMostRecentItem()
                viewModel.onOpenDeliverDialog(TestFixtures.activeParcel3Days)
                viewModel.onPickupCodeChanged("9999")
                viewModel.onConfirmDeliver()

                val dialog = expectMostRecentItem().deliverDialog
                assertNotNull(dialog)
                assertEquals("Wrong pickup code.", dialog?.errorMessage)
                assertFalse(dialog?.isLocked ?: true)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun pickupLockedSetsLockedStateOnDialog() =
        runTest {
            val parcelRepo =
                FakeParcelRepository(initialParcels = listOf(TestFixtures.activeParcel3Days)).apply {
                    deliverError = AppError.ApiError(429, "PICKUP_LOCKED", "Locked after 5 attempts.")
                }
            val viewModel = createViewModel(parcelRepo = parcelRepo)

            viewModel.uiState.test {
                expectMostRecentItem()
                viewModel.onOpenDeliverDialog(TestFixtures.activeParcel3Days)
                viewModel.onPickupCodeChanged("1111")
                viewModel.onConfirmDeliver()

                val dialog = expectMostRecentItem().deliverDialog
                assertTrue(dialog?.isLocked == true)
                assertEquals("Locked after 5 attempts.", dialog?.errorMessage)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun resendOtpStartsCooldownAndBlocksDuplicateCalls() =
        runTest {
            val parcelRepo = FakeParcelRepository(initialParcels = listOf(TestFixtures.activeParcel3Days))
            val viewModel = createViewModel(parcelRepo = parcelRepo)

            viewModel.uiState.test {
                expectMostRecentItem()
                viewModel.onOpenDeliverDialog(TestFixtures.activeParcel3Days)
                viewModel.onResendOtp()

                val state = expectMostRecentItem()
                assertEquals(1, parcelRepo.resendOtpCallCount)
                assertEquals(120, state.deliverDialog?.resendCooldownSeconds)
                assertEquals(HomeSnackbarEvent.OtpResent, state.snackbarEvent)

                viewModel.onResendOtp()
                assertEquals(1, parcelRepo.resendOtpCallCount)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun logoutCallsAuthRepositoryAndClosesOverlays() =
        runTest {
            val authRepo = FakeAuthRepository()
            val viewModel = createViewModel(authRepo = authRepo)

            viewModel.uiState.test {
                expectMostRecentItem()
                viewModel.onOpenSettingsSheet()
                assertTrue(expectMostRecentItem().showSettingsSheet)

                viewModel.onDismissSettingsSheet()
                assertFalse(expectMostRecentItem().showSettingsSheet)

                viewModel.onOpenSettingsSheet()
                assertTrue(expectMostRecentItem().showSettingsSheet)

                viewModel.onLogout()
                assertEquals(1, authRepo.logoutCallCount)
                assertFalse(expectMostRecentItem().showSettingsSheet)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun selectsLanguageViaLanguageRepository() =
        runTest {
            val languageRepo = FakeLanguageRepository()
            val viewModel = createViewModel(languageRepo = languageRepo)

            viewModel.uiState.test {
                assertEquals(AppLanguage.TAJIK, expectMostRecentItem().appLanguage)

                viewModel.onLanguageSelected(AppLanguage.ENGLISH)
                assertEquals(AppLanguage.ENGLISH, expectMostRecentItem().appLanguage)
                assertEquals(AppLanguage.ENGLISH, languageRepo.currentLanguage)
                cancelAndIgnoreRemainingEvents()
            }
        }

    private fun createViewModel(
        parcelRepo: FakeParcelRepository = FakeParcelRepository(listOf(TestFixtures.activeParcel3Days)),
        authRepo: FakeAuthRepository = FakeAuthRepository(),
        themeRepo: FakeThemeRepository = FakeThemeRepository(),
        languageRepo: FakeLanguageRepository = FakeLanguageRepository(),
        networkMonitor: FakeNetworkMonitor = FakeNetworkMonitor(true),
    ): HomeViewModel = HomeViewModel(parcelRepo, authRepo, themeRepo, languageRepo, networkMonitor)
}
