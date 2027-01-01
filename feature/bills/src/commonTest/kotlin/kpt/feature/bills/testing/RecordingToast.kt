/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.bills.testing

import com.mobilebytelabs.kmptoolkit.toast.ToastDispatcher
import com.mobilebytelabs.kmptoolkit.toast.ToastDuration
import com.mobilebytelabs.kmptoolkit.toast.ToastPosition
import com.mobilebytelabs.kmptoolkit.toast.ToastResult
import com.mobilebytelabs.kmptoolkit.toast.ToastStyle

/**
 * Recording [ToastDispatcher] for screen tests — captures every dispatched message so a test can
 * assert the localized batch outcome ("2 bills marked paid") without the shell's toast host.
 */
internal class RecordingToast : ToastDispatcher {
    /** Every message dispatched, in order. */
    val messages = mutableListOf<String>()

    override suspend fun showToast(
        message: String,
        actionLabel: String?,
        duration: ToastDuration,
        position: ToastPosition,
        style: ToastStyle,
    ): ToastResult {
        messages += message
        return ToastResult.DISMISSED
    }
}
