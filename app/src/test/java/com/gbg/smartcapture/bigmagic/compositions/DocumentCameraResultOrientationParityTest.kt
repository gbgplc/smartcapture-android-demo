package com.gbg.smartcapture.bigmagic.compositions

import android.graphics.Bitmap
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.gbg.smartcapture.bigmagic.compositions.bits.SampleAppTestTags
import com.gbg.smartcapture.commons.theme.SmartCaptureUiTheme
import com.gbg.smartcapture.documentcamera.DocumentProcessingMetadata
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Checks that the portrait and landscape layouts of the document capture result screen are two
 * views of the same model: for any combination of preview image, metadata and MRZ presence, both
 * show the same set of elements.
 *
 * The box is deliberately larger than a real phone so that a missing element means the layout
 * omitted it, rather than a cramped viewport having pushed it out of view. The display is
 * enlarged with `qualifiers` because `Modifier.size` cannot exceed the window, and Robolectric's
 * default display is smaller than the box, so without it the box would be clamped.
 *
 * Even so, the landscape box is too short for the metadata and MRZ lists together, so an element
 * inside a scrolling container is scrolled into view before it is checked. An element counts as
 * shown when the user can reach it, not only when it is visible without scrolling.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w1200dp-h1200dp")
class DocumentCameraResultOrientationParityTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `both layouts show the same elements with and without a preview, metadata or mrz`() {
        assertParity(
            listOf(
                baseCase(),
                baseCase().copy(hasPreview = false),
                baseCase().copy(hasMetadata = false),
                baseCase().copy(hasMrz = false),
                baseCase().copy(hasPreview = false, hasMetadata = false, hasMrz = false)
            )
        )
    }

    @Test
    fun `the mrz list is only shown when an mrz is present`() {
        val case = mutableStateOf(baseCase().copy(hasMrz = false))
        setContent(case, mutableStateOf(false))

        assertEquals(ALL_TAGS - SampleAppTestTags.DOCUMENT_RESULT_MRZ_LIST, displayedTags())
    }

    @Test
    fun `every element is shown in both layouts when a preview, metadata and mrz are present`() {
        val isLandscape = mutableStateOf(false)
        setContent(mutableStateOf(baseCase()), isLandscape)

        assertEquals("the portrait layout is missing an element", ALL_TAGS, displayedTags())

        isLandscape.value = true

        assertEquals("the landscape layout is missing an element", ALL_TAGS, displayedTags())
    }

    private fun assertParity(cases: List<DocumentResultCase>) {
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
        case: MutableState<DocumentResultCase>,
        isLandscape: MutableState<Boolean>
    ) {
        composeTestRule.setContent {
            SmartCaptureUiTheme {
                val size = if (isLandscape.value) WIDE_SIZE else TALL_SIZE
                Box(modifier = Modifier.size(width = size.first, height = size.second)) {
                    DocumentCameraResultView(
                        resultBytes = ByteArray(0),
                        previewBitmap = if (case.value.hasPreview) BLANK_IMAGE else null,
                        metadata = if (case.value.hasMetadata) BLANK_METADATA else null,
                        mrzFields = if (case.value.hasMrz) MRZ_FIELDS else null
                    )
                }
            }
        }
    }

    private fun displayedTags(): Set<String> {
        composeTestRule.waitForIdle()
        return ALL_TAGS.filterTo(mutableSetOf()) { tag ->
            runCatching {
                val node = composeTestRule.onNodeWithTag(tag)
                if (isInScrollingContainer(tag)) {
                    node.performScrollTo()
                }
                node.assertIsDisplayed()
            }.isSuccess
        }
    }

    private fun isInScrollingContainer(tag: String): Boolean =
        composeTestRule
            .onAllNodes(hasTestTag(tag) and hasAnyAncestor(hasScrollAction()))
            .fetchSemanticsNodes()
            .isNotEmpty()

    private fun baseCase() = DocumentResultCase(hasPreview = true, hasMetadata = true, hasMrz = true)

    private data class DocumentResultCase(
        val hasPreview: Boolean,
        val hasMetadata: Boolean,
        val hasMrz: Boolean
    )

    private companion object {
        val TALL_SIZE: Pair<Dp, Dp> = 411.dp to 891.dp
        val WIDE_SIZE: Pair<Dp, Dp> = 891.dp to 411.dp

        val BLANK_IMAGE: Bitmap = Bitmap.createBitmap(320, 240, Bitmap.Config.ARGB_8888)
        val BLANK_METADATA = DocumentProcessingMetadata()
        val MRZ_FIELDS = mapOf("DocumentNumber" to "123456789", "Surname" to "SMITH")

        val ALL_TAGS = setOf(
            SampleAppTestTags.DOCUMENT_RESULT_DOWNLOAD_BUTTON,
            SampleAppTestTags.DOCUMENT_RESULT_PREVIEW_IMAGE,
            SampleAppTestTags.DOCUMENT_RESULT_METADATA_LIST,
            SampleAppTestTags.DOCUMENT_RESULT_MRZ_LIST
        )
    }
}
