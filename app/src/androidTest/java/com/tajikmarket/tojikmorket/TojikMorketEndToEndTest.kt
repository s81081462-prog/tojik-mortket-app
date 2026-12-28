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
    fun loginExpandDeliverAndOpenAddItemValidation() {
        // 1. Unauthenticated launch -> Login -> Home
        composeRule.waitUntil(UI_TIMEOUT_MS) {
            composeRule.onAllNodesWithText("Sign in").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Phone number").performTextInput("900000001")
        composeRule.onNodeWithText("Password").performTextInput("demo123")
        composeRule.onNodeWithText("Sign in").performClick()

        composeRule.waitUntil(UI_TIMEOUT_MS) {
            composeRule.onAllNodesWithText("Active").fetchSemanticsNodes().isNotEmpty()
        }

        // 2. Toggle theme
        composeRule.onNodeWithContentDescription("Switch to dark theme").performClick()
        composeRule.waitUntil(UI_TIMEOUT_MS) {
            composeRule.onAllNodesWithText("Active").fetchSemanticsNodes().isNotEmpty()
        }

        // 3. Expand active card and verify details + Delivered button
        composeRule.waitUntil(UI_TIMEOUT_MS) {
            composeRule.onAllNodesWithText("PK-74291038").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("PK-74291038").performClick()
        composeRule.onNodeWithText("Farrukh Rahimov").assertIsDisplayed()
        composeRule.onNodeWithText("Delivered").assertIsDisplayed()

        // 4. Deliver with demo pickup code "1234"
        composeRule.onNodeWithText("Delivered").performClick()
        composeRule.onNodeWithText("Confirm handover").assertIsDisplayed()
        composeRule.onNodeWithText("4-digit pickup code").performTextInput("1234")
        composeRule.onNodeWithText("Confirm delivery").performClick()
        composeRule.waitUntil(UI_TIMEOUT_MS) {
            composeRule.onAllNodesWithText("Confirm handover").fetchSemanticsNodes().isEmpty()
        }
        composeRule.onNodeWithText("Handed Over").performClick()
        composeRule.onNodeWithText("PK-74291038").assertIsDisplayed()

        // 5. Open Add Item screen via FAB and validate required fields
        composeRule.onNodeWithContentDescription("Add item").performClick()
        composeRule.onNode(hasText("Add item") and hasClickAction()).performScrollTo().performClick()
        composeRule.onNodeWithText("Add a photo of the item").assertIsDisplayed()
    }
}
