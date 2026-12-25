/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.data.banking

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kpt.core.base.store.screen.ScreenDataStream
import kpt.core.model.banking.BillReminder

/**
 * User's bill reminders — purely local persistence, no remote sync.
 *
 * Backs the B4 Bill Reminders feature. Reads are reactive [Flow]s; writes are
 * `suspend`. As with [LoanRepository], the UI layer wraps writes in
 * `DraftSubmitHandler` for the offline-resilience polish.
 */
interface BillReminderRepository {

    /** Observe all reminders as a Store5-backed [ScreenDataStream] (offline-local) for read screens. */
    fun billRemindersStream(scope: CoroutineScope): ScreenDataStream<List<BillReminder>>

    /**
     * Store-backed detail read for ONE reminder — the read path an edit form hydrates from.
     * Mirrors [kpt.core.data.banking.LoanRepository.loanDetailStream]; absent id → Empty.
     */
    fun billReminderDetailStream(id: String, scope: CoroutineScope): ScreenDataStream<BillReminder>

    /**
     * Observe enabled bill reminders whose `dueDay` falls within the next
     * [maxDays] starting from today. The window wraps across the month boundary —
     * a reminder on day 3 *is* "upcoming" when today is day 30 and
     * [maxDays] >= 4.
     *
     * @param maxDays Lookahead horizon (inclusive). `0` returns reminders due today.
     */
    // A second read path over the bills table (S5-2) — fold into billRemindersStream.mapContent once the
    // dueDay window math moves to core/model. Until then the home widget + bills header lift it with
    // raw-flow: due-window DAO filter, consumed via asLocalScreenDataStream / combineContent
    fun observeUpcoming(maxDays: Int): Flow<List<BillReminder>>

    /** Insert-or-replace. Idempotent. */
    suspend fun upsert(bill: BillReminder)

    /** Delete by id. No-op if absent. */
    suspend fun delete(id: String)

    /**
     * Sum of [BillReminder.amount] across upcoming reminders within the same
     * window semantics as [observeUpcoming]. Powers the dashboard
     * "Due in next X days" tile.
     */
    // raw-flow: same due-window DAO query as observeUpcoming, summed; retire together with it (S5-2)
    fun observeTotalUpcomingAmount(maxDays: Int): Flow<Double>
}
