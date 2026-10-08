package com.gbg.smartcapture.bigmagic.activities

import android.graphics.Color
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import com.gbg.smartcapture.bigmagic.compositions.mjcs.SampleAppPrescreenView
import com.gbg.smartcapture.commons.theme.SmartCaptureUiTheme
import com.gbg.smartcapture.journey.journey.AgnosticJourneyController
import com.gbg.smartcapture.journey.journey.AgnosticJourneyController.JourneyStep
import com.gbg.smartcapture.journey.journey.AgnosticJourneySettings
import com.gbg.smartcapture.journey.journey.AgnosticJourneyView
import com.gbg.smartcapture.journey.journey.JourneyStepResult

class SampleAppAgnosticJourneyActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.Companion.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.Companion.dark(Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)

        setContent {
            SmartCaptureUiTheme {
                AgnosticJourney()
            }
        }
    }

    @Composable
    private fun AgnosticJourney() {
        val controller = remember { AgnosticJourneyController.getStaticInstance(
            arrayOf(
                //todo expose a way to customize this using drag and drop entries
                JourneyStep.DocumentCaptureFront,
                JourneyStep.DocumentCaptureBack,
                JourneyStep.FaceCapture,
                JourneyStep.NfcCapture,
                JourneyStep.LegacyNfcCapture,
                JourneyStep.ProofOfAddressCapture,
                JourneyStep.AddressEntry
            ),
            {
                runOnUiThread {
                    when (it) {
                        is JourneyStepResult.JourneyErrorResult -> {
                            Toast.makeText(
                                this,
                                "Received Error Code: " + it.smartCaptureException.errorCode.name,
                                Toast.LENGTH_SHORT
                            ).show()
                            finish()
                        }
                        is JourneyStepResult.JourneyLastStep -> {
                            finish()
                        }
                        else -> {
                            Toast.makeText(
                                this,
                                "Received: " + it::class.java.simpleName,
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            },
            AgnosticJourneySettings(
                showCancelConfirmationPrompt = true,
                prescreenInjectionMap = mapOf(
                    //todo replace with options from settings screen
                    Pair(
                        JourneyStep.DocumentCaptureFront,
                        { it -> SampleAppPrescreenView("Document Front", it) }),
                    Pair(
                        JourneyStep.NfcCapture,
                        { it -> SampleAppPrescreenView("Nfc Capture", it) }),
                    Pair(
                        JourneyStep.AddressEntry,
                        { it -> SampleAppPrescreenView("Address Entry", it) }),
                )
            )
        ) }

        LaunchedEffect(Unit) {
            controller.startJourney()
        }

        AgnosticJourneyView(controller)
    }
}