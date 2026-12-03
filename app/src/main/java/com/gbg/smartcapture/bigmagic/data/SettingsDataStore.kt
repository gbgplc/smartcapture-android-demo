package com.gbg.smartcapture.bigmagic.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.gbg.smartcapture.documentcamera.CameraType
import com.gbg.smartcapture.documentcamera.DocumentSide
import com.gbg.smartcapture.documentcamera.DocumentType
import com.gbg.smartcapture.facecamera.interfaces.FaceCameraSettingsBuilder
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Storage preferences to hold all the Sample App user settings
 */
class SettingsDataStore(private val context: Context) {

    companion object {
        private val KEY_SETTINGS_MANUAL_CAPTURE_TOGGLE_DELAY = stringPreferencesKey(
            SettingsManualCaptureToggleDelayType.DATASTORE_KEY
        )
        private val KEY_SETTINGS_MOVEMENT_STRICTNESS = stringPreferencesKey(
            FaceCameraSettingsBuilder.MovementStrictness.DATASTORE_KEY
        )
        private val KEY_SETTINGS_DOCUMENT_TYPE = stringPreferencesKey("SETTINGS_DOCUMENT_CAMERA_DOCUMENT_TYPE")
        private val KEY_SETTINGS_DOCUMENT_SIDE = stringPreferencesKey("SETTINGS_DOCUMENT_CAMERA_DOCUMENT_SIDE")
        private val KEY_SETTINGS_CAMERA_TYPE = stringPreferencesKey("SETTINGS_DOCUMENT_CAMERA_CAMERA_TYPE")
        private val KEY_SETTINGS_TOKEN = stringPreferencesKey("SETTINGS_TOKEN_AUTH")
        private val KEY_SETTINGS_GENERAL_BASE_URL = stringPreferencesKey("SETTINGS_GENERAL_BASE_URL")
        private val KEY_SETTINGS_NETWORK_TIMEOUT_SECONDS = longPreferencesKey("SETTINGS_NETWORK_TIMEOUT_SECONDS")

        const val DEFAULT_NETWORK_TIMEOUT_SECONDS = 60L
        val DEFAULT_DOCUMENT_TYPE = DocumentType.UNDEFINED
        val DEFAULT_DOCUMENT_SIDE = DocumentSide.UNSPECIFIED
        val DEFAULT_CAMERA_TYPE = CameraType.STANDARD

        /** The document types offered in settings. */
        val SELECTABLE_DOCUMENT_TYPES = listOf(DocumentType.PASSPORT, DocumentType.ID, DocumentType.UNDEFINED)

        /** The camera types offered in settings. */
        val SELECTABLE_CAMERA_TYPES = listOf(
            CameraType.STANDARD,
            CameraType.PROOF_OF_ADDRESS,
            CameraType.MRZ_DOCUMENT,
            CameraType.MRZ_DOCUMENT_WITH_QUALITY_CHECKS
        )

        /**
         * Reads a stored document type. Earlier versions of the sample app could store a document
         * type that is now a camera type; those read as [DocumentType.UNDEFINED].
         */
        internal fun documentTypeFromStored(storedDocumentType: String?): DocumentType =
            SELECTABLE_DOCUMENT_TYPES.firstOrNull { it.name == storedDocumentType } ?: DEFAULT_DOCUMENT_TYPE

        /**
         * Reads a stored camera type. When none has been stored yet, a document type stored by an
         * earlier version of the sample app that is now a camera type is carried over.
         */
        @Suppress("DEPRECATION")
        internal fun cameraTypeFromStored(storedCameraType: String?, storedDocumentType: String?): CameraType =
            SELECTABLE_CAMERA_TYPES.firstOrNull { it.name == storedCameraType }
                ?: when (storedDocumentType) {
                    DocumentType.PROOF_OF_ADDRESS.name -> CameraType.PROOF_OF_ADDRESS
                    DocumentType.MRZ_DOCUMENT.name -> CameraType.MRZ_DOCUMENT
                    else -> DEFAULT_CAMERA_TYPE
                }
    }

    fun getSwitchFlow(setting: SettingsSwitch): Flow<Boolean> =
        context.settingsDataStore.data.map { it[booleanPreferencesKey(setting.name)] ?: setting.defaultValue }

    suspend fun setSwitch(
        setting: SettingsSwitch,
        value: Boolean
    ) {
        context.settingsDataStore.edit { prefs ->
            prefs[booleanPreferencesKey(setting.name)] = value
        }
    }

    fun getManualCaptureToggleDelay(): Flow<SettingsManualCaptureToggleDelayType> =
        context.settingsDataStore.data.map { prefs ->
            SettingsManualCaptureToggleDelayType.getOption(
                prefs[KEY_SETTINGS_MANUAL_CAPTURE_TOGGLE_DELAY] ?: SettingsManualCaptureToggleDelayType.DEFAULT_OPTION.name
            )
        }

    suspend fun setManualCaptureToggleDelay(option: SettingsManualCaptureToggleDelayType) {
        context.settingsDataStore.edit { prefs ->
            prefs[KEY_SETTINGS_MANUAL_CAPTURE_TOGGLE_DELAY] = option.name
        }
    }

    fun getMovementStrictness(): Flow<FaceCameraSettingsBuilder.MovementStrictness> =
        context.settingsDataStore.data.map { prefs ->
            FaceCameraSettingsBuilder.MovementStrictness.getOption(
                prefs[KEY_SETTINGS_MOVEMENT_STRICTNESS] ?: FaceCameraSettingsBuilder.MovementStrictness.DEFAULT_OPTION.name
            )
        }

    suspend fun setMovementStrictness(option: FaceCameraSettingsBuilder.MovementStrictness) {
        context.settingsDataStore.edit { prefs ->
            prefs[KEY_SETTINGS_MOVEMENT_STRICTNESS] = option.name
        }
    }

    fun getDocumentType(): Flow<DocumentType> =
        context.settingsDataStore.data.map { prefs ->
            documentTypeFromStored(prefs[KEY_SETTINGS_DOCUMENT_TYPE])
        }

    suspend fun setDocumentType(option: DocumentType) {
        context.settingsDataStore.edit { prefs ->
            prefs[KEY_SETTINGS_DOCUMENT_TYPE] = option.name
        }
    }

    fun getCameraType(): Flow<CameraType> =
        context.settingsDataStore.data.map { prefs ->
            cameraTypeFromStored(prefs[KEY_SETTINGS_CAMERA_TYPE], prefs[KEY_SETTINGS_DOCUMENT_TYPE])
        }

    suspend fun setCameraType(option: CameraType) {
        context.settingsDataStore.edit { prefs ->
            prefs[KEY_SETTINGS_CAMERA_TYPE] = option.name
        }
    }

    fun getDocumentSide(): Flow<DocumentSide> =
        context.settingsDataStore.data.map { prefs ->
            DocumentSide.entries.firstOrNull { it.name == prefs[KEY_SETTINGS_DOCUMENT_SIDE] }
                ?: DEFAULT_DOCUMENT_SIDE
        }

    suspend fun setDocumentSide(option: DocumentSide) {
        context.settingsDataStore.edit { prefs ->
            prefs[KEY_SETTINGS_DOCUMENT_SIDE] = option.name
        }
    }

    fun getToken(): Flow<String> =
        context.settingsDataStore.data.map { it[KEY_SETTINGS_TOKEN] ?: "" }

    suspend fun setToken(token: String) {
        context.settingsDataStore.edit { prefs ->
            prefs[KEY_SETTINGS_TOKEN] = token
        }
    }

    fun getGeneralBaseUrl(): Flow<String> =
        context.settingsDataStore.data.map { it[KEY_SETTINGS_GENERAL_BASE_URL] ?: "" }

    suspend fun setGeneralBaseUrl(url: String) {
        context.settingsDataStore.edit { prefs ->
            prefs[KEY_SETTINGS_GENERAL_BASE_URL] = url
        }
    }

    fun getNetworkTimeoutSeconds(): Flow<Long> =
        context.settingsDataStore.data.map { it[KEY_SETTINGS_NETWORK_TIMEOUT_SECONDS] ?: DEFAULT_NETWORK_TIMEOUT_SECONDS }

    suspend fun setNetworkTimeoutSeconds(seconds: Long) {
        context.settingsDataStore.edit { prefs ->
            prefs[KEY_SETTINGS_NETWORK_TIMEOUT_SECONDS] = seconds
        }
    }

}
