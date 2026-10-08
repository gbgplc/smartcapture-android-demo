package com.gbg.smartcapture.bigmagic.compositions.mjcs

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gbg.smartcapture.bigmagic.R
import com.gbg.smartcapture.bigmagic.compositions.bits.HeadingView
import com.gbg.smartcapture.commons.compositions.GBGPreviewView
import com.gbg.smartcapture.mjcs.customerJourney.CustomerJourneyError
import kotlinx.coroutines.flow.MutableStateFlow

@Composable
fun JourneyErrorView(
    journeyError: State<CustomerJourneyError?>
) {

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.verticalScroll(rememberScrollState())
    ) {
        HeadingView(R.string.mjcs_journey_error_heading)

        val error = journeyError.value
        if (error != null) {
            Text(text = stringResource(R.string.journey_id, error.journeyId))
            Text(text = stringResource(R.string.journey_error_code, error.code))
            Text(text = stringResource(R.string.journey_error_message, error.message))
        }
    }
}

@Suppress("unused")
@Preview(name = "Portrait", widthDp = 411, heightDp = 891, showBackground = true)
@Composable
private fun PreviewPortrait() {
    val error = CustomerJourneyError(code = 123, message = "Test Error", journeyId = "Journey321")
    val journeyError: MutableStateFlow<CustomerJourneyError?> = MutableStateFlow(error)

    GBGPreviewView {
        JourneyErrorView(
            journeyError = journeyError.collectAsStateWithLifecycle(),
        )
    }
}

@Suppress("unused")
@Preview(name = "Landscape", widthDp = 891, heightDp = 411, showBackground = true)
@Composable
private fun PreviewLandscape() {
    val error = CustomerJourneyError(code = 123, message = "Test Error", journeyId = "Journey321")
    val journeyError: MutableStateFlow<CustomerJourneyError?> = MutableStateFlow(error)

    GBGPreviewView {
        JourneyErrorView(
            journeyError = journeyError.collectAsStateWithLifecycle(),
        )
    }
}