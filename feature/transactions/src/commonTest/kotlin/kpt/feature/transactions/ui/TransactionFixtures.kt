/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
@file:OptIn(ExperimentalTime::class)

package kpt.feature.transactions.ui

import kpt.core.model.ledger.Budget
import kpt.core.model.ledger.Transaction
import kpt.core.model.ledger.TransactionCategory
import kpt.core.model.ledger.TransactionType
import kpt.core.model.ledger.currentYearMonth
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

/** A transaction dated NOW (so it lands in the month the VMs query via currentYearMonth()). */
internal fun sampleTransaction(
    id: String = "txn-1",
    type: TransactionType = TransactionType.EXPENSE,
    amount: Double = 42.0,
    category: TransactionCategory = TransactionCategory.FOOD,
    accountId: String? = null,
    note: String? = null,
): Transaction {
    val now = Clock.System.now().toEpochMilliseconds()
    return Transaction(
        id = id,
        type = type,
        amount = amount,
        category = category,
        accountId = accountId,
        note = note,
        occurredAtMs = now,
        createdAtMs = now,
        updatedAtMs = now,
    )
}

/** A budget for the current month. */
internal fun sampleBudget(
    id: String = "bdg-1",
    category: TransactionCategory = TransactionCategory.FOOD,
    amountLimit: Double = 100.0,
): Budget = Budget(
    id = id,
    category = category,
    yearMonth = currentYearMonth(),
    amountLimit = amountLimit,
    createdAtMs = 0L,
    updatedAtMs = 0L,
)
