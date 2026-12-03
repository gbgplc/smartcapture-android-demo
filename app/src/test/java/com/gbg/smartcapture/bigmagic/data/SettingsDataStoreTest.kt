package com.gbg.smartcapture.bigmagic.data

import com.gbg.smartcapture.documentcamera.CameraType
import com.gbg.smartcapture.documentcamera.DocumentType
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Covers how stored document camera settings are read back, including values stored before the
 * camera type had its own setting.
 *
 * DataStore itself is not exercised; only the pure functions that turn stored strings into types
 * are, as that is where the behaviour lives.
 */
@Suppress("DEPRECATION")
class SettingsDataStoreTest {

    @Test
    fun `a stored identity document type is read back unchanged`() {
        SettingsDataStore.SELECTABLE_DOCUMENT_TYPES.forEach { type ->
            assertEquals(type, SettingsDataStore.documentTypeFromStored(type.name))
        }
    }

    @Test
    fun `a stored document type that is now a camera type reads as undefined`() {
        listOf(DocumentType.PROOF_OF_ADDRESS, DocumentType.MRZ_DOCUMENT).forEach { type ->
            assertEquals("$type", DocumentType.UNDEFINED, SettingsDataStore.documentTypeFromStored(type.name))
        }
    }

    @Test
    fun `every camera type except undefined is offered`() {
        val result = SettingsDataStore.SELECTABLE_CAMERA_TYPES

        assertEquals(CameraType.entries.filter { it != CameraType.UNDEFINED }, result)
    }

    @Test
    fun `nothing stored reads as the defaults`() {
        assertEquals(DocumentType.UNDEFINED, SettingsDataStore.documentTypeFromStored(null))
        assertEquals(CameraType.STANDARD, SettingsDataStore.cameraTypeFromStored(null, null))
    }

    @Test
    fun `a stored camera type is read back unchanged`() {
        SettingsDataStore.SELECTABLE_CAMERA_TYPES.forEach { type ->
            assertEquals(type, SettingsDataStore.cameraTypeFromStored(type.name, DocumentType.ID.name))
        }
    }

    @Test
    fun `without a stored camera type a document type that is now a camera type is carried over`() {
        assertEquals(
            CameraType.PROOF_OF_ADDRESS,
            SettingsDataStore.cameraTypeFromStored(null, DocumentType.PROOF_OF_ADDRESS.name)
        )
        assertEquals(
            CameraType.MRZ_DOCUMENT,
            SettingsDataStore.cameraTypeFromStored(null, DocumentType.MRZ_DOCUMENT.name)
        )
    }

    @Test
    fun `a stored camera type wins over a document type that is now a camera type`() {
        val result = SettingsDataStore.cameraTypeFromStored(
            CameraType.STANDARD.name,
            DocumentType.MRZ_DOCUMENT.name
        )

        assertEquals(CameraType.STANDARD, result)
    }
}
