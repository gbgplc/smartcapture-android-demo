package com.gbg.smartcapture.bigmagic.compositions.mjcs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gbg.smartcapture.bigmagic.R
import com.gbg.smartcapture.bigmagic.compositions.bits.HeadingView
import com.gbg.smartcapture.bigmagic.compositions.bits.SampleAppTestTags
import com.gbg.smartcapture.bigmagic.compositions.bits.SpacedListDividerView
import com.gbg.smartcapture.bigmagic.data.SampleAppCredential
import com.gbg.smartcapture.commons.compositions.GBGPreviewView
import com.gbg.smartcapture.commons.compositions.components.PrimaryButton
import com.gbg.smartcapture.commons.compositions.components.SecondaryButton
import com.gbgroup.idscan.bento.enterprice.response.data.JourneyDefinition
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * The credential/journey selection this screen renders, plus the callbacks it can raise. Bundled
 * so that [MJCSLaunchScreenPortrait] and [MJCSLaunchScreenLandscape] stay pure functions of the
 * same input, per the "do not duplicate logic between the portrait and landscape layouts" rule.
 */
internal data class MJCSLaunchScreenActions(
    val onAddCredential: () -> Unit,
    val onDeleteCredential: () -> Unit,
    val onSelectCredential: () -> Unit,
    val onSelectJourney: () -> Unit,
    val onStartJourney: () -> Unit,
    val onSettings: () -> Unit
)

/**
 * Picks the layout that fits the space available.
 */
@Composable
fun MJCSLaunchScreenView(
    selectedCredential: State<SampleAppCredential>,
    selectedJourney: State<JourneyDefinition?>,
    onAddCredential: () -> Unit = {},
    onDeleteCredential: () -> Unit = {},
    onSelectCredential: () -> Unit = {},
    onSelectJourney: () -> Unit = {},
    onStartJourney: () -> Unit = {},
    onSettings: () -> Unit = {}
) {
    val actions = MJCSLaunchScreenActions(
        onAddCredential = onAddCredential,
        onDeleteCredential = onDeleteCredential,
        onSelectCredential = onSelectCredential,
        onSelectJourney = onSelectJourney,
        onStartJourney = onStartJourney,
        onSettings = onSettings
    )
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        if (maxWidth > maxHeight) {
            MJCSLaunchScreenLandscape(selectedCredential, selectedJourney, actions)
        } else {
            MJCSLaunchScreenPortrait(selectedCredential, selectedJourney, actions)
        }
    }
}

/**
 * Portrait layout: everything stacked in one scrollable column, matching the layout this screen
 * had before landscape support existed.
 */
@Composable
internal fun MJCSLaunchScreenPortrait(
    selectedCredential: State<SampleAppCredential>,
    selectedJourney: State<JourneyDefinition?>,
    actions: MJCSLaunchScreenActions,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(8.dp)
    ) {
        HeadingView(R.string.manage_credentials_title)

        PrimaryButton(
            text = stringResource(id = R.string.mjcs_add_credential_button),
            modifier = Modifier.testTag(SampleAppTestTags.MJCS_ADD_CREDENTIAL_BUTTON),
            onSubmit = actions.onAddCredential
        )
        PrimaryButton(
            text = stringResource(id = R.string.mjcs_remove_credential_button),
            modifier = Modifier.testTag(SampleAppTestTags.MJCS_REMOVE_CREDENTIAL_BUTTON),
            onSubmit = actions.onDeleteCredential
        )
        PrimaryButton(
            text = stringResource(id = R.string.mjcs_select_credential_button),
            modifier = Modifier.testTag(SampleAppTestTags.MJCS_SELECT_CREDENTIAL_BUTTON),
            onSubmit = actions.onSelectCredential
        )

        HeadingView(R.string.selected_credential)
        SelectedCredentialText(selectedCredential.value)

        Spacer(modifier = Modifier.height(24.dp))

        PrimaryButton(
            text = stringResource(R.string.select_journey_button),
            modifier = Modifier.testTag(SampleAppTestTags.MJCS_SELECT_JOURNEY_BUTTON),
            onSubmit = actions.onSelectJourney
        )
        HeadingView(R.string.selected_journey)
        SelectedJourneyText(selectedJourney.value)

        Spacer(modifier = Modifier.height(16.dp))
        SecondaryButton(
            text = stringResource(id = R.string.settings_button),
            modifier = Modifier.testTag(SampleAppTestTags.MJCS_SETTINGS_BUTTON),
            onSubmit = actions.onSettings
        )
        if (selectedJourney.value != null) {
            SpacedListDividerView(
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            PrimaryButton(
                text = stringResource(R.string.start_journey),
                modifier = Modifier.testTag(SampleAppTestTags.MJCS_START_JOURNEY_BUTTON),
                onSubmit = actions.onStartJourney
            )
        }
    }
}

/**
 * Landscape layout: credential management on the left, journey selection and the settings/start
 * actions on the right, so every button is visible with no scrolling on a typical phone. Each side
 * scrolls on its own for shorter windows.
 */
@Composable
internal fun MJCSLaunchScreenLandscape(
    selectedCredential: State<SampleAppCredential>,
    selectedJourney: State<JourneyDefinition?>,
    actions: MJCSLaunchScreenActions,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxSize()
            .padding(8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            HeadingView(R.string.manage_credentials_title)
            PrimaryButton(
                text = stringResource(id = R.string.mjcs_add_credential_button),
                modifier = Modifier.testTag(SampleAppTestTags.MJCS_ADD_CREDENTIAL_BUTTON),
                onSubmit = actions.onAddCredential
            )
            PrimaryButton(
                text = stringResource(id = R.string.mjcs_remove_credential_button),
                modifier = Modifier.testTag(SampleAppTestTags.MJCS_REMOVE_CREDENTIAL_BUTTON),
                onSubmit = actions.onDeleteCredential
            )
            PrimaryButton(
                text = stringResource(id = R.string.mjcs_select_credential_button),
                modifier = Modifier.testTag(SampleAppTestTags.MJCS_SELECT_CREDENTIAL_BUTTON),
                onSubmit = actions.onSelectCredential
            )
            HeadingView(R.string.selected_credential)
            SelectedCredentialText(selectedCredential.value)
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            PrimaryButton(
                text = stringResource(R.string.select_journey_button),
                modifier = Modifier.testTag(SampleAppTestTags.MJCS_SELECT_JOURNEY_BUTTON),
                onSubmit = actions.onSelectJourney
            )
            HeadingView(R.string.selected_journey)
            SelectedJourneyText(selectedJourney.value)

            SecondaryButton(
                text = stringResource(id = R.string.settings_button),
                modifier = Modifier.testTag(SampleAppTestTags.MJCS_SETTINGS_BUTTON),
                onSubmit = actions.onSettings
            )
            if (selectedJourney.value != null) {
                SpacedListDividerView(
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                PrimaryButton(
                    text = stringResource(R.string.start_journey),
                    modifier = Modifier.testTag(SampleAppTestTags.MJCS_START_JOURNEY_BUTTON),
                    onSubmit = actions.onStartJourney
                )
            }
        }
    }
}

@Composable
private fun SelectedCredentialText(credential: SampleAppCredential) {
    //CredentialRow takes no modifier, so the tag goes on a wrapping Box rather than changing that
    //shared composable's public signature for a sample-app-only test hook.
    Box(modifier = Modifier.testTag(SampleAppTestTags.MJCS_SELECTED_CREDENTIAL_TEXT)) {
        if (credential.baseUrl.isBlank()) {
            Text(text = stringResource(R.string.no_credential_selected))
        } else {
            CredentialRow(
                credentialJson = credential.toJson(),
                allowDelete = false,
            )
        }
    }
}

@Composable
private fun SelectedJourneyText(journey: JourneyDefinition?) {
    Text(
        text = journey?.name ?: stringResource(R.string.no_journey_selected),
        modifier = Modifier.testTag(SampleAppTestTags.MJCS_SELECTED_JOURNEY_TEXT)
    )
}

@Suppress("unused")
@Preview(name = "Portrait", widthDp = 411, heightDp = 891, showBackground = true)
@Composable
private fun PreviewPortrait() {
    val selectedCred: StateFlow<SampleAppCredential> = MutableStateFlow(SampleAppCredential())
    val selectedJourney: StateFlow<JourneyDefinition?> = MutableStateFlow(null)

    GBGPreviewView {
        MJCSLaunchScreenView(
            selectedCredential = selectedCred.collectAsStateWithLifecycle(),
            selectedJourney = selectedJourney.collectAsStateWithLifecycle(),
        )
    }
}

@Suppress("unused")
@Preview(name = "Landscape", widthDp = 891, heightDp = 411, showBackground = true)
@Composable
private fun PreviewLandscape() {
    val selectedCred: StateFlow<SampleAppCredential> = MutableStateFlow(SampleAppCredential())
    val selectedJourney: StateFlow<JourneyDefinition?> = MutableStateFlow(null)

    GBGPreviewView {
        MJCSLaunchScreenView(
            selectedCredential = selectedCred.collectAsStateWithLifecycle(),
            selectedJourney = selectedJourney.collectAsStateWithLifecycle(),
        )
    }
}
