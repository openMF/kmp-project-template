/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
@file:OptIn(ExperimentalUuidApi::class, ExperimentalTime::class)

package kpt.core.data.ledger.impl

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kpt.core.base.data.annotation.FromStore
import kpt.core.base.data.annotation.RepositoryBinding
import kpt.core.base.store.screen.FetchPolicy
import kpt.core.base.store.screen.ScreenDataStream
import kpt.core.base.store.screen.asScreenStream
import kpt.core.data.ledger.BudgetRepository
import kpt.core.database.ledger.dao.BudgetDao
import kpt.core.database.ledger.dao.TransactionDao
import kpt.core.model.ledger.Budget
import kpt.core.model.ledger.BudgetSummary
import kpt.core.model.ledger.CategorySpend
import kpt.core.model.ledger.TransactionCategory
import kpt.core.store.config.AppCacheKeys
import kpt.core.store.config.AppStoreIds
import org.mobilenativefoundation.store.store5.MutableStore
import org.mobilenativefoundation.store.store5.Store
import org.mobilenativefoundation.store.store5.StoreWriteRequest
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/**
 * Local-only impl of [BudgetRepository].
 *
 * [budgetsForMonth] builds the offline-local [ScreenDataStream] (CACHE_ONLY) over the domain-emitting
 * `provideBudgetsStore`, keyed by month. [categorySpend] + [budgetSummary] are COMPUTED reactive
 * joins of the budgets with the month's per-category expense group-by ([TransactionDao]). Writes go
 * through the per-item budget write store, reusing an existing row's id so the unique
 * `(category, yearMonth)` index is never violated.
 */
@RepositoryBinding(binds = BudgetRepository::class)
internal class BudgetRepositoryImpl(
    @FromStore(AppStoreIds.Budgets) private val budgetsStore: Store<String, List<Budget>>,
    @FromStore(AppStoreIds.BudgetsMutable) private val budgetsWriteStore: MutableStore<String, Budget>,
    private val budgetDao: BudgetDao,
    private val transactionDao: TransactionDao,
) : BudgetRepository {

    override fun budgetsForMonth(yearMonth: String, scope: CoroutineScope): ScreenDataStream<List<Budget>> =
        budgetsStore.asScreenStream(
            key = yearMonth,
            cacheKey = AppCacheKeys.Budgets.month(yearMonth),
            scope = scope,
            fetchPolicy = FetchPolicy.CACHE_ONLY,
            isEmpty = { it.isEmpty() },
        )

    override fun categorySpend(yearMonth: String): Flow<List<CategorySpend>> = combine(
        budgetDao.observeForMonth(yearMonth),
        transactionDao.observeCategorySpend(yearMonth),
    ) { budgets, spendRows ->
        val spentByCategory: Map<TransactionCategory, Double> = spendRows.associate { it.category to it.spent }
        val limitByCategory: Map<TransactionCategory, Double> = budgets.associate { it.category to it.amountLimit }
        // One row per category that has a budget OR any spend; unbudgeted spend shows limit = null.
        (limitByCategory.keys + spentByCategory.keys)
            .map { category ->
                CategorySpend(
                    category = category,
                    spent = spentByCategory[category] ?: 0.0,
                    limit = limitByCategory[category],
                )
            }
            .sortedByDescending { it.spent }
    }

    override fun budgetSummary(yearMonth: String): Flow<BudgetSummary> = combine(
        budgetDao.observeForMonth(yearMonth),
        transactionDao.observeMonthExpense(yearMonth),
    ) { budgets, totalExpense ->
        BudgetSummary(totalBudgeted = budgets.sumOf { it.amountLimit }, totalSpent = totalExpense)
    }

    override suspend fun upsertBudget(category: TransactionCategory, yearMonth: String, amountLimit: Double) {
        val now = Clock.System.now().toEpochMilliseconds()
        val existing = budgetDao.getByCategoryMonth(category, yearMonth)
        val budget = Budget(
            id = existing?.id ?: Uuid.random().toString(),
            category = category,
            yearMonth = yearMonth,
            amountLimit = amountLimit,
            createdAtMs = existing?.createdAtMs ?: now,
            updatedAtMs = now,
        )
        budgetsWriteStore.write(StoreWriteRequest.of<String, Budget, Any>(key = budget.id, value = budget))
    }

    override suspend fun deleteBudget(id: String) {
        budgetsWriteStore.clear(id)
    }
}
