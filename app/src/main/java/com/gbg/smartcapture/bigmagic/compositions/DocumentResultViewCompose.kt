package com.gbg.smartcapture.bigmagic.compositions

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gbg.smartcapture.bigmagic.R
import com.gbg.smartcapture.bigmagic.compositions.bits.ResultEntryView
import com.gbg.smartcapture.bigmagic.compositions.bits.SampleAppTestTags
import com.gbg.smartcapture.commons.compositions.GBGPreviewView
import com.gbg.smartcapture.commons.compositions.components.PrimaryButton
import com.gbg.smartcapture.commons.utils.gbgSaveImageToGallery
import com.gbg.smartcapture.documentcamera.DocumentProcessingMetadata
import java.lang.ref.WeakReference

/**
 * Picks the layout that fits the space available.
 *
 * @param mrzFields the MRZ returned with an MRZ document capture, listed below the metadata when
 * present
 */
@Composable
fun DocumentCameraResultView(
    resultBytes: ByteArray,
    previewBitmap: Bitmap?,
    metadata: DocumentProcessingMetadata?,
    mrzFields: Map<String, String>?,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        if (maxWidth > maxHeight) {
            DocumentCameraResultViewLandscape(resultBytes, previewBitmap, metadata, mrzFields)
        } else {
            DocumentCameraResultViewPortrait(resultBytes, previewBitmap, metadata, mrzFields)
        }
    }
}

/**
 * Portrait layout: the download button, the metadata list and the preview image all in one
 * scrollable column, matching the layout this screen had before landscape support existed.
 */
@Composable
internal fun DocumentCameraResultViewPortrait(
    resultBytes: ByteArray,
    previewBitmap: Bitmap?,
    metadata: DocumentProcessingMetadata?,
    mrzFields: Map<String, String>?,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        DownloadButton(resultBytes)
        previewBitmap?.let {
            HorizontalDivider()
            PreviewImage(it, modifier = Modifier.fillMaxSize())
        }
        MetadataList(metadata)
        MrzList(mrzFields)
    }
}

/**
 * Landscape layout: the preview image on the left, the download button and the scrollable
 * metadata list on the right.
 */
@Composable
internal fun DocumentCameraResultViewLandscape(
    resultBytes: ByteArray,
    previewBitmap: Bitmap?,
    metadata: DocumentProcessingMetadata?,
    mrzFields: Map<String, String>?,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            contentAlignment = Alignment.Center
        ) {
            previewBitmap?.let {
                PreviewImage(it, modifier = Modifier.fillMaxHeight())
            }
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(vertical = 24.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            DownloadButton(resultBytes)
            HorizontalDivider()
            MetadataList(metadata)
            MrzList(mrzFields)
        }
    }
}

@Composable
private fun DownloadButton(resultBytes: ByteArray) {
    val context = WeakReference(LocalContext.current)
    PrimaryButton(
        text = stringResource(R.string.sample_app_download),
        modifier = Modifier.testTag(SampleAppTestTags.DOCUMENT_RESULT_DOWNLOAD_BUTTON)
    ) {
        context.get()?.let {
            gbgSaveImageToGallery(it, resultBytes)
        } ?: run {
            throw IllegalStateException("Context was null at a time when it can never be null. This should never get thrown.")
        }
    }
}

@Composable
private fun MetadataList(metadata: DocumentProcessingMetadata?) {
    metadata?.let {
        Box(modifier = Modifier.testTag(SampleAppTestTags.DOCUMENT_RESULT_METADATA_LIST)) {
            Column {
                HorizontalDivider()
                Text(
                    text = stringResource(R.string.metadata_label_results_screen),
                    modifier = Modifier.padding(horizontal = 4.dp),
                    color = MaterialTheme.colorScheme.onBackground
                )
                HorizontalDivider()
                ResultEntryView(
                    stringResource(R.string.sample_app_label_blurry_frame_count),
                    it.blurryFrameCount
                )
                ResultEntryView(
                    stringResource(R.string.sample_app_label_glare_frame_count),
                    it.glareFrameCount
                )
                ResultEntryView(
                    stringResource(R.string.sample_app_label_low_rez_frame_count),
                    it.lowResFrameCount
                )
                ResultEntryView(
                    stringResource(R.string.sample_app_label_high_rez_frame_count),
                    it.highResFrameCount
                )
                ResultEntryView(
                    stringResource(R.string.sample_app_label_not_aligned_frame_count),
                    it.notAlignedFrameCount
                )
                ResultEntryView(
                    stringResource(R.string.sample_app_label_not_parallel_frame_count),
                    it.notParallelFrameCount
                )
                ResultEntryView(
                    stringResource(R.string.sample_app_label_out_of_bounds_frame_count),
                    it.documentBoundaryFrameCount
                )
                ResultEntryView(
                    stringResource(R.string.sample_app_label_total_frame_count),
                    it.processedFrameCount
                )
                ResultEntryView(
                    stringResource(R.string.sample_app_label_has_disabled_autocapture),
                    it.hasDisabledAutoCapture
                )
                ResultEntryView(
                    stringResource(R.string.sample_app_label_capture_duration_sec),
                    it.captureDuration.inWholeSeconds
                )
            }
        }
    }
}

@Composable
private fun MrzList(mrzFields: Map<String, String>?) {
    mrzFields?.let {
        Box(modifier = Modifier.testTag(SampleAppTestTags.DOCUMENT_RESULT_MRZ_LIST)) {
            Column {
                HorizontalDivider()
                Text(
                    text = stringResource(R.string.mrz_label_results_screen),
                    modifier = Modifier.padding(horizontal = 4.dp),
                    color = MaterialTheme.colorScheme.onBackground
                )
                HorizontalDivider()
                it.forEach { (label, value) ->
                    ResultEntryView(label, value)
                }
            }
        }
    }
}

@Composable
private fun PreviewImage(bitmap: Bitmap, modifier: Modifier = Modifier) {
    Image(
        modifier = modifier
            .padding(top = 16.dp)
            .testTag(SampleAppTestTags.DOCUMENT_RESULT_PREVIEW_IMAGE),
        bitmap = bitmap.asImageBitmap(),
        contentDescription = null
    )
}

private fun previewMetadata() = DocumentProcessingMetadata(
    blurryFrameCount = 1,
    glareFrameCount = 2,
    lowResFrameCount = 3,
    highResFrameCount = 4,
    notParallelFrameCount = 5,
    notAlignedFrameCount = 6,
    documentBoundaryFrameCount = 7,
    processedFrameCount = 30
)

private fun previewMrzFields() = mapOf(
    "DocumentNumber" to "123456789",
    "Surname" to "SMITH",
    "GivenNames" to "OLIVIA",
    "BirthDate" to "891221"
)

@Suppress("unused")
@Preview(name = "Portrait", widthDp = 411, heightDp = 891, showBackground = true)
@Composable
private fun PreviewPortrait() {
    GBGPreviewView {
        DocumentCameraResultView(
            resultBytes = ByteArray(0),
            previewBitmap = Bitmap.createBitmap(320, 240, Bitmap.Config.ARGB_8888),
            metadata = previewMetadata(),
            mrzFields = previewMrzFields()
        )
    }
}

@Suppress("unused")
@Preview(name = "Landscape", widthDp = 891, heightDp = 411, showBackground = true)
@Composable
private fun PreviewLandscape() {
    GBGPreviewView {
        DocumentCameraResultView(
            resultBytes = ByteArray(0),
            previewBitmap = Bitmap.createBitmap(320, 240, Bitmap.Config.ARGB_8888),
            metadata = previewMetadata(),
            mrzFields = previewMrzFields()
        )
    }
}
