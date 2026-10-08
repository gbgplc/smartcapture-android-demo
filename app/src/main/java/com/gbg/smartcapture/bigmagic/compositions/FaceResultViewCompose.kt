package com.gbg.smartcapture.bigmagic.compositions

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.os.Build
import android.provider.MediaStore
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gbg.smartcapture.bigmagic.R
import com.gbg.smartcapture.bigmagic.compositions.bits.SampleAppTestTags
import com.gbg.smartcapture.commons.compositions.GBGPreviewView
import com.gbg.smartcapture.commons.compositions.components.PrimaryButton
import com.gbg.smartcapture.commons.compositions.components.SecondaryButton
import com.gbg.smartcapture.facecamera.models.FaceCameraResult
import java.io.IOException

/**
 * Picks the layout that fits the space available.
 */
@Composable
fun FaceResultView(faceCameraResult: FaceCameraResult) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        if (maxWidth > maxHeight) {
            FaceResultViewLandscape(faceCameraResult)
        } else {
            FaceResultViewPortrait(faceCameraResult)
        }
    }
}

/**
 * Portrait layout: the image above the save buttons, in one scrollable column.
 */
@Composable
internal fun FaceResultViewPortrait(
    faceCameraResult: FaceCameraResult,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .background(MaterialTheme.colorScheme.surface)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            modifier = Modifier
                .height(400.dp)
                .fillMaxWidth()
                .testTag(SampleAppTestTags.FACE_RESULT_IMAGE),
            bitmap = faceCameraResult.previewPhoto.asImageBitmap(),
            contentDescription = stringResource(R.string.captured_face_image_alt_text),
            contentScale = ContentScale.FillHeight
        )
        SaveButtons(faceCameraResult)
    }
}

/**
 * Landscape layout: the image on the left, the save buttons in a column on the right.
 */
@Composable
internal fun FaceResultViewLandscape(
    faceCameraResult: FaceCameraResult,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .background(MaterialTheme.colorScheme.surface)
    ) {
        Image(
            modifier = Modifier
                .weight(1f)
                .height(400.dp)
                .testTag(SampleAppTestTags.FACE_RESULT_IMAGE),
            bitmap = faceCameraResult.previewPhoto.asImageBitmap(),
            contentDescription = stringResource(R.string.captured_face_image_alt_text),
            contentScale = ContentScale.FillHeight
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(vertical = 24.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            SaveButtons(faceCameraResult)
        }
    }
}

@Composable
private fun SaveButtons(faceCameraResult: FaceCameraResult) {
    val context = LocalContext.current

    PrimaryButton(
        text = stringResource(R.string.save_encrypted_blob),
        modifier = Modifier.testTag(SampleAppTestTags.FACE_RESULT_SAVE_ENCRYPTED_BUTTON)
    ) {
        saveFile(
            context,
            "${System.currentTimeMillis()}.raw",
            "application/octet-stream",
            faceCameraResult.encryptedBlob
        )
    }
    SecondaryButton(
        text = stringResource(R.string.save_preview_photo),
        modifier = Modifier.testTag(SampleAppTestTags.FACE_RESULT_SAVE_PREVIEW_BUTTON)
    ) {
        saveFile(
            context,
            "${System.currentTimeMillis()}.jpg",
            "image/jpeg",
            faceCameraResult.unencryptedBlob
        )
    }
}

private fun saveFile(
    context: Context,
    filename: String,
    mimeType: String,
    bytes: ByteArray
) {
    try {
        val values = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, filename)
            put(MediaStore.Downloads.MIME_TYPE, mimeType)
            put(MediaStore.Downloads.IS_PENDING, 1)
        }

        val resolver = context.contentResolver
        val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        } else {
            Toast.makeText(
                context,
                "Sample app can only save files post android 10. Does not affect SDK",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        val uri = resolver.insert(collection, values) ?: return

        resolver.openOutputStream(uri)?.use { output ->
            output.write(bytes)
        }

        values.clear()
        values.put(MediaStore.Downloads.IS_PENDING, 0)
        resolver.update(uri, values, null, null)

        Toast.makeText(
            context,
            "Saving $filename in downloads",
            Toast.LENGTH_SHORT
        ).show()
    } catch (e: IOException) {
        e.printStackTrace()
        Toast.makeText(
            context,
            "Failed to save $filename",
            Toast.LENGTH_SHORT
        ).show()
    }
}

private fun previewFaceCameraResult() = FaceCameraResult(
    encryptedBlob = ByteArray(0),
    previewPhoto = Bitmap.createBitmap(240, 320, Bitmap.Config.ARGB_8888),
    unencryptedBlob = ByteArray(0)
)

@Suppress("unused")
@Preview(name = "Portrait", widthDp = 411, heightDp = 891, showBackground = true)
@Composable
private fun PreviewPortrait() {
    GBGPreviewView {
        FaceResultView(previewFaceCameraResult())
    }
}

@Suppress("unused")
@Preview(name = "Landscape", widthDp = 891, heightDp = 411, showBackground = true)
@Composable
private fun PreviewLandscape() {
    GBGPreviewView {
        FaceResultView(previewFaceCameraResult())
    }
}
