package com.gbg.smartcapture.bigmagic.compositions.mjcs

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.gbg.smartcapture.bigmagic.R
import com.gbg.smartcapture.commons.compositions.components.PrimaryButton

@Composable
internal fun SampleAppPrescreenView(
    nextStepName: String,
    proceedToNextStep: () -> Unit
) {
    Column (
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.sample_prescreen_title, nextStepName),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Text(
            text = stringResource(R.string.sample_prescreen_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        HorizontalDivider()
        PrimaryButton (
            stringResource(R.string.sample_prescreen_continue),
            onSubmit = proceedToNextStep
        )
    }
}