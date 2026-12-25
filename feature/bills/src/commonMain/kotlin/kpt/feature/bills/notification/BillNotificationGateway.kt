/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.bills.notification

import kpt.core.base.sync.WorkScheduler
import kpt.core.base.sync.infra.Notifier
import kotlin.time.Clock
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.ExperimentalTime

/** Schedules, replaces and cancels the one-shot notification that reminds the user a bill is due. */
interface BillNotificationGateway {
    /** Schedule (or replace) a notification for the given bill. */
    suspend fun schedule(bill: BillReminderSchedule)

    /** Cancel a single bill's pending notification. */
    suspend fun cancel(billId: String)

    /** Cancel every pending bill-reminder notification. */
    suspend fun cancelAll()
}

/**
 * Maps bill reminders onto the cross-platform `sync` infra. Per-bill scheduling and cancellation go through
 * the [Notifier] façade — the notifier capability showcase (KMPPT-128): `scheduleAfter` claims the bill's
 * replaceable slot by [uniqueName][BillNotificationGatewayImpl.Companion.uniqueName], and `cancel` drops it
 * by that same name. [cancelAll] is the one operation the façade cannot express — it clears a WHOLE tag at
 * once, with no id in hand — so it stays on the lower-level [WorkScheduler] by [TAG_BILL_REMINDER].
 */
class BillNotificationGatewayImpl(
    private val notifier: Notifier,
    private val workScheduler: WorkScheduler,
) : BillNotificationGateway {

    @OptIn(ExperimentalTime::class)
    override suspend fun schedule(bill: BillReminderSchedule) {
        val delayMs = bill.triggerAtMs - Clock.System.now().toEpochMilliseconds()
        // Past instant — silently drop; callers re-compute the next occurrence.
        if (delayMs <= 0L) return
        notifier.scheduleAfter(
            title = bill.title,
            body = bill.body,
            delay = delayMs.milliseconds,
            uniqueName = uniqueName(bill.billId),
            channelId = CHANNEL_ID,
            tags = listOf(TAG_BILL_REMINDER, tagFor(bill.billId)),
        )
    }

    override suspend fun cancel(billId: String) = notifier.cancel(uniqueName(billId))

    override suspend fun cancelAll() = workScheduler.cancelWorkByTag(TAG_BILL_REMINDER)

    /** Channel and request-code constants. */
    companion object {
        /** Android notification channel for bill reminders (created by the host app's `App.onCreate`). */
        const val CHANNEL_ID: String = "bill_reminders"

        /** Shared tag on every bill-reminder request — lets [cancelAll] cancel them all at once. */
        const val TAG_BILL_REMINDER: String = "bill_reminder"

        /** Per-bill unique-work name — re-scheduling the same id REPLACEs the prior request. */
        fun uniqueName(billId: String): String = "bill_reminder_$billId"

        /** Per-bill cancel tag — carried so [cancelAll]'s tag sweep still reaches this bill's request. */
        fun tagFor(billId: String): String = "bill_reminder_$billId"
    }
}
