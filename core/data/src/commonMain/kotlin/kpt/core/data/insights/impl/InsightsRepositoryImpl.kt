/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
@file:OptIn(ExperimentalTime::class, ExperimentalCoroutinesApi::class)

package kpt.core.data.insights.impl

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kpt.core.base.data.annotation.RepositoryBinding
import kpt.core.base.store.screen.ScreenDataStream
import kpt.core.base.store.screen.ScreenState
import kpt.core.base.store.screen.asLocalScreenDataStream
import kpt.core.data.insights.InsightsRepository
import kpt.core.data.ledger.TransactionRepository
import kpt.core.data.money.AccountRepository
import kpt.core.model.insights.CashflowSeries
import kpt.core.model.insights.CategoryBreakdown
import kpt.core.model.insights.InsightsOverview
import kpt.core.model.insights.InsightsPeriod
import kpt.core.model.insights.cashflowSeriesOf
import kpt.core.model.insights.categoryBreakdownOf
import kpt.core.model.insights.periodSummaryOf
import kpt.core.model.insights.recentYearMonths
import kpt.core.model.insights.spendingTrendOf
import kpt.core.model.ledger.MonthSummary
import kpt.core.model.ledger.Transaction
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

/**
 * Local-only impl of [InsightsRepository]. Projects the F2 ledger + F1 net-worth trend into the three
 * Insights read-models; stores nothing itself.
 *
 * Every method `flatMapLatest`-es over the reactive [InsightsPeriod], so a period change re-opens the
 * fold over a fresh month window (the clock is read once per period emission, [months]). The per-month
 * flows are combined so the projection re-emits whenever any underlying month's data changes, then
 * lifted into a [ScreenDataStream] via [asLocalScreenDataStream] (Loading → Content → Error, no-op
 * refresh — local data has nothing to refetch).
 */
@RepositoryBinding(binds = InsightsRepository::class)
internal class InsightsRepositoryImpl(
    private val transactionRepository: TransactionRepository,
    private val accountRepository: AccountRepository,
) : InsightsRepository {

    override fun overviewFlow(period: Flow<InsightsPeriod>, scope: CoroutineScope): Flow<InsightsOverview> =
        period.flatMapLatest { buildOverview(it, scope) }

    override fun overview(period: Flow<InsightsPeriod>, scope: CoroutineScope): ScreenDataStream<InsightsOverview> =
        overviewFlow(period, scope).asLocalScreenDataStream()

    override fun categoryBreakdown(
        period: Flow<InsightsPeriod>,
        scope: CoroutineScope,
    ): ScreenDataStream<CategoryBreakdown> = period.flatMapLatest { p ->
        monthTransactions(months(p), scope).map { categoryBreakdownOf(it) }
    }.asLocalScreenDataStream()

    override fun cashflowFlow(period: Flow<InsightsPeriod>, scope: CoroutineScope): Flow<CashflowSeries> =
        period.flatMapLatest { p -> monthSummaries(months(p)).map { cashflowSeriesOf(it) } }

    override fun cashflow(period: Flow<InsightsPeriod>, scope: CoroutineScope): ScreenDataStream<CashflowSeries> =
        cashflowFlow(period, scope).asLocalScreenDataStream()

    private fun buildOverview(period: InsightsPeriod, scope: CoroutineScope): Flow<InsightsOverview> {
        val months = months(period)
        return combine(
            monthSummaries(months),
            monthTransactions(months, scope),
            accountRepository.netWorthTrend(),
        ) { summaries, transactions, netWorth ->
            InsightsOverview(
                period = period,
                summary = periodSummaryOf(summaries.map { it.second }),
                spendingTrend = spendingTrendOf(summaries),
                topCategories = categoryBreakdownOf(transactions),
                netWorthPoints = netWorth,
            )
        }
    }

    /** The period's calendar months as `YYYY-MM`, oldest-first; the clock is read once per call. */
    private fun months(period: InsightsPeriod): List<String> =
        recentYearMonths(Clock.System.now().toEpochMilliseconds(), period.months)

    /** Fan the per-month `(YYYY-MM, MonthSummary)` flows into one oldest-first list that re-emits on any change. */
    private fun monthSummaries(months: List<String>): Flow<List<Pair<String, MonthSummary>>> =
        combine(months.map { ym -> transactionRepository.monthSummary(ym).map { ym to it } }) { it.toList() }

    /** Fan the per-month transaction content flows into one flat list (non-Content months contribute nothing). */
    private fun monthTransactions(months: List<String>, scope: CoroutineScope): Flow<List<Transaction>> =
        combine(
            months.map { ym ->
                transactionRepository.transactionsForMonth(ym, scope).state
                    .map { state -> (state as? ScreenState.Content)?.data.orEmpty() }
            },
        ) { emissions -> emissions.toList().flatten() }
}
