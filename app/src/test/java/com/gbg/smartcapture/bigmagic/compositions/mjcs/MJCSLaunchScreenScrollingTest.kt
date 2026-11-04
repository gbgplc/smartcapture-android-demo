package com.gbg.smartcapture.bigmagic.compositions.mjcs

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gbg.smartcapture.bigmagic.compositions.bits.SampleAppTestTags
import com.gbg.smartcapture.bigmagic.data.SampleAppCredential
import com.gbg.smartcapture.commons.theme.SmartCaptureUiTheme
import com.gbgroup.idscan.bento.enterprice.response.data.JourneyDefinition
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Checks that every element of the MJCS launch screen, credential management and journey selection
 * alike, can be scrolled into view in both layouts when the window is too short to show them all.
 *
 * A credential and a journey are both selected so that every element, including the conditional
 * start journey button, is present. The boxes are deliberately shorter than the content, and
 * `performScrollTo` fails when there is no scrollable ancestor, so an element that cannot be reached
 * means its layout is not scrollable. The display is enlarged with `qualifiers` so that the box
 * widths are not clamped to Robolectric's default display.
 *
 * What this does not cover: that both layouts show the same elements, which
 * [MJCSLaunchScreenOrientationParityTest] covers, and how the scrolled layout looks.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w1200dp-h1200dp")
class MJCSLaunchScreenScrollingTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `every element can be scrolled to in portrait when the window is too short`() {
        setContent(SHORT_PORTRAIT_SIZE)

        assertEquals("a portrait element cannot be scrolled to", ALL_TAGS, reachableTags())
    }

    @Test
    fun `every element can be scrolled to in landscape when the window is too short`() {
        setContent(SHORT_LANDSCAPE_SIZE)

        assertEquals("a landscape element cannot be scrolled to", ALL_TAGS, reachableTags())
    }

    private fun setContent(size: Pair<Dp, Dp>) {
        composeTestRule.setContent {
            SmartCaptureUiTheme {
                val credential = MutableStateFlow(
                    SampleAppCredential(baseUrl = "https://example.com", username = "user")
                )
                val journey = MutableStateFlow<JourneyDefinition?>(SAMPLE_JOURNEY)
                Box(modifier = Modifier.size(width = size.first, height = size.second)) {
                    MJCSLaunchScreenView(
                        selectedCredential = credential.collectAsStateWithLifecycle(),
                        selectedJourney = journey.collectAsStateWithLifecycle(),
                    )
                }
            }
        }
    }

    private fun reachableTags(): Set<String> {
        composeTestRule.waitForIdle()
        return ALL_TAGS.filterTo(mutableSetOf()) { tag ->
            runCatching {
                composeTestRule.onNodeWithTag(tag).performScrollTo().assertIsDisplayed()
            }.isSuccess
        }
    }

    private companion object {
        val SHORT_PORTRAIT_SIZE: Pair<Dp, Dp> = 411.dp to 250.dp
        val SHORT_LANDSCAPE_SIZE: Pair<Dp, Dp> = 891.dp to 150.dp

        val SAMPLE_JOURNEY = JourneyDefinition(
            journeyDefinitionId = "1234-1234",
            name = "Sample Journey",
            _channelType = 1,
            _capturingMedia = 1,
            lastUpdatedDateTime = "",
            isActive = true,
            stepList = listOf()
        )

        val ALL_TAGS = setOf(
            SampleAppTestTags.MJCS_ADD_CREDENTIAL_BUTTON,
            SampleAppTestTags.MJCS_REMOVE_CREDENTIAL_BUTTON,
            SampleAppTestTags.MJCS_SELECT_CREDENTIAL_BUTTON,
            SampleAppTestTags.MJCS_SELECTED_CREDENTIAL_TEXT,
            SampleAppTestTags.MJCS_SELECT_JOURNEY_BUTTON,
            SampleAppTestTags.MJCS_SELECTED_JOURNEY_TEXT,
            SampleAppTestTags.MJCS_SETTINGS_BUTTON,
            SampleAppTestTags.MJCS_START_JOURNEY_BUTTON
        )
    }
}
