/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.loans.ui

import com.mobilebytelabs.kmptoolkit.toast.ToastDispatcher
import com.mobilebytelabs.kmptoolkit.toast.ToastDuration
import com.mobilebytelabs.kmptoolkit.toast.ToastPosition
import com.mobilebytelabs.kmptoolkit.toast.ToastResult
import com.mobilebytelabs.kmptoolkit.toast.ToastStyle
import io.github.mobilebytelabs.kmptoolkit.firebase.analytics.AnalyticsEvent
import io.github.mobilebytelabs.kmptoolkit.firebase.analytics.AnalyticsHelper
import kpt.core.firebase.loans.LoansAnalyticsTracker

/** Records every event type the loans ViewModels raise — the assertable end of [LoansAnalyticsTracker]. */
class RecordingAnalytics : AnalyticsHelper {
    val events = mutableListOf<AnalyticsEvent>()
    override fun logEvent(event: AnalyticsEvent) {
        events += event
    }
}

/** A real [LoansAnalyticsTracker] over a [RecordingAnalytics], so tests assert the tracker's banding too. */
fun recordingLoansTracker(analytics: RecordingAnalytics = RecordingAnalytics()): LoansAnalyticsTracker =
    LoansAnalyticsTracker(analytics)

/** Records what a SCREEN dispatches to the toast queue (the screen localizes; the ViewModel only emits the event). */
class RecordingToast : ToastDispatcher {
    val messages = mutableListOf<String>()
    override suspend fun showToast(
        message: String,
        title: String?,
        duration: ToastDuration,
        position: ToastPosition,
        style: ToastStyle,
    ): ToastResult {
        messages += message
        return ToastResult.DISMISSED
    }
}
