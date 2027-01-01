/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.database.ledger.converter

import androidx.room3.ColumnTypeConverter
import kpt.core.base.database.annotation.DbConverters
import kpt.core.model.ledger.TransactionCategory
import kpt.core.model.ledger.TransactionType

/**
 * Room 3 [ColumnTypeConverter]s for the ledger-domain tables (`money_transactions`, `money_budgets`).
 *
 * [TransactionType] and [TransactionCategory] persist as their enum `name` (TEXT) — the same literals
 * the month-sum and group-by queries in `TransactionDao` match on (`'EXPENSE'`). Adding an enum entry
 * is forward-compatible; renaming or removing one needs a data migration (and the query literals).
 *
 * Registered on `kpt.core.database.AppDatabase` via `@ColumnTypeConverters`.
 */
@DbConverters
class LedgerTypeConverters {

    /** Stores a [TransactionType] as its enum name. */
    @ColumnTypeConverter
    fun fromTransactionType(value: TransactionType): String = value.name

    /** Reads a [TransactionType] back. Throws on an unknown name — a rename needs a migration. */
    @ColumnTypeConverter
    fun toTransactionType(value: String): TransactionType = TransactionType.valueOf(value)

    /** Stores a [TransactionCategory] as its enum name. */
    @ColumnTypeConverter
    fun fromTransactionCategory(value: TransactionCategory): String = value.name

    /** Reads a [TransactionCategory] back. Throws on an unknown name — a rename needs a migration. */
    @ColumnTypeConverter
    fun toTransactionCategory(value: String): TransactionCategory = TransactionCategory.valueOf(value)
}
