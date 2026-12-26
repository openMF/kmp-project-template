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
import kpt.core.database.ledger.entity.BudgetEntity
import kpt.core.model.ledger.TransactionCategory

/**
 * Data-access object for the `money_budgets` table (F2 budgets).
 *
 * Reads are reactive [Flow]s scoped to a month; writes are `suspend`. The budgets screen joins
 * [observeForMonth] against [TransactionDao.observeCategorySpend] for the same month to render
 * spent-vs-limit. [getByCategoryMonth] lets the repository find and overwrite an existing budget so
 * the unique `(category, yearMonth)` index is never violated.
 */
@DbDao
@Dao
interface BudgetDao {

    /** Observe a month's budgets. Emits on every change. */
    @Query("SELECT * FROM money_budgets WHERE yearMonth = :yearMonth ORDER BY category ASC")
    fun observeForMonth(yearMonth: String): Flow<List<BudgetEntity>>

    /** Observe a single budget by [id]. Emits `null` if it has been deleted. Backs the write store. */
    @Query("SELECT * FROM money_budgets WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<BudgetEntity?>

    /** One-shot read of the budget for a category + month, or null — used to overwrite in place. */
    @Query("SELECT * FROM money_budgets WHERE category = :category AND yearMonth = :yearMonth LIMIT 1")
    suspend fun getByCategoryMonth(category: TransactionCategory, yearMonth: String): BudgetEntity?

    /** Insert-or-replace. The `id` is the primary key, so re-saving overwrites. */
    @Upsert(entity = BudgetEntity::class)
    suspend fun upsert(entity: BudgetEntity)

    /** Remove a budget by [id]. No-op if absent. */
    @Query("DELETE FROM money_budgets WHERE id = :id")
    suspend fun deleteById(id: String)

    /** Clears every row. Called on logout via `StoreCacheManager.clearAll()` and the store's `deleteAll`. */
    @Query("DELETE FROM money_budgets")
    suspend fun deleteAll()
}
