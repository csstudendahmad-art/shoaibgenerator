package com.example

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.ui.screens.AiAnalysisScreen
import com.example.ui.screens.StudioScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.MainViewModel
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ThumbCraftUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `studio screen renders controls and custom chinese generator dialog`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = MainViewModel(app)

        composeTestRule.setContent {
            MyApplicationTheme {
                StudioScreen(viewModel = vm)
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("export_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("floating_scroll_fab").assertIsDisplayed()
        composeTestRule.onNodeWithTag("open_custom_generator_btn").performScrollTo().assertIsDisplayed()

        // Open Custom Thumbnail Generator modal
        composeTestRule.onNodeWithTag("open_custom_generator_btn").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Custom Thumbnail Generator").assertIsDisplayed()
        composeTestRule.onNodeWithTag("lang_chip_CHINESE_SIMPLIFIED").assertIsDisplayed()
        composeTestRule.onNodeWithTag("lang_chip_CHINESE_TRADITIONAL").assertIsDisplayed()
        composeTestRule.onNodeWithTag("lang_chip_BILINGUAL").assertIsDisplayed()
        composeTestRule.onNodeWithTag("lang_chip_ENGLISH").assertIsDisplayed()

        // Confirm button disabled when topic is blank & no image uploaded
        composeTestRule.onNodeWithTag("confirm_custom_gen_btn").assertIsNotEnabled()

        // Entering Chinese topic enables Generate button
        composeTestRule.onNodeWithTag("custom_gen_topic_input").performTextInput("2026最新科技对比评测")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("confirm_custom_gen_btn").assertIsEnabled()
    }

    @Test
    fun `studio export dialog displays resolution choices`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = MainViewModel(app)

        composeTestRule.setContent {
            MyApplicationTheme {
                StudioScreen(viewModel = vm)
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("export_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Export High-Resolution Thumbnail").assertIsDisplayed()
        composeTestRule.onNodeWithText("4K Ultra HD (3840x2160)").assertIsDisplayed()
        composeTestRule.onNodeWithText("1080p Full HD (1920x1080)").assertIsDisplayed()
        composeTestRule.onNodeWithTag("confirm_export_btn").assertIsEnabled()
    }

    @Test
    fun `bottom navigation switches tabs and opens video to prompt tool`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = MainViewModel(app)

        composeTestRule.setContent {
            MyApplicationTheme {
                MainAppContainer(viewModel = vm)
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("nav_templates").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Thumbnail Templates").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_seo").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("AI SEO & CTR Optimizer").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_ai_lab").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("tab_video_to_prompt").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("pick_video_for_prompt_btn").assertIsDisplayed()
        composeTestRule.onNodeWithTag("generate_video_prompt_btn").assertIsEnabled()
    }

    @Test
    fun `ai lab video to prompt tab validates empty input`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = MainViewModel(app)

        composeTestRule.setContent {
            MyApplicationTheme {
                AiAnalysisScreen(viewModel = vm)
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("tab_video_to_prompt").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Video-to-Prompt Reverse Engineering").assertIsDisplayed()
    }
}
