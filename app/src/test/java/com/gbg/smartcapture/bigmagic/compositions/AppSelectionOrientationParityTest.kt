package com.gbg.smartcapture.bigmagic.compositions

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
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
 * Checks that the portrait and landscape layouts of the landing screen are two views of the same
 * model: every button is shown in both.
 *
 * The screen takes no state beyond its callbacks, so there is nothing to vary case-to-case - the
 * single test below exists to catch a future change that hides a button in one layout but not the
 * other, and the box is deliberately larger than a real phone so that a missing button means the
 * layout omitted it, rather than a cramped viewport having pushed it out of view. The display is
 * enlarged with `qualifiers` because `Modifier.size` cannot exceed the window, and Robolectric's
 * default display is smaller than the box, so without it the box would be clamped.
 *
 * What this does not cover: appearance, and whether every button stays reachable on a genuinely
 * short window. Those need the previews and a device.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w1200dp-h1200dp")
class AppSelectionOrientationParityTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `every button is shown in both layouts`() {
        val isLandscape = mutableStateOf(false)
        setContent(isLandscape)

        assertEquals("the portrait layout is missing a button", ALL_TAGS, displayedTags())

        isLandscape.value = true

        assertEquals("the landscape layout is missing a button", ALL_TAGS, displayedTags())
    }

    private fun setContent(isLandscape: MutableState<Boolean>) {
        composeTestRule.setContent {
            SmartCaptureUiTheme {
                val size = if (isLandscape.value) WIDE_SIZE else TALL_SIZE
                Box(modifier = Modifier.size(width = size.first, height = size.second)) {
                    AppSelectionView()
                }
            }
        }
    }

    private fun displayedTags(): Set<String> {
        composeTestRule.waitForIdle()
        return ALL_TAGS.filterTo(mutableSetOf()) { tag ->
            runCatching { composeTestRule.onNodeWithTag(tag).assertIsDisplayed() }.isSuccess
        }
    }

    private companion object {
        val TALL_SIZE: Pair<Dp, Dp> = 411.dp to 891.dp
        val WIDE_SIZE: Pair<Dp, Dp> = 891.dp to 411.dp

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
