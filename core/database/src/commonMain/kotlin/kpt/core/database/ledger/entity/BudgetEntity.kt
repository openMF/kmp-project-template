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

/**
 * Persistent row for a monthly per-category spend limit (F2 budgets). Stored locally only.
 *
 * Mirrors [kpt.core.model.ledger.Budget]; mapping lives in `core/store/ledger/`. The [category]
 * enum column is handled by [kpt.core.database.ledger.converter.LedgerTypeConverters] (TEXT). The
 * unique `(category, yearMonth)` index enforces one budget per category per month, so an `@Upsert`
 * keyed by that pair replaces rather than duplicates.
 */
@DbEntity
@Entity(
    tableName = "money_budgets",
    indices = [
        Index("yearMonth"),
        Index(value = ["category", "yearMonth"], unique = true),
    ],
)
data class BudgetEntity(
    /** Client-generated UUID. Primary key. */
    @PrimaryKey
    val id: String,
    /** The category this limit applies to. Unique per [yearMonth]. */
    val category: TransactionCategory,
    /** The month the limit applies to, as ISO `YYYY-MM`. */
    val yearMonth: String,
    /** The spend cap for the month. */
    val amountLimit: Double,
    /** Epoch millis when the budget was set. */
    val createdAtMs: Long,
    /** Epoch millis of the most recent edit. */
    val updatedAtMs: Long,
)
