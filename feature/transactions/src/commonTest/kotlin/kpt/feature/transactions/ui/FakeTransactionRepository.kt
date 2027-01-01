/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
@file:OptIn(kpt.core.base.store.screen.ExperimentalScreenDataStreamTestingApi::class)

package kpt.feature.transactions.ui

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kpt.core.base.store.screen.ScreenDataStream
import kpt.core.base.store.screen.ScreenState
import kpt.core.base.store.screen.screenDataStreamForTesting
import kpt.core.data.ledger.TransactionRepository
import kpt.core.model.ledger.MonthSummary
import kpt.core.model.ledger.Transaction
import kpt.core.model.ledger.TransactionType
import kpt.core.model.ledger.yearMonthOf

/**
 * In-memory [TransactionRepository] for feature-level VM tests — no Room, no Store5. Mirrors the
 * production month scoping (by [yearMonthOf]) and the income/expense/net fold. [lastUpsert] +
 * [lastAdjustLinkedAccount] let the edit-form test assert the save contract (including the
 * cross-feature balance-seam flag) without a real account repository.
 */
internal class FakeTransactionRepository : TransactionRepository {

    private val transactions = MutableStateFlow<List<Transaction>>(emptyList())

    /** The last transaction written, and whether the account-balance seam was requested. */
    var lastUpsert: Transaction? = null
        private set
    var lastAdjustLinkedAccount: Boolean? = null
        private set

    /** Synchronous seed for tests. */
    fun seed(vararg items: Transaction) {
        transactions.value = items.toList()
    }

    private fun forMonth(ym: String) = transactions.map { rows ->
        rows.filter { yearMonthOf(it.occurredAtMs) == ym }.sortedByDescending { it.occurredAtMs }
    }

    override fun transactionsForMonth(yearMonth: String, scope: CoroutineScope): ScreenDataStream<List<Transaction>> =
        screenDataStreamForTesting(
            forMonth(yearMonth).map { rows -> if (rows.isEmpty()) ScreenState.Empty else ScreenState.Content(rows) },
        )

    override fun transactionDetail(id: String, scope: CoroutineScope): ScreenDataStream<Transaction> =
        screenDataStreamForTesting(
            transactions.map { rows ->
                rows.firstOrNull { it.id == id }?.let { ScreenState.Content(it) } ?: ScreenState.Empty
            },
        )

    override fun monthSummary(yearMonth: String): Flow<MonthSummary> = forMonth(yearMonth).map { rows ->
        MonthSummary(
            income = rows.filter { it.type == TransactionType.INCOME }.sumOf { it.amount },
            expense = rows.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount },
        )
    }

    override suspend fun upsert(transaction: Transaction, adjustLinkedAccount: Boolean) {
        lastUpsert = transaction
        lastAdjustLinkedAccount = adjustLinkedAccount
        transactions.value = transactions.value.filterNot { it.id == transaction.id } + transaction
    }

    override suspend fun delete(id: String, adjustLinkedAccount: Boolean) {
        transactions.value = transactions.value.filterNot { it.id == id }
    }
}
