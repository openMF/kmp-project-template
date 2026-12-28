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

package kpt.core.model.insights

import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.Serializable
import kpt.core.model.ledger.MonthSummary
import kpt.core.model.ledger.Transaction
import kpt.core.model.ledger.TransactionCategory
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

/** The analytics period the Insights screen scopes every projection to (F7). */
@Serializable
enum class InsightsPeriod(
    /** Number of calendar months this period spans. */
    val months: Int,
) {
    /** The current calendar month. */
    THIS_MONTH(1),

    /** The last 3 months. */
    THREE_MONTHS(3),

    /** The last 6 months. */
    SIX_MONTHS(6),

    /** The last 12 months. */
    YEAR(12),
}

/** Income / expense / net rolled up across a period (F7). */
@Serializable
data class PeriodSummary(
    /** Total income over the period. */
    val income: Double,
    /** Total expense over the period. */
    val expense: Double,
) {
    /** Net = income − expense. */
    val net: Double get() = income - expense
}

/** One expense category's share of period spending (F7). */
@Serializable
data class CategorySpend(
    /** The spending category. */
    val category: TransactionCategory,
    /** Total spent in this category over the period. */
    val amount: Double,
    /** Share of total expense in [0, 1]. */
    val fractionOfTotal: Double,
)

/** Period spending split by category, sorted highest-first (F7). */
@Serializable
data class CategoryBreakdown(
    /** Per-category spend, highest-first. */
    val categories: List<CategorySpend>,
    /** Total expense across all categories. */
    val total: Double,
)

/** One month's income / expense / net in the cash-flow series (F7). */
@Serializable
data class CashflowMonth(
    /** `YYYY-MM`. */
    val yearMonth: String,
    /** Income in this month. */
    val income: Double,
    /** Expense in this month. */
    val expense: Double,
) {
    /** Net = income − expense. */
    val net: Double get() = income - expense
}

/** Income vs expense across the period's months, oldest-first (F7). */
@Serializable
data class CashflowSeries(
    /** Per-month income/expense/net, oldest-first. */
    val months: List<CashflowMonth>,
)

/**
 * The composed read-model the Insights overview screen renders — a single projection folded from the
 * period's transactions, month summaries and the net-worth trend (F7).
 */
@Serializable
data class InsightsOverview(
    /** The period this overview was folded for. */
    val period: InsightsPeriod,
    /** Income / expense / net rolled up across the period. */
    val summary: PeriodSummary,
    /** Per-month expense totals, oldest-first — the overview spending sparkline. */
    val spendingTrend: List<Double>,
    /** Top expense categories for the period, highest-first. */
    val topCategories: CategoryBreakdown,
    /** The net-worth trend series, oldest-first — mirrors the Home sparkline. */
    val netWorthPoints: List<Double>,
)

/** Fold a list of per-month [MonthSummary] into a [PeriodSummary]. Pure. */
fun periodSummaryOf(monthSummaries: List<MonthSummary>): PeriodSummary = PeriodSummary(
    income = monthSummaries.sumOf { it.income },
    expense = monthSummaries.sumOf { it.expense },
)

/**
 * Break period [transactions] into per-category expense shares, highest-first. Income categories and
 * income transactions are excluded (this is a SPENDING breakdown). Pure, stable.
 */
fun categoryBreakdownOf(transactions: List<Transaction>): CategoryBreakdown {
    val expenses = transactions.filter { it.isExpense }
    val total = expenses.sumOf { it.amount }
    val byCategory = expenses.groupBy { it.category }
        .map { (category, txns) -> category to txns.sumOf { it.amount } }
        .sortedByDescending { it.second }
    val rows = byCategory.map { (category, amount) ->
        CategorySpend(
            category = category,
            amount = amount,
            fractionOfTotal = if (total <= 0.0) 0.0 else amount / total,
        )
    }
    return CategoryBreakdown(categories = rows, total = total)
}

/** Build a cash-flow series from oldest-first `(yearMonth, MonthSummary)` pairs. Pure. */
fun cashflowSeriesOf(monthsOldestFirst: List<Pair<String, MonthSummary>>): CashflowSeries = CashflowSeries(
    months = monthsOldestFirst.map { (ym, summary) ->
        CashflowMonth(yearMonth = ym, income = summary.income, expense = summary.expense)
    },
)

/** Per-month expense totals, oldest-first — the overview spending-trend sparkline. Pure. */
fun spendingTrendOf(monthsOldestFirst: List<Pair<String, MonthSummary>>): List<Double> =
    monthsOldestFirst.map { it.second.expense }

/**
 * The last [count] calendar months as `YYYY-MM` strings, oldest-first, ending at [nowMs]'s month.
 * Pure (caller passes the clock).
 */
fun recentYearMonths(nowMs: Long, count: Int): List<String> {
    val now = Instant.fromEpochMilliseconds(nowMs).toLocalDateTime(TimeZone.currentSystemDefault())
    var year = now.year
    var month = now.month.ordinal.plus(1)
    val out = ArrayList<String>(count)
    repeat(count) {
        out.add("$year-${month.toString().padStart(2, '0')}")
        month -= 1
        if (month == 0) {
            month = 12
            year -= 1
        }
    }
    return out.reversed()
}
