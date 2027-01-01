/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.data.debts

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kpt.core.base.store.screen.ScreenDataStream
import kpt.core.model.debts.Debt
import kpt.core.model.debts.DebtPayment

/**
 * Local-only debts & payoff (F4). Read side is offline-local Store5 ([ScreenDataStream]); payoff is
 * folded from each debt's balance vs original. Writes are per-item mutations through the store.
 *
 * Logging a payment reduces the debt's balance and, when linked to an F1 account, debits that
 * account — the sanctioned cross-feature write seam (the only reach outside this feature's data).
 */
interface DebtRepository {

    /** Reactive stream of all debts (the list screen reorders by payoff strategy in-domain). */
    fun debts(scope: CoroutineScope): ScreenDataStream<List<Debt>>

    /** Reactive stream of a single debt (the detail screen); Empty when the id is absent/deleted. */
    fun debtDetail(id: String, scope: CoroutineScope): ScreenDataStream<Debt>

    /** Total owed across every debt (the list hero). */
    fun totalOwed(): Flow<Double>

    /** Payment history for one debt, newest first (the detail list). */
    fun payments(debtId: String): Flow<List<DebtPayment>>

    /** Insert or update a debt. */
    suspend fun upsert(debt: Debt)

    /** Delete a debt and all its payments. */
    suspend fun delete(debtId: String)

    /**
     * Record a payment toward a debt: inserts the [DebtPayment], reduces the debt's balance by the
     * amount (floored at 0), and — when [DebtPayment.accountId] is set — debits the linked F1
     * account by the amount (the cross-feature seam).
     */
    suspend fun recordPayment(payment: DebtPayment)
}
