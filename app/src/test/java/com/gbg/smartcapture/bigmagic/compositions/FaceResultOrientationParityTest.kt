package com.gbg.smartcapture.bigmagic.compositions

import android.graphics.Bitmap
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
import com.gbg.smartcapture.facecamera.models.FaceCameraResult
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Checks that the portrait and landscape layouts of the face capture result screen are two views
 * of the same model: the image and both save buttons are shown in both.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w1200dp-h1200dp")
class FaceResultOrientationParityTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `every element is shown in both layouts`() {
        val isLandscape = mutableStateOf(false)
        setContent(isLandscape)

        assertEquals("the portrait layout is missing an element", ALL_TAGS, displayedTags())

        isLandscape.value = true

        assertEquals("the landscape layout is missing an element", ALL_TAGS, displayedTags())
    }

    private fun setContent(isLandscape: MutableState<Boolean>) {
        val result = FaceCameraResult(
            encryptedBlob = ByteArray(0),
            previewPhoto = Bitmap.createBitmap(240, 320, Bitmap.Config.ARGB_8888),
            unencryptedBlob = ByteArray(0)
        )
        composeTestRule.setContent {
            SmartCaptureUiTheme {
                val size = if (isLandscape.value) WIDE_SIZE else TALL_SIZE
                Box(modifier = Modifier.size(width = size.first, height = size.second)) {
                    FaceResultView(result)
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
            SampleAppTestTags.FACE_RESULT_IMAGE,
            SampleAppTestTags.FACE_RESULT_SAVE_ENCRYPTED_BUTTON,
            SampleAppTestTags.FACE_RESULT_SAVE_PREVIEW_BUTTON
        )
    }
}
