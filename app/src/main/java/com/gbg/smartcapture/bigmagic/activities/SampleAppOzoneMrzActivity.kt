package com.gbg.smartcapture.bigmagic.activities

import android.graphics.Color
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gbg.smartcapture.bigmagic.R
import com.gbg.smartcapture.bigmagic.compositions.OzoneMrzErrorView
import com.gbg.smartcapture.bigmagic.compositions.OzoneResultView
import com.gbg.smartcapture.bigmagic.data.OzoneMrzInput
import com.gbg.smartcapture.commons.SmartCaptureException
import com.gbg.smartcapture.commons.gbgGetInsetPadding
import com.gbg.smartcapture.commons.gbgGetParcelableWithDefault
import com.gbg.smartcapture.commons.gbgGetSerializableWithDefault
import com.gbg.smartcapture.commons.theme.SmartCaptureUiTheme
import com.gbg.smartcapture.documentcamera.AutoCaptureToggleConfig
import com.gbg.smartcapture.documentcamera.DocumentCameraView
import com.gbg.smartcapture.documentcamera.DocumentCameraViewModel
import com.gbg.smartcapture.documentcamera.DocumentScannerConfig
import com.gbg.smartcapture.documentcamera.CameraType
import com.gbg.smartcapture.documentcamera.DocumentSide
import com.gbg.smartcapture.documentcamera.DocumentType
import com.gbg.smartcapture.ozone.model.OzoneInputData
import com.gbg.smartcapture.ozone.model.OzoneResultData
import com.gbg.smartcapture.ozoneui.compositions.OzoneView

/**
 * This activity demonstrates reading an NFC chip without asking the user to type anything: the
 * document camera captures the Machine Readable Zone (MRZ) and the values Ozone needs to unlock the
 * chip are passed straight to [OzoneView]. Both components are embedded as composables.
 */
class SampleAppOzoneMrzActivity : ComponentActivity() {

    private sealed interface Step {
        data object Camera : Step
        data class Ozone(val inputData: OzoneInputData) : Step
        data class Result(val result: OzoneResultData) : Step
        data class Error(val message: String, val canRescan: Boolean) : Step
    }

    private var step: Step by mutableStateOf<Step>(Step.Camera)

    private var allowSkip = false

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)

        allowSkip = intent.getBooleanExtra(ALLOW_SKIP_KEY, false)

        val documentScannerConfig = DocumentScannerConfig(
            autoCaptureToggleConfig = intent.gbgGetParcelableWithDefault(
                key = AUTO_CAPTURE_KEY,
                clazz = AutoCaptureToggleConfig::class.java,
                defaultValue = AutoCaptureToggleConfig.Show
            ),
            documentSide = intent.gbgGetSerializableWithDefault(
                key = DOCUMENT_SIDE_KEY,
                clazz = DocumentSide::class.java,
                defaultValue = DocumentSide.UNSPECIFIED
            ),
            documentType = intent.gbgGetSerializableWithDefault(
                key = DOCUMENT_TYPE_KEY,
                clazz = DocumentType::class.java,
                defaultValue = DocumentType.UNDEFINED
            ),
            cameraType = CameraType.MRZ_DOCUMENT,
        )

        val cameraViewModel: DocumentCameraViewModel by viewModels<DocumentCameraViewModel>()
        cameraViewModel.setDocumentScannerConfig(documentScannerConfig)

        setContent {
            SmartCaptureUiTheme {
                //text that sets no colour of its own, such as in the result list, takes it from this
                // Surface; without one it is black.
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    when (val current = step) {
                        Step.Camera -> CameraStep(cameraViewModel)
                        is Step.Ozone -> OzoneView(
                            inputData = current.inputData,
                            onSuccessCallback = { step = Step.Result(it) },
                            onErrorCallback = ::onOzoneError,
                            onCancelCallback = ::onOzoneCancelled,
                            onSkipCallback = ::onOzoneSkipped
                        )
                        is Step.Result -> Box(
                            modifier = Modifier.padding(LocalLayoutDirection.current.gbgGetInsetPadding())
                        ) {
                            OzoneResultView(current.result)
                        }
                        is Step.Error -> Box(
                            modifier = Modifier.padding(LocalLayoutDirection.current.gbgGetInsetPadding())
                        ) {
                            OzoneMrzErrorView(
                                message = current.message,
                                onRetry = if (current.canRescan) {
                                    { step = Step.Camera }
                                } else {
                                    null
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    /**
     * Shows the camera for as long as this step is composed: [DocumentCameraView] opens the camera
     * when it enters the composition and closes it when it leaves.
     */
    @Composable
    private fun CameraStep(cameraViewModel: DocumentCameraViewModel) {
        val bytes by cameraViewModel.capturedBytes.collectAsStateWithLifecycle()
        val error by cameraViewModel.error.collectAsStateWithLifecycle()

        //the MRZ is published before the bytes, so it is already set once the bytes arrive
        LaunchedEffect(bytes) {
            if (bytes != null) {
                onMrzCaptured(cameraViewModel.capturedMrzFields.value)
                cameraViewModel.clearPreviousCapture()
            }
        }

        LaunchedEffect(error) {
            error?.let {
                onCameraError(it)
                cameraViewModel.clearPreviousCapture()
            }
        }

        DocumentCameraView(
            modifier = Modifier
                .fillMaxSize()
                .safeContentPadding(),
            viewModel = cameraViewModel
        )
    }

    private fun onMrzCaptured(mrzFields: Map<String, String>?) {
        step = when (val input = OzoneMrzInput.from(mrzFields)) {
            is OzoneMrzInput.Complete -> Step.Ozone(
                OzoneInputData(
                    documentNumber = input.documentNumber,
                    dateOfBirth = input.dateOfBirth,
                    dateOfExpiration = input.dateOfExpiration,
                    allowSkip = allowSkip
                )
            )
            is OzoneMrzInput.Incomplete -> Step.Error(
                message = getString(
                    R.string.ozone_mrz_missing_fields,
                    input.missingKeys.joinToString()
                ),
                canRescan = true
            )
        }
    }

    private fun onCameraError(error: SmartCaptureException) {
        if (error.errorCode == SmartCaptureException.ErrorCode.UserCancelled) {
            Toast.makeText(this, R.string.user_cancelled_mrz_capture, Toast.LENGTH_SHORT).show()
            finish()
        } else {
            showError(error)
        }
    }

    private fun onOzoneError(error: SmartCaptureException) {
        showError(error)
    }

    private fun onOzoneCancelled() {
        Toast.makeText(this, R.string.user_cancelled_ozone, Toast.LENGTH_SHORT).show()
        finish()
    }

    private fun onOzoneSkipped() {
        Toast.makeText(this, R.string.user_skipped_ozone, Toast.LENGTH_SHORT).show()
        finish()
    }

    private fun showError(error: SmartCaptureException) {
        step = Step.Error(
            message = getString(
                R.string.error_code_and_message,
                error.errorCode.name,
                error.message.orEmpty()
            ),
            canRescan = false
        )
    }

    companion object {
        internal const val DOCUMENT_SIDE_KEY = "document-side-key"
        internal const val AUTO_CAPTURE_KEY = "auto-capture-key"
        internal const val DOCUMENT_TYPE_KEY = "document-type-key"
        internal const val ALLOW_SKIP_KEY = "allow-skip-key"
    }
}
