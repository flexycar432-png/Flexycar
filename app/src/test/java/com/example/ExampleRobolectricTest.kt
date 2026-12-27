package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.PreferencesManager
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36]) // Keep pinned to 36; Robolectric 4.16.1 does not support API 37
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createEmptyComposeRule()

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        runBlocking {
            PreferencesManager(context).clearSignIn()
        }
    }

    @Test
    fun `read string from context`() {
        val appName = context.getString(R.string.app_name)
        assertTrue("Expected non-blank app_name", appName.isNotBlank())
    }

    @Test
    fun `fresh unauthenticated launch shows PlayVerse login first then splash then game library and logout resets`() {
        ActivityScenario.launch(MainActivity::class.java).use {
            composeRule.waitUntil(timeoutMillis = 5_000) {
                composeRule.onAllNodesWithTag("welcome_guest_btn").fetchSemanticsNodes().isNotEmpty()
            }

            // 1. Verify exact PlayVerse Login UI is the first screen and Game Library is NOT rendered
            composeRule.onNodeWithText("Welcome Back!").performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithTag("welcome_guest_btn").performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithTag("welcome_signup_btn").performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithTag("welcome_google_btn").performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithTag("welcome_discord_btn").performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithTag("welcome_wechat_btn").performScrollTo().assertIsDisplayed()

            assertTrue(
                "Game Library must not be rendered before login",
                composeRule.onAllNodesWithTag("home_game_library_root").fetchSemanticsNodes().isEmpty()
            )
            assertTrue(
                "GTA V card must not be shown before authentication",
                composeRule.onAllNodesWithText("GRAND THEFT AUTO V").fetchSemanticsNodes().isEmpty()
            )

            // 2. Authenticate (Continue as Guest) -> Splash Loading Screen appears
            composeRule.onNodeWithTag("welcome_guest_btn").performScrollTo().performClick()
            composeRule.waitUntil(timeoutMillis = 3_000) {
                composeRule.onAllNodesWithTag("splash_screen_root").fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithTag("splash_screen_root").assertIsDisplayed()

            // 3. After splash animation completes (~1.8s), Game Library opens
            composeRule.waitUntil(timeoutMillis = 6_000) {
                composeRule.onAllNodesWithTag("home_game_library_root").fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithTag("home_game_library_root").assertIsDisplayed()

            // 4. Open Profile -> Log Out -> immediately returns to root PlayVerse Login UI
            composeRule.onNodeWithTag("nav_profile").performClick()
            composeRule.waitUntil(timeoutMillis = 3_000) {
                composeRule.onAllNodesWithTag("profile_switch_account_btn").fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithTag("profile_switch_account_btn").performScrollTo().performClick()

            composeRule.waitUntil(timeoutMillis = 5_000) {
                composeRule.onAllNodesWithTag("welcome_guest_btn").fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithText("Welcome Back!").performScrollTo().assertIsDisplayed()
        }
    }

    @Test
    fun `returning authenticated user opens splash then game library`() {
        runBlocking {
            PreferencesManager(context).completeSignIn(
                username = "ReturningPlayer",
                gamerTag = "#PVUSER",
                provider = "Email"
            )
        }

        ActivityScenario.launch(MainActivity::class.java).use {
            composeRule.waitUntil(timeoutMillis = 5_000) {
                composeRule.onAllNodesWithTag("splash_screen_root").fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithTag("splash_screen_root").assertIsDisplayed()
            assertTrue(
                "Login screen must be skipped for authenticated returning user",
                composeRule.onAllNodesWithTag("welcome_guest_btn").fetchSemanticsNodes().isEmpty()
            )

            composeRule.waitUntil(timeoutMillis = 6_000) {
                composeRule.onAllNodesWithTag("home_game_library_root").fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithTag("home_game_library_root").assertIsDisplayed()
        }
    }

    @Test
    fun `catalog includes Ananta Coming Soon, NTE Available, GTA VI Coming Soon, Ubisoft, and GeForce NOW games`() {
        val games = com.example.data.model.SeedCatalog.games
        val ananta = games.firstOrNull { it.id == "upcoming_ananta" }
        val nte = games.firstOrNull { it.id == "nte_neverness_to_everness" }
        val gta6 = games.firstOrNull { it.id == "upcoming_gta_vi" }
        assertTrue("ANANTA should be present", ananta != null && ananta.isComingSoon)
        assertTrue("ANANTA should have cover URL", !ananta?.steamCoverUrl.isNullOrBlank())
        assertTrue("NTE should be marked AVAILABLE", nte != null && nte.isAvailableBadge)
        assertTrue("NTE should have cover URL", !nte?.steamCoverUrl.isNullOrBlank())
        assertTrue("GTA VI should be marked COMING SOON", gta6 != null && gta6.isComingSoon)
        assertTrue("GTA VI should have official Rockstar artwork URL", !gta6?.steamCoverUrl.isNullOrBlank())
        assertTrue("Ubisoft games should be included", games.count { it.isUbisoftGame } >= 20)
        assertTrue("GeForce NOW titles should be included", games.count { it.isGeForceNowSupported } >= 40)
    }
}
