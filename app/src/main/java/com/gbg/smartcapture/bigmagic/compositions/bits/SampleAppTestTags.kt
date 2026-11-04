package com.gbg.smartcapture.bigmagic.compositions.bits

/**
 * Test tags applied to the sample app's own screens that have both a portrait and a landscape
 * layout.
 *
 * These exist so that UI tests can assert which elements are visible for a given state,
 * independently of the layout that state is rendered in. A screen with two layouts is expected to
 * show exactly the same set of tags in both for the same state - see the
 * `*OrientationParityTest` classes alongside these screens' composables.
 *
 * Only screens with two layouts are tagged, matching the convention in `documentcamera` and
 * `journey`. Screens handled by the scroll-baseline approach (a single layout that just reflows)
 * are not tagged here.
 */
internal object SampleAppTestTags {
    const val APP_SELECTION_MJCS_JOURNEY_BUTTON = "AppSelectionMjcsJourneyButton"
    const val APP_SELECTION_AGNOSTIC_JOURNEY_BUTTON = "AppSelectionAgnosticJourneyButton"
    const val APP_SELECTION_FACE_CAMERA_BUTTON = "AppSelectionFaceCameraButton"
    const val APP_SELECTION_DOCUMENT_CAMERA_BUTTON = "AppSelectionDocumentCameraButton"
    const val APP_SELECTION_OZONE_MRZ_BUTTON = "AppSelectionOzoneMrzButton"
    const val APP_SELECTION_OZONE_MANUAL_BUTTON = "AppSelectionOzoneManualButton"
    const val APP_SELECTION_SETTINGS_BUTTON = "AppSelectionSettingsButton"

    const val MJCS_ADD_CREDENTIAL_BUTTON = "MjcsAddCredentialButton"
    const val MJCS_REMOVE_CREDENTIAL_BUTTON = "MjcsRemoveCredentialButton"
    const val MJCS_SELECT_CREDENTIAL_BUTTON = "MjcsSelectCredentialButton"
    const val MJCS_SELECTED_CREDENTIAL_TEXT = "MjcsSelectedCredentialText"
    const val MJCS_SELECT_JOURNEY_BUTTON = "MjcsSelectJourneyButton"
    const val MJCS_SELECTED_JOURNEY_TEXT = "MjcsSelectedJourneyText"
    const val MJCS_SETTINGS_BUTTON = "MjcsSettingsButton"
    const val MJCS_START_JOURNEY_BUTTON = "MjcsStartJourneyButton"

    const val OZONE_RESULT_FACE_IMAGE = "OzoneResultFaceImage"
    const val OZONE_RESULT_SIGNATURE_IMAGE = "OzoneResultSignatureImage"
    const val OZONE_RESULT_FIELD_LIST = "OzoneResultFieldList"

    const val FACE_RESULT_IMAGE = "FaceResultImage"
    const val FACE_RESULT_SAVE_ENCRYPTED_BUTTON = "FaceResultSaveEncryptedButton"
    const val FACE_RESULT_SAVE_PREVIEW_BUTTON = "FaceResultSavePreviewButton"

    const val DOCUMENT_RESULT_DOWNLOAD_BUTTON = "DocumentResultDownloadButton"
    const val DOCUMENT_RESULT_PREVIEW_IMAGE = "DocumentResultPreviewImage"
    const val DOCUMENT_RESULT_METADATA_LIST = "DocumentResultMetadataList"
    const val DOCUMENT_RESULT_MRZ_LIST = "DocumentResultMrzList"
}
