package com.gbg.smartcapture.bigmagic.compositions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gbg.smartcapture.bigmagic.R
import com.gbg.smartcapture.bigmagic.compositions.bits.SampleAppTestTags
import com.gbg.smartcapture.bigmagic.compositions.bits.SpacedListDividerView
import com.gbg.smartcapture.commons.compositions.GBGPreviewView
import com.gbg.smartcapture.commons.compositions.components.PrimaryButton
import com.gbg.smartcapture.commons.compositions.components.SecondaryButton

/**
 * The callbacks the landing screen can raise. Bundled so that [AppSelectionViewPortrait] and
 * [AppSelectionViewLandscape] stay pure functions of the same input, per the "do not duplicate
 * logic between the portrait and landscape layouts" rule.
 */
internal data class AppSelectionActions(
    val onFaceCamera: () -> Unit,
    val onDocumentCamera: () -> Unit,
    val onOzoneMrz: () -> Unit,
    val onOzoneManual: () -> Unit,
    val onMJCSJourney: () -> Unit,
    val onAgnosticJourney: () -> Unit,
    val onSettings: () -> Unit
)

/**
 * Picks the layout that fits the space available.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppSelectionView(
    onFaceCamera: () -> Unit = {},
    onDocumentCamera: () -> Unit = {},
    onOzoneMrz: () -> Unit = {},
    onOzoneManual: () -> Unit = {},
    onMJCSJourney: () -> Unit = {},
    onAgnosticJourney: () -> Unit = {},
    onSettings: () -> Unit = {}
) {
    val actions = AppSelectionActions(
        onFaceCamera = onFaceCamera,
        onDocumentCamera = onDocumentCamera,
        onOzoneMrz = onOzoneMrz,
        onOzoneManual = onOzoneManual,
        onMJCSJourney = onMJCSJourney,
        onAgnosticJourney = onAgnosticJourney,
        onSettings = onSettings
    )
    BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        if (maxWidth > maxHeight) {
            AppSelectionViewLandscape(actions)
        } else {
            AppSelectionViewPortrait(actions)
        }
    }
}

@Composable
internal fun AppSelectionViewPortrait(
    actions: AppSelectionActions,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .wrapContentSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Row {
            PrimaryButton(
                text = stringResource(id = R.string.mjcs_journey_button),
                modifier = Modifier.testTag(SampleAppTestTags.APP_SELECTION_MJCS_JOURNEY_BUTTON),
                onSubmit = actions.onMJCSJourney
            )
            SecondaryButton(
                text = stringResource(id = R.string.agnostic_journey_button),
                modifier = Modifier.testTag(SampleAppTestTags.APP_SELECTION_AGNOSTIC_JOURNEY_BUTTON),
                onSubmit = actions.onAgnosticJourney
            )
        }
        SpacedListDividerView(
            modifier = Modifier.padding(horizontal = 32.dp)
        )

        PrimaryButton(
            text = stringResource(id = R.string.face_camera_button),
            modifier = Modifier.testTag(SampleAppTestTags.APP_SELECTION_FACE_CAMERA_BUTTON),
            onSubmit = actions.onFaceCamera
        )
        PrimaryButton(
            text = stringResource(id = R.string.document_camera_button),
            modifier = Modifier.testTag(SampleAppTestTags.APP_SELECTION_DOCUMENT_CAMERA_BUTTON),
            onSubmit = actions.onDocumentCamera
        )
        Row {
            PrimaryButton(
                text = stringResource(id = R.string.ozone_mrz_button),
                modifier = Modifier.testTag(SampleAppTestTags.APP_SELECTION_OZONE_MRZ_BUTTON),
                onSubmit = actions.onOzoneMrz
            )
            SecondaryButton(
                text = stringResource(id = R.string.ozone_manual_button),
                modifier = Modifier.testTag(SampleAppTestTags.APP_SELECTION_OZONE_MANUAL_BUTTON),
                onSubmit = actions.onOzoneManual
            )
        }

        SpacedListDividerView(
            modifier = Modifier.padding(horizontal = 32.dp)
        )

        SecondaryButton(
            text = stringResource(id = R.string.settings_button),
            modifier = Modifier.testTag(SampleAppTestTags.APP_SELECTION_SETTINGS_BUTTON),
            onSubmit = actions.onSettings
        )
    }
}

@Composable
internal fun AppSelectionViewLandscape(
    actions: AppSelectionActions,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        ColumnWithLabel(
            label = stringResource(R.string.journeys_label),
            modifier = Modifier.weight(1f)
        ) {
            PrimaryButton(
                text = stringResource(id = R.string.mjcs_journey_button),
                modifier = Modifier.testTag(SampleAppTestTags.APP_SELECTION_MJCS_JOURNEY_BUTTON),
                onSubmit = actions.onMJCSJourney
            )
            SecondaryButton(
                text = stringResource(id = R.string.agnostic_journey_button),
                modifier = Modifier.testTag(SampleAppTestTags.APP_SELECTION_AGNOSTIC_JOURNEY_BUTTON),
                onSubmit = actions.onAgnosticJourney
            )
        }

        VerticalDivider(modifier = Modifier.fillMaxHeight())

        ColumnWithLabel(
            label = stringResource(R.string.components_label),
            modifier = Modifier.weight(1f)
        ) {
            PrimaryButton(
                text = stringResource(id = R.string.face_camera_button),
                modifier = Modifier.testTag(SampleAppTestTags.APP_SELECTION_FACE_CAMERA_BUTTON),
                onSubmit = actions.onFaceCamera
            )
            PrimaryButton(
                text = stringResource(id = R.string.document_camera_button),
                modifier = Modifier.testTag(SampleAppTestTags.APP_SELECTION_DOCUMENT_CAMERA_BUTTON),
                onSubmit = actions.onDocumentCamera
            )
            PrimaryButton(
                text = stringResource(id = R.string.ozone_mrz_button),
                modifier = Modifier.testTag(SampleAppTestTags.APP_SELECTION_OZONE_MRZ_BUTTON),
                onSubmit = actions.onOzoneMrz
            )
            SecondaryButton(
                text = stringResource(id = R.string.ozone_manual_button),
                modifier = Modifier.testTag(SampleAppTestTags.APP_SELECTION_OZONE_MANUAL_BUTTON),
                onSubmit = actions.onOzoneManual
            )
        }

        VerticalDivider(modifier = Modifier.fillMaxHeight())

        ColumnWithLabel(
            label = stringResource(R.string.extras_label),
            modifier = Modifier.weight(1f)
        ) {
            SecondaryButton(
                text = stringResource(id = R.string.settings_button),
                modifier = Modifier.testTag(SampleAppTestTags.APP_SELECTION_SETTINGS_BUTTON),
                onSubmit = actions.onSettings
            )
        }
    }
}

@Composable
private fun ColumnWithLabel (
    label: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier.fillMaxHeight().then(modifier),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(vertical = 16.dp),
            style = MaterialTheme.typography.titleSmall
        )
        // The scroll keeps the weighted height as its minimum, so the buttons stay centred when they fit.
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
            content = content
        )
    }
}

@Preview(name = "Portrait", widthDp = 411, heightDp = 891, showBackground = true)
@Composable
private fun PreviewPortrait() {
    GBGPreviewView {
        AppSelectionView()
    }
}

@Preview(name = "Landscape", widthDp = 891, heightDp = 411, showBackground = true)
@Composable
private fun PreviewLandscape() {
    GBGPreviewView {
        AppSelectionView()
    }
}
