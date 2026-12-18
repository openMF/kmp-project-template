/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.loans

import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kpt.core.base.sync.NotificationContent
import kpt.core.base.sync.WorkHandle
import kpt.core.base.sync.WorkMode
import kpt.core.base.sync.WorkScheduler
import kpt.core.base.sync.infra.SyncManager
import kpt.core.model.banking.Loan
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

/**
 * Cross-module proof-of-concept demonstrating consumer use of the sync layer.
 *
 * The `feature/loans` module has ZERO direct dep on `worker-kmp` internals — it consumes only
 * `core-base/sync`'s [WorkScheduler] (schedule a specific notification) + [SyncManager] (the global
 * sync affordance). The implementations live in `core-base/sync`.
 *
 * Two demo behaviours:
 *  1. **Due-date reminder** — schedules a foreground notification 1 day before the loan's `dueAt`.
 *  2. **Pull-to-refresh** — triggers a data sync via [SyncManager.requestSync], which enqueues every
 *     `sync`-tagged worker (plural); observe progress via [SyncManager.isSyncing].
 */
@OptIn(ExperimentalTime::class)
public class LoanReminderUseCase(
    private val scheduler: WorkScheduler,
    private val syncManager: SyncManager,
    private val now: () -> Instant = { Clock.System.now() },
    private val timeZone: TimeZone = TimeZone.currentSystemDefault(),
) {

    /**
     * Schedule a notification that fires 1 day before [Loan.nextDueDate]
     * (interpreted at start-of-day in the local time zone). Foreground mode
     * requests Android expedited execution (silent fallback on quota exhaustion).
     *
     * @return null if the due-date lands within the 1-day lead window or in the
     *   past; otherwise the [WorkHandle] for the scheduled notification.
     */
    public suspend fun scheduleDueDateReminder(loan: Loan): WorkHandle? {
        val dueInstant = loan.nextDueDate.atStartOfDayIn(timeZone)
        val delayFromNow = dueInstant - now() - 1.days
        if (delayFromNow.isNegative()) return null
        return scheduler.scheduleNotification(
            content = NotificationContent(
                title = "Loan payment due tomorrow",
                body = "${loan.name} — \$${formatAmount(loan.monthlyPayment)} due ${loan.nextDueDate}",
            ),
            delay = delayFromNow,
            mode = WorkMode.Foreground,
        )
    }

    /**
     * Pull-to-refresh handler — kicks every `sync`-tagged worker.
     * Progress is observable via [SyncManager.isSyncing].
     */
    public fun refreshLoansData(): Unit = syncManager.requestSync()

    private fun formatAmount(value: Double): String {
        val rounded = (value * 100).toLong() / 100.0
        return rounded.toString()
    }
}
