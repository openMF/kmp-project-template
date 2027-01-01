/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.database.ledger.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow
import kpt.core.base.database.annotation.DbDao
import kpt.core.database.ledger.entity.TransactionEntity
import kpt.core.model.ledger.TransactionCategory

/**
 * Data-access object for the `money_transactions` table (F2).
 *
 * Reads are reactive [Flow]s scoped to a month ([yearMonth] `YYYY-MM`), the F2 month-scoped-read
 * showcase: the list ([observeForMonth], newest first), the month income/expense sums
 * ([observeMonthIncome]/[observeMonthExpense], SQL `SUM`), and the per-category expense group-by
 * ([observeCategorySpend], SQL `GROUP BY` → [CategorySpendRow]) all run as plain indexed
 * `WHERE yearMonth = …` queries. `COALESCE(…, 0.0)` keeps an empty month at zero. Writes are `suspend`.
 */
@DbDao
@Dao
interface TransactionDao {

    /** Observe a month's transactions, newest first. Emits on every change. */
    @Query("SELECT * FROM money_transactions WHERE yearMonth = :yearMonth ORDER BY occurredAtMs DESC, createdAtMs DESC")
    fun observeForMonth(yearMonth: String): Flow<List<TransactionEntity>>

    /** Observe a single transaction by [id]. Emits `null` if it has been deleted. */
    @Query("SELECT * FROM money_transactions WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<TransactionEntity?>

    /** One-shot read for non-reactive callers (mappers, tests). */
    @Query("SELECT * FROM money_transactions WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): TransactionEntity?

    /** Reactive sum of INCOME amounts in the month. */
    @Query(
        "SELECT COALESCE(SUM(amount), 0.0) FROM money_transactions " +
            "WHERE yearMonth = :yearMonth AND type = 'INCOME'",
    )
    fun observeMonthIncome(yearMonth: String): Flow<Double>

    /** Reactive sum of EXPENSE amounts in the month. */
    @Query(
        "SELECT COALESCE(SUM(amount), 0.0) FROM money_transactions " +
            "WHERE yearMonth = :yearMonth AND type = 'EXPENSE'",
    )
    fun observeMonthExpense(yearMonth: String): Flow<Double>

    /**
     * Reactive per-category EXPENSE spend for the month — the group-by aggregation that the budgets
     * screen joins against each category's limit. Categories with no spend simply do not appear.
     */
    @Query(
        "SELECT category AS category, COALESCE(SUM(amount), 0.0) AS spent FROM money_transactions " +
            "WHERE yearMonth = :yearMonth AND type = 'EXPENSE' GROUP BY category",
    )
    fun observeCategorySpend(yearMonth: String): Flow<List<CategorySpendRow>>

    /** Insert-or-replace. The `id` is the primary key, so re-saving overwrites. */
    @Upsert(entity = TransactionEntity::class)
    suspend fun upsert(entity: TransactionEntity)

    /** Remove a transaction by [id]. No-op if absent. */
    @Query("DELETE FROM money_transactions WHERE id = :id")
    suspend fun deleteById(id: String)

    /**
     * Drop the account link on every transaction that referenced a now-deleted F1 account — the
     * transaction history is kept, only the dangling [TransactionEntity.accountId] is nulled.
     */
    @Query("UPDATE money_transactions SET accountId = NULL WHERE accountId = :accountId")
    suspend fun clearAccountLink(accountId: String)

    /** Clears every row. Called on logout via `StoreCacheManager.clearAll()` and the store's `deleteAll`. */
    @Query("DELETE FROM money_transactions")
    suspend fun deleteAll()
}

/**
 * Projection row for [TransactionDao.observeCategorySpend] — one category and its summed expense for
 * the month. The [category] column is read through the ledger converter.
 */
data class CategorySpendRow(
    /** The expense category. */
    val category: TransactionCategory,
    /** Total expense spent on [category] in the month (≥ 0). */
    val spent: Double,
)
