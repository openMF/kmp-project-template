/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.database.ledger.entity

import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey
import kpt.core.base.database.annotation.DbEntity
import kpt.core.model.ledger.TransactionCategory
import kpt.core.model.ledger.TransactionType

/**
 * Persistent row for one ledger transaction (F2 Transactions & budgets). Stored locally only.
 *
 * Mirrors [kpt.core.model.ledger.Transaction]; mapping lives in `core/store/ledger/`. The enum
 * columns [type] + [category] are handled by [kpt.core.database.ledger.converter.LedgerTypeConverters]
 * (TEXT). [yearMonth] is a DERIVED `YYYY-MM` column written alongside [occurredAtMs] so the
 * month-scoped list, the month income/expense sums and the per-category spend group-by are plain
 * indexed `WHERE yearMonth = …` queries — the F2 month-scoped-reactive-read showcase. It is not part
 * of the domain model (recomputed on every write from [occurredAtMs]).
 */
@DbEntity
@Entity(
    tableName = "money_transactions",
    indices = [Index("yearMonth"), Index("category")],
)
data class TransactionEntity(
    /** Client-generated UUID. Primary key. */
    @PrimaryKey
    val id: String,
    /** Income or expense — drives the sign and the budget/spend split. */
    val type: TransactionType,
    /** Magnitude, always ≥ 0; the sign comes from [type]. */
    val amount: Double,
    /** Spending/earning category — drives grouping, icons and budgets. */
    val category: TransactionCategory,
    /** The F1 account this moved money in/out of, or null if unlinked. */
    val accountId: String?,
    /** Optional free-text memo. */
    val note: String?,
    /** Epoch millis of when the transaction happened (its ledger date). */
    val occurredAtMs: Long,
    /** Derived `YYYY-MM` of [occurredAtMs] — the month bucket every F2 query filters on. */
    val yearMonth: String,
    /** Epoch millis when the row was added. */
    val createdAtMs: Long,
    /** Epoch millis of the most recent edit. */
    val updatedAtMs: Long,
)
