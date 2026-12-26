/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.data.ledger

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kpt.core.base.store.screen.ScreenDataStream
import kpt.core.model.ledger.MonthSummary
import kpt.core.model.ledger.Transaction

/**
 * Local-only ledger of income/expense transactions (F2). Read side is offline-local Store5
 * ([ScreenDataStream]); writes are per-item mutations. Every read is scoped to a `YYYY-MM` month.
 *
 * Recording or deleting a transaction that is linked to an F1 account also adjusts that account's
 * balance — the sanctioned cross-feature write seam (the only reach outside this feature's data).
 */
interface TransactionRepository {

    /** Reactive stream of a month's transactions, newest first (the list screen). */
    fun transactionsForMonth(yearMonth: String, scope: CoroutineScope): ScreenDataStream<List<Transaction>>

    /** Reactive stream of a single transaction (the detail screen); Empty when the id is absent. */
    fun transactionDetail(id: String, scope: CoroutineScope): ScreenDataStream<Transaction>

    /** Reactive income/expense/net totals for the month (the list header). */
    fun monthSummary(yearMonth: String): Flow<MonthSummary>

    /**
     * Insert or update a transaction. When [adjustLinkedAccount] is true and the transaction is
     * linked to an account, that account's balance is moved by the transaction's signed amount
     * (income adds, expense subtracts) and the previous version's effect (on an edit) is reversed
     * first, so re-saving never double-counts.
     */
    suspend fun upsert(transaction: Transaction, adjustLinkedAccount: Boolean = true)

    /**
     * Delete a transaction by id. When [adjustLinkedAccount] is true and it was linked to an account,
     * that account's balance is reverted by the transaction's signed amount.
     */
    suspend fun delete(id: String, adjustLinkedAccount: Boolean = true)
}
