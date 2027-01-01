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
import kpt.core.model.ledger.Budget
import kpt.core.model.ledger.BudgetSummary
import kpt.core.model.ledger.CategorySpend
import kpt.core.model.ledger.TransactionCategory

/**
 * Monthly per-category budgets and the computed spent-vs-limit read (F2). Purely local, no sync.
 *
 * [budgetsForMonth] is the store-backed [ScreenDataStream] that drives the budgets screen's state
 * (empty = no budgets set this month). [categorySpend] is the COMPUTED budget-vs-actual projection —
 * it joins the month's per-category expense group-by against each category's limit, the F2 aggregation
 * showcase. [budgetSummary] rolls up total budgeted vs total spent for the header.
 */
interface BudgetRepository {

    /** Reactive stream of a month's budgets (store-backed) — drives the budgets screen state. */
    fun budgetsForMonth(yearMonth: String, scope: CoroutineScope): ScreenDataStream<List<Budget>>

    /**
     * Reactive budget-vs-actual rows for the month: one [CategorySpend] per category that has a
     * budget OR any spend, newest-spend first. A category with spend but no budget has `limit = null`.
     */
    fun categorySpend(yearMonth: String): Flow<List<CategorySpend>>

    /** Reactive total-budgeted vs total-spent for the month (the budgets header). */
    fun budgetSummary(yearMonth: String): Flow<BudgetSummary>

    /**
     * Set (or overwrite) the monthly limit for a category. Reuses the existing row's id when a budget
     * for [category] + [yearMonth] already exists, so the unique index is never violated.
     */
    suspend fun upsertBudget(category: TransactionCategory, yearMonth: String, amountLimit: Double)

    /** Delete a budget by id. No-op if absent. */
    suspend fun deleteBudget(id: String)
}
