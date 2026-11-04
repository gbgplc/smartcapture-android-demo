package com.gbg.smartcapture.bigmagic.data

import com.gbg.smartcapture.bigmagic.data.OzoneMrzInput.Companion.KEY_BIRTH_DATE
import com.gbg.smartcapture.bigmagic.data.OzoneMrzInput.Companion.KEY_DOCUMENT_NUMBER
import com.gbg.smartcapture.bigmagic.data.OzoneMrzInput.Companion.KEY_EXPIRY_DATE
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Covers how the sample app turns the document camera's `mrzFields` into the values Ozone needs:
 * which keys are read, that values are passed through unchanged, and how absent or blank values
 * are reported.
 *
 * It does not check that the keys match what Stickman actually returns, or that Ozone accepts the
 * values; both need a real capture and chip read on device. The result is checked as
 * [OzoneMrzInput] rather than as `OzoneInputData`, whose fields are internal to the `ozone` module.
 */
class OzoneMrzInputTest {

    @Test
    fun `passes all three values through unchanged when present`() {
        val result = OzoneMrzInput.from(fields())

        assertEquals(
            OzoneMrzInput.Complete(
                documentNumber = "L898902C3",
                dateOfBirth = "740812",
                dateOfExpiration = "120415"
            ),
            result
        )
    }

    @Test
    fun `ignores keys other than the three it needs`() {
        val result = OzoneMrzInput.from(fields() + mapOf("Surname" to "ERIKSSON", "Nationality" to "UTO"))

        assertEquals(OzoneMrzInput.from(fields()), result)
    }

    @Test
    fun `reports the document number when it is missing`() {
        val result = OzoneMrzInput.from(fields() - KEY_DOCUMENT_NUMBER)

        assertEquals(OzoneMrzInput.Incomplete(listOf(KEY_DOCUMENT_NUMBER)), result)
    }

    @Test
    fun `reports the birth date when it is missing`() {
        val result = OzoneMrzInput.from(fields() - KEY_BIRTH_DATE)

        assertEquals(OzoneMrzInput.Incomplete(listOf(KEY_BIRTH_DATE)), result)
    }

    @Test
    fun `reports the expiry date when it is missing`() {
        val result = OzoneMrzInput.from(fields() - KEY_EXPIRY_DATE)

        assertEquals(OzoneMrzInput.Incomplete(listOf(KEY_EXPIRY_DATE)), result)
    }

    @Test
    fun `treats a blank value as missing`() {
        val result = OzoneMrzInput.from(fields() + (KEY_EXPIRY_DATE to "  "))

        assertEquals(OzoneMrzInput.Incomplete(listOf(KEY_EXPIRY_DATE)), result)
    }

    @Test
    fun `reports every missing key in the order Ozone takes them`() {
        val result = OzoneMrzInput.from(mapOf(KEY_BIRTH_DATE to ""))

        assertEquals(
            OzoneMrzInput.Incomplete(listOf(KEY_DOCUMENT_NUMBER, KEY_BIRTH_DATE, KEY_EXPIRY_DATE)),
            result
        )
    }

    @Test
    fun `reports every key as missing when there is no MRZ`() {
        val result = OzoneMrzInput.from(null)

        assertEquals(
            OzoneMrzInput.Incomplete(listOf(KEY_DOCUMENT_NUMBER, KEY_BIRTH_DATE, KEY_EXPIRY_DATE)),
            result
        )
    }

    private fun fields(
        documentNumber: String = "L898902C3",
        birthDate: String = "740812",
        expiryDate: String = "120415"
    ) = mapOf(
        KEY_DOCUMENT_NUMBER to documentNumber,
        KEY_BIRTH_DATE to birthDate,
        KEY_EXPIRY_DATE to expiryDate
    )
}
