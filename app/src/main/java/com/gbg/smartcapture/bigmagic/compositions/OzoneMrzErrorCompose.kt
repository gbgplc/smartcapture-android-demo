package com.gbg.smartcapture.bigmagic.compositions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gbg.smartcapture.bigmagic.R
import com.gbg.smartcapture.commons.compositions.GBGPreviewView
import com.gbg.smartcapture.commons.compositions.components.PrimaryButton

/**
 * Error screen for the Ozone (MRZ) flow. One layout serves both orientations: the content is a
 * centred, scrollable column, so it fits either way round.
 *
 * @param message the error to show
 * @param onRetry when not null a retry button is shown that invokes it
 */
@Composable
internal fun OzoneMrzErrorView(
    message: String,
    onRetry: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.error_title),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.error
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        onRetry?.let {
            PrimaryButton(
                text = stringResource(R.string.ozone_mrz_scan_again_button),
                onSubmit = it
            )
        }
    }
}

@Suppress("unused")
@Preview(name = "Portrait", widthDp = 411, heightDp = 891, showBackground = true)
@Composable
private fun PreviewPortrait() {
    GBGPreviewView {
        OzoneMrzErrorView(
            message = "The MRZ that was read is missing: ExpiryDate",
            onRetry = {}
        )
    }
}

@Suppress("unused")
@Preview(name = "Landscape", widthDp = 891, heightDp = 411, showBackground = true)
@Composable
private fun PreviewLandscape() {
    GBGPreviewView {
        OzoneMrzErrorView(message = "NfcError\n\nTag was lost.")
    }
}
