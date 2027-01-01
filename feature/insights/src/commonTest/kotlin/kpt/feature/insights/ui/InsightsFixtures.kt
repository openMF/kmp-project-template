/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.insights.ui

import kpt.core.model.insights.CashflowMonth
import kpt.core.model.insights.CashflowSeries
import kpt.core.model.insights.CategoryBreakdown
import kpt.core.model.insights.CategorySpend
import kpt.core.model.insights.InsightsOverview
import kpt.core.model.insights.InsightsPeriod
import kpt.core.model.insights.PeriodSummary
import kpt.core.model.ledger.TransactionCategory

internal object InsightsFixtures {

    val breakdown = CategoryBreakdown(
        categories = listOf(
            CategorySpend(TransactionCategory.GROCERIES, amount = 600.0, fractionOfTotal = 0.6),
            CategorySpend(TransactionCategory.TRANSPORT, amount = 400.0, fractionOfTotal = 0.4),
        ),
        total = 1000.0,
    )

    val cashflow = CashflowSeries(
        months = listOf(
            CashflowMonth(yearMonth = "2026-11", income = 3000.0, expense = 1800.0),
            CashflowMonth(yearMonth = "2026-12", income = 3200.0, expense = 2100.0),
        ),
    )

    val overview = InsightsOverview(
        period = InsightsPeriod.THIS_MONTH,
        summary = PeriodSummary(income = 3200.0, expense = 2100.0),
        spendingTrend = listOf(1800.0, 2100.0),
        topCategories = breakdown,
        netWorthPoints = listOf(10_000.0, 10_600.0),
    )

    fun repository() = FakeInsightsRepository(
        overview = overview,
        breakdown = breakdown,
        cashflow = cashflow,
    )
}
