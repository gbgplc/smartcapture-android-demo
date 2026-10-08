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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gbg.smartcapture.bigmagic.R
import com.gbg.smartcapture.bigmagic.compositions.bits.SampleAppTestTags
import com.gbg.smartcapture.commons.compositions.GBGPreviewView
import com.gbg.smartcapture.ozone.model.OzoneResultData

/**
 * Public entry point. Extracts plain values from [OzoneResultData] and hands them to
 * [OzoneResultContent], which is what actually lays the screen out and is what the orientation
 * parity test exercises - [OzoneResultData] has an internal constructor in the `ozone` module and
 * cannot be built from an `app` module test.
 */
@Composable
internal fun OzoneResultView(result: OzoneResultData) {
    OzoneResultContent(
        faceImage = result.faceImage,
        signatureImage = result.signatureImage,
        fields = result.toMap()
    )
}

/**
 * Picks the layout that fits the space available.
 */
@Composable
internal fun OzoneResultContent(
    faceImage: Bitmap?,
    signatureImage: Bitmap?,
    fields: Map<String, Any>,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        if (maxWidth > maxHeight) {
            OzoneResultContentLandscape(faceImage, signatureImage, fields)
        } else {
            OzoneResultContentPortrait(faceImage, signatureImage, fields)
        }
    }
}

/**
 * Portrait layout: images then the field list, all in one scrollable column, matching the layout
 * this screen had before landscape support existed.
 */
@Composable
internal fun OzoneResultContentPortrait(
    faceImage: Bitmap?,
    signatureImage: Bitmap?,
    fields: Map<String, Any>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .fillMaxWidth(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OzoneResultImages(faceImage, signatureImage, imageWidthFraction = 0.5f)
        OzoneResultFieldList(fields)
    }
}

/**
 * Landscape layout: images on the left, the scrollable field list on the right.
 */
@Composable
internal fun OzoneResultContentLandscape(
    faceImage: Bitmap?,
    signatureImage: Bitmap?,
    fields: Map<String, Any>,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .fillMaxHeight()
                .padding(vertical = 12.dp, horizontal = 4.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            OzoneResultImages(faceImage, signatureImage, imageWidthFraction = 0.9f)
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(vertical = 24.dp, horizontal = 4.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            OzoneResultFieldList(fields)
        }
    }
}

@Composable
private fun OzoneResultImages(
    faceImage: Bitmap?,
    signatureImage: Bitmap?,
    imageWidthFraction: Float
) {
    faceImage?.asImageBitmap()?.let {
        Image(
            modifier = Modifier
                .fillMaxWidth(imageWidthFraction)
                .testTag(SampleAppTestTags.OZONE_RESULT_FACE_IMAGE),
            contentScale = ContentScale.FillWidth,
            bitmap = it,
            contentDescription = stringResource(R.string.face_image_extracted_from_echip)
        )
    }
    signatureImage?.asImageBitmap()?.let {
        Image(
            modifier = Modifier
                .fillMaxWidth(imageWidthFraction)
                .testTag(SampleAppTestTags.OZONE_RESULT_SIGNATURE_IMAGE),
            contentScale = ContentScale.FillWidth,
            bitmap = it,
            contentDescription = stringResource(R.string.sig_image_extracted_from_echip)
        )
    }
}

@Composable
private fun OzoneResultFieldList(fields: Map<String, Any>) {
    Box(modifier = Modifier.testTag(SampleAppTestTags.OZONE_RESULT_FIELD_LIST)) {
        Column {
            fields.forEach { entry ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(entry.key, modifier = Modifier.padding(5.dp))
                    Text(entry.value.toString(), modifier = Modifier.padding(5.dp))
                }
            }
        }
    }
}

@Suppress("unused")
@Preview(name = "Portrait", widthDp = 411, heightDp = 891, showBackground = true)
@Composable
private fun PreviewPortrait() {
    GBGPreviewView {
        OzoneResultContent(
            faceImage = null,
            signatureImage = null,
            fields = mapOf("First Name" to "Jane", "Last Name" to "Doe", "Nationality" to "GBR")
        )
    }
}

@Suppress("unused")
@Preview(name = "Landscape", widthDp = 891, heightDp = 411, showBackground = true)
@Composable
private fun PreviewLandscape() {
    GBGPreviewView {
        OzoneResultContent(
            faceImage = null,
            signatureImage = null,
            fields = mapOf("First Name" to "Jane", "Last Name" to "Doe", "Nationality" to "GBR")
        )
    }
}
