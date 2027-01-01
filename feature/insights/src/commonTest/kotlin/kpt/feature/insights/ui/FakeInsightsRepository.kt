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

package kpt.feature.insights.ui

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kpt.core.base.store.screen.ScreenDataStream
import kpt.core.base.store.screen.ScreenState
import kpt.core.base.store.screen.screenDataStreamForTesting
import kpt.core.data.insights.InsightsRepository
import kpt.core.model.insights.CashflowSeries
import kpt.core.model.insights.CategoryBreakdown
import kpt.core.model.insights.InsightsOverview
import kpt.core.model.insights.InsightsPeriod

/**
 * In-memory [InsightsRepository] for feature-level VM tests. Each projection is a seeded value lifted
 * into a Content stream (no real ledger). Records the last requested period so the period-wiring tests
 * can assert the reactive input is threaded through.
 */
internal class FakeInsightsRepository(
    overview: InsightsOverview,
    breakdown: CategoryBreakdown,
    cashflow: CashflowSeries,
) : InsightsRepository {

    private val overviewState = MutableStateFlow(overview)
    private val breakdownState = MutableStateFlow(breakdown)
    private val cashflowState = MutableStateFlow(cashflow)

    var lastOverviewPeriod: InsightsPeriod? = null
        private set
    var lastBreakdownPeriod: InsightsPeriod? = null
        private set
    var lastCashflowPeriod: InsightsPeriod? = null
        private set

    override fun overviewFlow(period: Flow<InsightsPeriod>, scope: CoroutineScope): Flow<InsightsOverview> =
        period.map { p ->
            lastOverviewPeriod = p
            overviewState.value.copy(period = p)
        }

    override fun cashflowFlow(period: Flow<InsightsPeriod>, scope: CoroutineScope): Flow<CashflowSeries> =
        period.map { p ->
            lastCashflowPeriod = p
            cashflowState.value
        }

    override fun overview(period: Flow<InsightsPeriod>, scope: CoroutineScope): ScreenDataStream<InsightsOverview> =
        screenDataStreamForTesting(
            period.map { p ->
                lastOverviewPeriod = p
                ScreenState.Content(overviewState.value.copy(period = p))
            },
        )

    override fun categoryBreakdown(
        period: Flow<InsightsPeriod>,
        scope: CoroutineScope,
    ): ScreenDataStream<CategoryBreakdown> = screenDataStreamForTesting(
        period.map { p ->
            lastBreakdownPeriod = p
            ScreenState.Content(breakdownState.value)
        },
    )

    override fun cashflow(period: Flow<InsightsPeriod>, scope: CoroutineScope): ScreenDataStream<CashflowSeries> =
        screenDataStreamForTesting(
            period.map { p ->
                lastCashflowPeriod = p
                ScreenState.Content(cashflowState.value)
            },
        )
}
