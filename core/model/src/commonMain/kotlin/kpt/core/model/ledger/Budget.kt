/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.model.ledger

import kotlinx.serialization.Serializable

/**
 * A monthly spend limit for one [TransactionCategory] — purely local, no remote sync.
 *
 * Backs the budgets half of F2. A budget is scoped to a [yearMonth] (ISO `YYYY-MM`) so a user can
 * set a different limit each month; the budgets screen joins the expense transactions of that month,
 * grouped by category, against the matching budget to show spent-vs-limit.
 *
 * @property id Stable identifier (client-generated UUID). Primary key.
 * @property category The category this limit applies to. Unique per [yearMonth].
 * @property yearMonth The month the limit applies to, as ISO `YYYY-MM` (e.g. "2026-12").
 * @property amountLimit The spend cap for the month, in the user's currency.
 * @property createdAtMs Epoch millis when the budget was set.
 * @property updatedAtMs Epoch millis of the most recent edit.
 */
@Serializable
data class Budget(
    val id: String,
    val category: TransactionCategory,
    val yearMonth: String,
    val amountLimit: Double,
    val createdAtMs: Long,
    val updatedAtMs: Long,
)

/**
 * Computed budget-vs-actual row for one category in a month — the budgets screen's read model.
 *
 * Joins a [Budget] (the limit) with the summed expense transactions of the same category + month
 * (the [spent]). Not persisted; built at the repository/VM layer from the two reactive sources.
 *
 * @property category The category.
 * @property spent Total expense spent on this category this month (always ≥ 0).
 * @property limit The monthly budget cap, or null if no budget is set for the category.
 */
@Serializable
data class CategorySpend(
    val category: TransactionCategory,
    val spent: Double,
    val limit: Double?,
) {
    /** Fraction of the budget used in [0, ∞); null when there is no limit. Over 1.0 means over budget. */
    val progress: Double? get() = limit?.let { if (it <= 0.0) 0.0 else spent / it }

    /** Amount left before the cap; null when there is no limit. Negative when over budget. */
    val remaining: Double? get() = limit?.let { it - spent }

    /** True when a limit exists and spending has passed it. */
    val isOverBudget: Boolean get() = limit != null && spent > limit
}

/**
 * Total-budgeted vs total-spent for one month — the budgets screen header.
 *
 * @property totalBudgeted Sum of every category limit set for the month.
 * @property totalSpent Sum of every expense in the month (budgeted categories and not).
 */
@Serializable
data class BudgetSummary(
    val totalBudgeted: Double,
    val totalSpent: Double,
) {
    /** Budget left across all categories — negative when the month is over its total limit. */
    val remaining: Double get() = totalBudgeted - totalSpent

    /** Fraction of the total budget used in [0, ∞); 0 when nothing is budgeted. */
    val progress: Double get() = if (totalBudgeted <= 0.0) 0.0 else totalSpent / totalBudgeted

    /** True when a budget exists and total spending has passed it. */
    val isOverBudget: Boolean get() = totalBudgeted > 0.0 && totalSpent > totalBudgeted
}

/**
 * Income / expense / net totals for one month — the transactions list header.
 *
 * @property income Sum of income amounts in the month.
 * @property expense Sum of expense amounts in the month (as a positive figure).
 * @property net Income minus expense.
 */
@Serializable
data class MonthSummary(
    val income: Double,
    val expense: Double,
) {
    /** Income minus expense — the month's net cash flow. */
    val net: Double get() = income - expense
}
