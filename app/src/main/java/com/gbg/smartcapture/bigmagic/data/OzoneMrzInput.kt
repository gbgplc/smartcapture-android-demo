package com.gbg.smartcapture.bigmagic.data

/**
 * The three MRZ values Ozone needs to unlock an NFC chip, taken from the `mrzFields` the document
 * camera returns for an MRZ document capture.
 */
internal sealed interface OzoneMrzInput {

    /**
     * Every value is present and can be handed to Ozone as is: the document camera only returns an
     * MRZ whose check digits were valid, already in the format Ozone expects.
     */
    data class Complete(
        val documentNumber: String,
        val dateOfBirth: String,
        val dateOfExpiration: String
    ) : OzoneMrzInput

    /**
     * At least one value is absent or blank.
     *
     * @param missingKeys the `mrzFields` keys that could not be used, in the order Ozone takes them
     */
    data class Incomplete(val missingKeys: List<String>) : OzoneMrzInput

    companion object {
        const val KEY_DOCUMENT_NUMBER = "DocumentNumber"
        const val KEY_BIRTH_DATE = "BirthDate"
        const val KEY_EXPIRY_DATE = "ExpiryDate"

        private val REQUIRED_KEYS = listOf(KEY_DOCUMENT_NUMBER, KEY_BIRTH_DATE, KEY_EXPIRY_DATE)

        fun from(mrzFields: Map<String, String>?): OzoneMrzInput {
            val missingKeys = REQUIRED_KEYS.filter { mrzFields?.get(it).isNullOrBlank() }
            if (mrzFields == null || missingKeys.isNotEmpty()) {
                return Incomplete(missingKeys)
            }
            return Complete(
                documentNumber = mrzFields.getValue(KEY_DOCUMENT_NUMBER),
                dateOfBirth = mrzFields.getValue(KEY_BIRTH_DATE),
                dateOfExpiration = mrzFields.getValue(KEY_EXPIRY_DATE)
            )
        }
    }
}
