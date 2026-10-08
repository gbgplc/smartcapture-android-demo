package com.gbg.smartcapture.bigmagic.compositions.mjcs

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
 * Checks that the portrait and landscape layouts of the MJCS launch screen are two views of the
 * same model: for any combination of credential selection and journey selection, both show the
 * same set of elements. The "start journey" button is the interesting conditional element here -
 * it only appears once a journey is selected.
 *
 * The box is deliberately larger than a real phone so that a missing element means the layout
 * omitted it, rather than a cramped viewport having pushed it out of view. The display is
 * enlarged with `qualifiers` because `Modifier.size` cannot exceed the window, and Robolectric's
 * default display is smaller than the box, so without it the box would be clamped.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w1200dp-h1200dp")
class MJCSLaunchScreenOrientationParityTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `both layouts show the same elements for every credential and journey combination`() {
        assertParity(
            listOf(
                baseCase(),
                baseCase().copy(hasCredential = false),
                baseCase().copy(hasJourney = false),
                baseCase().copy(hasCredential = false, hasJourney = false)
            )
        )
    }

    @Test
    fun `every element including the start journey button is shown in both layouts`() {
        val isLandscape = mutableStateOf(false)
        setContent(mutableStateOf(baseCase()), isLandscape)

        assertEquals("the portrait layout is missing an element", ALL_TAGS, displayedTags())

        isLandscape.value = true

        assertEquals("the landscape layout is missing an element", ALL_TAGS, displayedTags())
    }

    @Test
    fun `the start journey button is hidden in both layouts when no journey is selected`() {
        val expected = ALL_TAGS - SampleAppTestTags.MJCS_START_JOURNEY_BUTTON
        val isLandscape = mutableStateOf(false)
        setContent(mutableStateOf(baseCase().copy(hasJourney = false)), isLandscape)

        assertEquals("the portrait layout", expected, displayedTags())

        isLandscape.value = true

        assertEquals("the landscape layout", expected, displayedTags())
    }

    private fun assertParity(cases: List<MJCSLaunchScreenCase>) {
        val currentCase = mutableStateOf(cases.first())
        val isLandscape = mutableStateOf(false)
        setContent(currentCase, isLandscape)

        cases.forEach { case ->
            currentCase.value = case

            isLandscape.value = false
            val portraitTags = displayedTags()

            isLandscape.value = true
            val landscapeTags = displayedTags()

            assertEquals(
                "portrait and landscape disagree for $case",
                portraitTags,
                landscapeTags
            )
        }
    }

    private fun setContent(
        case: MutableState<MJCSLaunchScreenCase>,
        isLandscape: MutableState<Boolean>
    ) {
        composeTestRule.setContent {
            SmartCaptureUiTheme {
                val credential = MutableStateFlow(
                    if (case.value.hasCredential) {
                        SampleAppCredential(baseUrl = "https://example.com", username = "user")
                    } else {
                        SampleAppCredential()
                    }
                )
                val journey = MutableStateFlow(
                    if (case.value.hasJourney) SAMPLE_JOURNEY else null
                )
                val size = if (isLandscape.value) WIDE_SIZE else TALL_SIZE
                Box(modifier = Modifier.size(width = size.first, height = size.second)) {
                    MJCSLaunchScreenView(
                        selectedCredential = credential.collectAsStateWithLifecycle(),
                        selectedJourney = journey.collectAsStateWithLifecycle(),
                    )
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

    private fun baseCase() = MJCSLaunchScreenCase(hasCredential = true, hasJourney = true)

    private data class MJCSLaunchScreenCase(
        val hasCredential: Boolean,
        val hasJourney: Boolean
    )

    private companion object {
        val TALL_SIZE: Pair<Dp, Dp> = 411.dp to 891.dp
        val WIDE_SIZE: Pair<Dp, Dp> = 891.dp to 411.dp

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
