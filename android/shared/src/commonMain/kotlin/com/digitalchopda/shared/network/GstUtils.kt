package com.digitalchopda.shared.network

import com.digitalchopda.shared.core.network.GstUtils as CanonicalGstUtils

/**
 * Legacy-package compatibility delegate to [com.digitalchopda.shared.core.network.GstUtils].
 */
object GstUtils {
    val GST_STATE_CODES: Map<String, String> get() = CanonicalGstUtils.GST_STATE_CODES

    fun getStateByCode(code: String): String? = CanonicalGstUtils.getStateByCode(code)

    fun getStateFromGstin(gstin: String): String? = CanonicalGstUtils.getStateFromGstin(gstin)

    fun resolveStateCode(gstin: String?, stateName: String?): String? =
        CanonicalGstUtils.resolveStateCode(gstin, stateName)

    fun extractPanFromGstin(gstin: String): String? = CanonicalGstUtils.extractPanFromGstin(gstin)

    fun isValidGstin(gstin: String): Boolean = CanonicalGstUtils.isValidGstin(gstin)
}
