package com.tajikmarket.tojikmorket

import androidx.activity.OnBackPressedDispatcher
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navOptions
import com.tajikmarket.tojikmorket.core.designsystem.theme.ProvideAppLanguage
import com.tajikmarket.tojikmorket.core.designsystem.theme.TojikMorketTheme
import com.tajikmarket.tojikmorket.core.model.AppLanguage
import com.tajikmarket.tojikmorket.core.model.ThemeMode
import com.tajikmarket.tojikmorket.core.testing.FakeAuthRepository
import com.tajikmarket.tojikmorket.core.testing.FakeIdempotencyKeyGenerator
import com.tajikmarket.tojikmorket.core.testing.FakeImageCompressor
import com.tajikmarket.tojikmorket.core.testing.FakeLanguageRepository
import com.tajikmarket.tojikmorket.core.testing.FakeNetworkMonitor
import com.tajikmarket.tojikmorket.core.testing.FakeParcelRepository
import com.tajikmarket.tojikmorket.core.testing.FakeThemeRepository
import com.tajikmarket.tojikmorket.core.testing.TestFixtures
import com.tajikmarket.tojikmorket.feature.additem.AddItemRoute
import com.tajikmarket.tojikmorket.feature.additem.AddItemViewModel
import com.tajikmarket.tojikmorket.feature.additem.navigation.AddItemNavRoute
import com.tajikmarket.tojikmorket.feature.auth.LoginRoute
import com.tajikmarket.tojikmorket.feature.auth.LoginViewModel
import com.tajikmarket.tojikmorket.feature.auth.navigation.LoginNavRoute
import com.tajikmarket.tojikmorket.feature.home.HomeRoute
import com.tajikmarket.tojikmorket.feature.home.HomeViewModel
import com.tajikmarket.tojikmorket.feature.home.navigation.ADDED_TRACKING_CODE_KEY
import com.tajikmarket.tojikmorket.feature.home.navigation.HomeNavRoute
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowTrace
import java.time.Instant
import java.time.temporal.ChronoUnit

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h915dp-xxhdpi")
class TojikMorketJourneyTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Before
    fun setUp() {
        ShadowTrace.setEnabled(false)
    }

    @Test
    fun loginScreenSwitchesLanguageWithTopEndIcon() {
        val languageRepo = FakeLanguageRepository()
        setJourneyContent(
            initialAuthenticated = false,
            languageRepo = languageRepo,
        )

        composeRule.onNodeWithText("Ворид шудан").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Иваз кардани забон").performClick()
        composeRule.onNodeWithText("English").performClick()
        composeRule.waitForIdle()

        assertEquals(AppLanguage.ENGLISH, languageRepo.currentLanguage)
        composeRule.onNodeWithText("Sign in").assertIsDisplayed()
    }

    @Test
    fun unauthenticatedLaunchLogsInAndNavigatesToHome() {
        setJourneyContent(initialAuthenticated = false)

        composeRule.onNodeWithText("Рақами телефон").performTextInput("900000001")
        composeRule.onNodeWithText("Рамз").performTextInput("secret")
        composeRule.onNodeWithText("Ворид шудан").performClick()

        composeRule.onNodeWithText("Фаъол").assertIsDisplayed()
        composeRule.onNodeWithText("PK-74291038").assertIsDisplayed()
    }

    @Test
    fun settingsSheetChangesThemeLanguageAndShowsAppVersion() {
        val themeRepo = FakeThemeRepository(ThemeMode.LIGHT)
        val languageRepo = FakeLanguageRepository()
        setJourneyContent(
            initialAuthenticated = true,
            themeRepo = themeRepo,
            languageRepo = languageRepo,
        )

        composeRule.onNodeWithContentDescription("Танзимот").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Версияи 1.0.0-demo").assertIsDisplayed()
        composeRule.onNodeWithText("Торик").performClick()
        composeRule.waitForIdle()
        assertEquals(ThemeMode.DARK, themeRepo.currentMode)

        composeRule.onNodeWithText("English").performClick()
        composeRule.waitForIdle()
        assertEquals(AppLanguage.ENGLISH, languageRepo.currentLanguage)
        composeRule.onNodeWithText("Settings").assertIsDisplayed()
        composeRule.onNodeWithText("Version 1.0.0-demo").assertIsDisplayed()
    }

    @Test
    fun expandingActiveCardRevealsDetailsCostAndDeliveredButton() {
        setJourneyContent(initialAuthenticated = true)

        assertTrue(
            composeRule.onAllNodesWithContentDescription("Профили нигаҳдоранда").fetchSemanticsNodes().isEmpty(),
        )
        composeRule.onNodeWithText("3 рӯз").assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithText("3 рӯз · 30 TJS").fetchSemanticsNodes().isEmpty())

        composeRule.onNodeWithText("PK-74291038").performClick()

        composeRule.onNodeWithText("Farrukh Rahimov").assertIsDisplayed()
        composeRule.onNodeWithText("+992935551122").assertIsDisplayed()
        composeRule.onNodeWithText("Қабул шуд").assertIsDisplayed()
        composeRule.onNodeWithText("Дар нигаҳдорӣ").assertIsDisplayed()
        composeRule.onNodeWithText("Ҳаққи нигаҳдорӣ: 30 TJS").assertIsDisplayed()
        assertTrue(
            composeRule.onAllNodesWithText("3 рӯз × 10 TJS/рӯз = 30 TJS").fetchSemanticsNodes().isEmpty(),
        )
        composeRule.onNodeWithText("Супорида шуд").assertIsDisplayed()
    }

    @Test
    fun backPressCollapsesExpandedCardWithoutLeavingHome() {
        var backDispatcher: OnBackPressedDispatcher? = null
        setJourneyContent(
            initialAuthenticated = true,
            onBackDispatcherReady = { backDispatcher = it },
        )

        composeRule.onNodeWithText("PK-74291038").performClick()
        composeRule.onNodeWithText("Супорида шуд").assertIsDisplayed()

        composeRule.runOnIdle {
            checkNotNull(backDispatcher).onBackPressed()
        }
        composeRule.waitForIdle()

        assertTrue(composeRule.onAllNodesWithText("Супорида шуд").fetchSemanticsNodes().isEmpty())
        composeRule.onNodeWithText("Фаъол").assertIsDisplayed()
        composeRule.onNodeWithText("PK-74291038").assertIsDisplayed()
    }

    @Test
    fun expandingLowerCardScrollsItToFirstVisibleItem() {
        val parcels =
            (1..10).map { index ->
                val padded = index.toString().padStart(2, '0')
                TestFixtures.activeParcel3Days.copy(
                    id = "p-$index",
                    trackingCode = "PK-SCROLL-$padded",
                    imageUrl = "",
                )
            }
        setJourneyContent(
            initialAuthenticated = true,
            parcelRepo = FakeParcelRepository(initialParcels = parcels),
        )

        val topBefore =
            composeRule
                .onNodeWithText("PK-SCROLL-05")
                .fetchSemanticsNode()
                .boundsInRoot.top
        composeRule.onNodeWithText("PK-SCROLL-05").performClick()
        composeRule.mainClock.advanceTimeBy(600L)
        composeRule.waitForIdle()

        val topAfter =
            composeRule
                .onNodeWithText("PK-SCROLL-05")
                .fetchSemanticsNode()
                .boundsInRoot.top
        assertTrue(
            "Expected PK-SCROLL-05 to scroll upward (before=$topBefore, after=$topAfter)",
            topAfter < topBefore,
        )
        composeRule.onNodeWithText("Супорида шуд").assertIsDisplayed()
    }

    @Test
    fun homeListSeparatesItemsWithRelativeDateHeaders() {
        val now = Instant.now()
        val parcelRepo =
            FakeParcelRepository(
                initialParcels =
                    listOf(
                        TestFixtures.activeParcel1Day.copy(
                            id = "p-1d",
                            trackingCode = "PK-DAY1",
                            imageUrl = "",
                            createdAt = now.minus(1, ChronoUnit.DAYS).toString(),
                        ),
                        TestFixtures.activeParcel3Days.copy(
                            id = "p-3d",
                            trackingCode = "PK-DAY3",
                            imageUrl = "",
                            createdAt = now.minus(3, ChronoUnit.DAYS).toString(),
                        ),
                        TestFixtures.activeParcel3Days.copy(
                            id = "p-7d",
                            trackingCode = "PK-WEEK1",
                            imageUrl = "",
                            storageDays = 7,
                            createdAt = now.minus(7, ChronoUnit.DAYS).toString(),
                        ),
                    ),
            )
        setJourneyContent(initialAuthenticated = true, parcelRepo = parcelRepo)

        composeRule.onNodeWithText("1 рӯз пеш").assertIsDisplayed()
        composeRule.onNodeWithText("3 рӯз пеш").assertIsDisplayed()
        composeRule.onNodeWithText("1 ҳафта пеш").assertIsDisplayed()
    }

    @Test
    fun deliveringItemShowsCalculatedFeeAndMovesToHandedOver() {
        setJourneyContent(initialAuthenticated = true)

        composeRule.onNodeWithText("PK-74291038").performClick()
        composeRule.onNodeWithText("Супорида шуд").performClick()

        composeRule.onNodeWithText("Тасдиқи супоридан").assertIsDisplayed()
        composeRule.onNode(hasText("Аз Madina Saidova маблағи 30 TJS", substring = true)).assertIsDisplayed()
        composeRule.onNodeWithText("Коди 4-рақамаи гирифтан").performTextInput("1234")
        composeRule.onNodeWithText("Тасдиқ кардан").performClick()

        composeRule.waitUntil(timeoutMillis = 3_000L) {
            composeRule.onAllNodesWithText("Тасдиқи супоридан").fetchSemanticsNodes().isEmpty()
        }
        composeRule.onNodeWithText("Супоридашуда").performClick()
        composeRule.onNodeWithText("PK-74291038").assertIsDisplayed()
    }

    @Test
    fun addItemValidatesEmptyFieldsAndSubmitsBackToActiveList() {
        val parcelRepo =
            FakeParcelRepository(
                initialParcels =
                    listOf(
                        TestFixtures.activeParcel3Days.copy(imageUrl = ""),
                        TestFixtures.deliveredParcel.copy(imageUrl = ""),
                    ),
            ).apply {
                nextCreatedTrackingCode = "PK-NEW12345"
            }
        val addItemViewModel =
            AddItemViewModel(
                parcelRepository = parcelRepo,
                imageCompressor = FakeImageCompressor(),
                idempotencyKeyGenerator = FakeIdempotencyKeyGenerator(),
            )
        setJourneyContent(
            initialAuthenticated = true,
            parcelRepo = parcelRepo,
            addItemViewModel = addItemViewModel,
        )

        composeRule.onNodeWithContentDescription("Илова кардани мол").performClick()
        val submitButton = hasText("Илова кардани мол") and hasClickAction()
        composeRule.onNode(submitButton).performScrollTo().performClick()
        composeRule.onNodeWithText("Сурати молро илова кунед").assertIsDisplayed()

        addItemViewModel.onPhotoSelected("file:///tmp/demo.jpg")
        composeRule.onNodeWithText("Номи мол (ихтиёрӣ)").performScrollTo().performTextInput("MacBook Air")
        composeRule.onNodeWithText("Номи фиристанда").performScrollTo().performTextInput("Sender Test")
        composeRule.onNodeWithText("Телефони фиристанда").performScrollTo().performTextInput("901112233")
        composeRule.onNodeWithText("Номи гиранда").performScrollTo().performTextInput("Receiver Test")
        composeRule.onNodeWithText("Телефони гиранда").performScrollTo().performTextInput("935554433")
        composeRule.onNode(submitButton).performScrollTo().performClick()

        composeRule.waitUntil(timeoutMillis = 3_000L) {
            composeRule.onAllNodesWithText("PK-NEW12345").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("PK-NEW12345").assertIsDisplayed()
    }

    private fun setJourneyContent(
        initialAuthenticated: Boolean,
        authRepo: FakeAuthRepository = FakeAuthRepository(),
        parcelRepo: FakeParcelRepository =
            FakeParcelRepository(
                initialParcels =
                    listOf(
                        TestFixtures.activeParcel3Days.copy(imageUrl = ""),
                        TestFixtures.deliveredParcel.copy(imageUrl = ""),
                    ),
            ),
        themeRepo: FakeThemeRepository = FakeThemeRepository(ThemeMode.LIGHT),
        languageRepo: FakeLanguageRepository = FakeLanguageRepository(),
        networkMonitor: FakeNetworkMonitor = FakeNetworkMonitor(true),
        onBackDispatcherReady: ((OnBackPressedDispatcher) -> Unit)? = null,
        addItemViewModel: AddItemViewModel =
            AddItemViewModel(
                parcelRepository = parcelRepo,
                imageCompressor = FakeImageCompressor(),
                idempotencyKeyGenerator = FakeIdempotencyKeyGenerator(),
            ),
    ) {
        composeRule.setContent {
            val mode by themeRepo.themeModeFlow.collectAsStateWithLifecycle(initialValue = ThemeMode.LIGHT)
            val language by languageRepo.appLanguageFlow.collectAsStateWithLifecycle(
                initialValue = languageRepo.currentLanguage,
            )
            val owner = LocalOnBackPressedDispatcherOwner.current
            SideEffect {
                owner?.onBackPressedDispatcher?.let { dispatcher ->
                    onBackDispatcherReady?.invoke(dispatcher)
                }
            }

            ProvideAppLanguage(language = language) {
                TojikMorketTheme(darkTheme = mode == ThemeMode.DARK) {
                    JourneyNavHost(
                        initialAuthenticated = initialAuthenticated,
                        authRepo = authRepo,
                        parcelRepo = parcelRepo,
                        themeRepo = themeRepo,
                        languageRepo = languageRepo,
                        networkMonitor = networkMonitor,
                        addItemViewModel = addItemViewModel,
                    )
                }
            }
        }
    }
}

@Composable
private fun JourneyNavHost(
    initialAuthenticated: Boolean,
    authRepo: FakeAuthRepository,
    parcelRepo: FakeParcelRepository,
    themeRepo: FakeThemeRepository,
    languageRepo: FakeLanguageRepository,
    networkMonitor: FakeNetworkMonitor,
    addItemViewModel: AddItemViewModel,
) {
    val navController = rememberNavController()
    val loginViewModel = remember { LoginViewModel(authRepo, languageRepo) }
    val homeViewModel = remember { HomeViewModel(parcelRepo, authRepo, themeRepo, languageRepo, networkMonitor) }

    NavHost(
        navController = navController,
        startDestination = if (initialAuthenticated) HomeNavRoute else LoginNavRoute,
    ) {
        composable<LoginNavRoute> {
            LoginRoute(
                onLoginSuccess = {
                    val options =
                        navOptions {
                            popUpTo(LoginNavRoute) { inclusive = true }
                            launchSingleTop = true
                        }
                    navController.navigate(HomeNavRoute, options)
                },
                viewModel = loginViewModel,
            )
        }
        composable<HomeNavRoute> { backStackEntry ->
            val addedCode by backStackEntry.savedStateHandle
                .getStateFlow<String?>(ADDED_TRACKING_CODE_KEY, null)
                .collectAsStateWithLifecycle()
            HomeRoute(
                onNavigateToAddItem = { navController.navigate(AddItemNavRoute) },
                addedTrackingCode = addedCode,
                onAddedTrackingCodeConsumed = {
                    backStackEntry.savedStateHandle[ADDED_TRACKING_CODE_KEY] = null
                },
                viewModel = homeViewModel,
            )
        }
        composable<AddItemNavRoute> {
            AddItemRoute(
                onNavigateBack = { navController.popBackStack() },
                onItemAdded = { trackingCode ->
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set(ADDED_TRACKING_CODE_KEY, trackingCode)
                    navController.popBackStack()
                },
                viewModel = addItemViewModel,
            )
        }
    }
}
