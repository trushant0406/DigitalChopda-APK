package com.digitalchopda.shared

import com.digitalchopda.shared.core.network.GstUtils
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class Batch3AuditFixesTest {

    @Test
    fun gstUtilsRecognizesAndhraPradesh37AndOtherTerritory97() {
        assertEquals("37", GstUtils.resolveStateCode("37AAAAA0000A1Z5", null))
        assertEquals("Andhra Pradesh", GstUtils.getStateByCode("37"))
        assertEquals("Other Territory", GstUtils.getStateByCode("97"))
        assertEquals("37", GstUtils.resolveStateCode(null, "Andhra Pradesh"))
    }

    @Test
    fun gstUtilsValidatesStateCodeAndMod36Checksum() {
        val base14 = "27AAPFU0939F1Z"
        val check = GstUtils.computeGstinCheckDigit(base14)
        val validGstin = base14 + check
        assertTrue(GstUtils.isValidGstin(validGstin), "Expected $validGstin to be valid")
        assertTrue(GstUtils.hasValidGstinChecksum(validGstin), "Expected valid Mod-36 checksum")

        val badCheckChar = if (check == '0') '1' else '0'
        assertFalse(GstUtils.hasValidGstinChecksum(base14 + badCheckChar), "Bad check digit must fail checksum helper")

        val badStateBase = "98AAPFU0939F1Z"
        val badStateGstin = badStateBase + GstUtils.computeGstinCheckDigit(badStateBase)
        assertFalse(GstUtils.isValidGstin(badStateGstin), "Unknown state code 98 must fail")
    }
}
