package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `app name matches SigmaCalc`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("SigmaCalc", context.getString(R.string.app_name))
    }

    @Test
    fun `basic calculation and symbol library flow`() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("key_7").performClick()
        composeRule.onNodeWithTag("key_add").performClick()
        composeRule.onNodeWithTag("key_5").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("key_equals").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("expression_display").assertTextContains("12")

        composeRule.onNodeWithTag("all_symbols_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("symbol_search_input").assertIsDisplayed()
        composeRule.onNodeWithTag("symbol_card_zeta_func").assertIsDisplayed()
    }
}
