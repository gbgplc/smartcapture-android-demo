package com.gbg.smartcapture.bigmagic.compositions

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.gbg.smartcapture.bigmagic.compositions.bits.SampleAppTestTags
import com.gbg.smartcapture.commons.theme.SmartCaptureUiTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Checks that every button on the landing screen can be scrolled into view, in both layouts, when
 * the window is too short to show them all.
 *
 * The boxes are deliberately shorter than the content, so a button that cannot be scrolled to means
 * its layout is not scrollable. `performScrollTo` fails when there is no scrollable ancestor, which
 * is what makes this a check on scrolling rather than on the button merely existing. The display is
 * enlarged with `qualifiers` so that the box widths are not clamped to Robolectric's default display.
 *
 * What this does not cover: that every button is in both layouts, which
 * [AppSelectionOrientationParityTest] covers, and how the scrolled layout looks.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w1200dp-h1200dp")
class AppSelectionScrollingTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `every button can be scrolled to in portrait when the window is too short`() {
        setContent(SHORT_PORTRAIT_SIZE)

        assertEquals("a portrait button cannot be scrolled to", ALL_TAGS, reachableTags())
    }

    @Test
    fun `every button can be scrolled to in landscape when the window is too short`() {
        setContent(SHORT_LANDSCAPE_SIZE)

        assertEquals("a landscape button cannot be scrolled to", ALL_TAGS, reachableTags())
    }

    private fun setContent(size: Pair<Dp, Dp>) {
        composeTestRule.setContent {
            SmartCaptureUiTheme {
                Box(modifier = Modifier.size(width = size.first, height = size.second)) {
                    AppSelectionView()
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

        val ALL_TAGS = setOf(
            SampleAppTestTags.APP_SELECTION_MJCS_JOURNEY_BUTTON,
            SampleAppTestTags.APP_SELECTION_AGNOSTIC_JOURNEY_BUTTON,
            SampleAppTestTags.APP_SELECTION_FACE_CAMERA_BUTTON,
            SampleAppTestTags.APP_SELECTION_DOCUMENT_CAMERA_BUTTON,
            SampleAppTestTags.APP_SELECTION_OZONE_MRZ_BUTTON,
            SampleAppTestTags.APP_SELECTION_OZONE_MANUAL_BUTTON,
            SampleAppTestTags.APP_SELECTION_SETTINGS_BUTTON
        )
    }
}
