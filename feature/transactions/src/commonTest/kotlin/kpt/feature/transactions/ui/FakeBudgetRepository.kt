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
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kpt.core.base.store.screen.ScreenDataStream
import kpt.core.base.store.screen.ScreenState
import kpt.core.base.store.screen.screenDataStreamForTesting
import kpt.core.data.ledger.BudgetRepository
import kpt.core.model.ledger.Budget
import kpt.core.model.ledger.BudgetSummary
import kpt.core.model.ledger.CategorySpend
import kpt.core.model.ledger.TransactionCategory

/**
 * In-memory [BudgetRepository] for feature-level VM tests. Budgets live in a [MutableStateFlow];
 * per-category expense is test-seeded ([seedSpend]) so [categorySpend] can fold the same join the
 * production repository does (expense group-by vs each limit), and [budgetSummary] rolls it up.
 * [lastUpsert] records the save contract.
 */
internal class FakeBudgetRepository : BudgetRepository {

    private val budgets = MutableStateFlow<List<Budget>>(emptyList())
    private val spend = MutableStateFlow<Map<TransactionCategory, Double>>(emptyMap())

    /** The last (category, yearMonth, amount) written through [upsertBudget]. */
    var lastUpsert: Triple<TransactionCategory, String, Double>? = null
        private set

    /** Seed the budgets. */
    fun seed(vararg items: Budget) {
        budgets.value = items.toList()
    }

    /** Seed per-category expense spend (what the transactions group-by would produce). */
    fun seedSpend(vararg pairs: Pair<TransactionCategory, Double>) {
        spend.value = pairs.toMap()
    }

    override fun budgetsForMonth(yearMonth: String, scope: CoroutineScope): ScreenDataStream<List<Budget>> =
        screenDataStreamForTesting(
            budgets.map { rows -> if (rows.isEmpty()) ScreenState.Empty else ScreenState.Content(rows) },
        )

    override fun categorySpend(yearMonth: String): Flow<List<CategorySpend>> = combine(budgets, spend) { b, s ->
        val limitByCat = b.associate { it.category to it.amountLimit }
        (limitByCat.keys + s.keys)
            .map { cat -> CategorySpend(category = cat, spent = s[cat] ?: 0.0, limit = limitByCat[cat]) }
            .sortedByDescending { it.spent }
    }

    override fun budgetSummary(yearMonth: String): Flow<BudgetSummary> = combine(budgets, spend) { b, s ->
        BudgetSummary(totalBudgeted = b.sumOf { it.amountLimit }, totalSpent = s.values.sum())
    }

    override suspend fun upsertBudget(category: TransactionCategory, yearMonth: String, amountLimit: Double) {
        lastUpsert = Triple(category, yearMonth, amountLimit)
        budgets.value = budgets.value.filterNot { it.category == category && it.yearMonth == yearMonth } +
            Budget("bdg-${budgets.value.size + 1}", category, yearMonth, amountLimit, 0L, 0L)
    }

    override suspend fun deleteBudget(id: String) {
        budgets.value = budgets.value.filterNot { it.id == id }
    }
}
