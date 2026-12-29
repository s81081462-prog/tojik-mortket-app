package com.tajikmarket.tojikmorket

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.espresso.Espresso
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test

private const val UI_TIMEOUT_MS = 5_000L

@HiltAndroidTest
class TojikMorketEndToEndTest {
    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun setUp() {
        hiltRule.inject()
    }

    @Test
    fun loginLanguageSwitchSettingsSheetExpandDeliverAndOpenAddItemValidation() {
        // 0. Wait for Splash Screen to auto-advance to Login (defaults to Tajik)
        composeRule.waitUntil(UI_TIMEOUT_MS) {
            composeRule.onAllNodesWithText("Ворид шудан").fetchSemanticsNodes().isNotEmpty()
        }

        // 1. Switch language on Login screen (Tajik -> English -> Tajik)
        composeRule.onNodeWithContentDescription("Иваз кардани забон").performClick()
        composeRule.onNodeWithText("English").performClick()
        composeRule.onNodeWithText("Sign in").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Change language").performClick()
        composeRule.onNodeWithText("Тоҷикӣ").performClick()
        composeRule.onNodeWithText("Ворид шудан").assertIsDisplayed()

        // 2. Log in -> Home
        composeRule.onNodeWithText("Рақами телефон").performTextInput("900000001")
        composeRule.onNodeWithText("Рамз").performTextInput("demo123")
        composeRule.onNodeWithText("Ворид шудан").performClick()

        composeRule.waitUntil(UI_TIMEOUT_MS) {
            composeRule.onAllNodesWithText("Фаъол").fetchSemanticsNodes().isNotEmpty()
        }

        // 3. Open Settings sheet, verify app version, switch theme to dark, and dismiss
        composeRule.onNodeWithContentDescription("Танзимот").performClick()
        composeRule.onNode(hasText("Версияи ", substring = true)).assertIsDisplayed()
        composeRule.onNodeWithText("Торик").performClick()
        Espresso.pressBack()
        composeRule.waitUntil(UI_TIMEOUT_MS) {
            composeRule.onAllNodesWithText("Фаъол").fetchSemanticsNodes().isNotEmpty()
        }

        // 4. Expand active card and verify details + Delivered button
        composeRule.waitUntil(UI_TIMEOUT_MS) {
            composeRule.onAllNodesWithText("PK-74291038").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("PK-74291038").performClick()
        composeRule.onNodeWithText("Farrukh Rahimov").assertIsDisplayed()
        composeRule.onNodeWithText("Супорида шуд").assertIsDisplayed()

        // 5. Deliver with demo pickup code "1234"
        composeRule.onNodeWithText("Супорида шуд").performClick()
        composeRule.onNodeWithText("Тасдиқи супоридан").assertIsDisplayed()
        composeRule.onNodeWithText("Коди 4-рақамаи гирифтан").performTextInput("1234")
        composeRule.onNodeWithText("Тасдиқ кардан").performClick()
        composeRule.waitUntil(UI_TIMEOUT_MS) {
            composeRule.onAllNodesWithText("Тасдиқи супоридан").fetchSemanticsNodes().isEmpty()
        }
        composeRule.onNodeWithText("Супоридашуда").performClick()
        composeRule.onNodeWithText("PK-74291038").assertIsDisplayed()

        // 6. Open Add Item screen via FAB and validate required fields
        composeRule.onNodeWithContentDescription("Илова кардани мол").performClick()
        composeRule.onNode(hasText("Илова кардани мол") and hasClickAction()).performScrollTo().performClick()
        composeRule.onNodeWithText("Сурати молро илова кунед").assertIsDisplayed()
    }
}
