/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.data.insights

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kpt.core.base.store.screen.ScreenDataStream
import kpt.core.model.insights.CashflowSeries
import kpt.core.model.insights.CategoryBreakdown
import kpt.core.model.insights.InsightsOverview
import kpt.core.model.insights.InsightsPeriod

/**
 * Read-only analytics over the F1–F6 money data (F7). Owns NO storage of its own — every projection is
 * folded live from the F2 ledger ([kpt.core.data.ledger.TransactionRepository]) and the F1 net-worth
 * trend ([kpt.core.data.money.AccountRepository]), re-emitting whenever either changes. The selected
 * [InsightsPeriod] is a reactive input, so a period change re-projects without re-subscribing the screen.
 */
interface InsightsRepository {

    /** The overview read-model (summary + spending trend + top categories + net-worth points). */
    fun overview(period: Flow<InsightsPeriod>, scope: CoroutineScope): ScreenDataStream<InsightsOverview>

    /**
     * Plain [InsightsOverview] flow for the selected period — the values behind [overview], for a
     * caller (e.g. the export ViewModel) that needs the data rather than a screen's load/empty/error
     * states, so it reads a flow instead of re-wrapping the stream's `.state`.
     */
    fun overviewFlow(period: Flow<InsightsPeriod>, scope: CoroutineScope): Flow<InsightsOverview>

    /** Plain [CashflowSeries] flow for the selected period — the values behind [cashflow]. */
    fun cashflowFlow(period: Flow<InsightsPeriod>, scope: CoroutineScope): Flow<CashflowSeries>

    /** Period spending split by category, highest-first — the spending-by-category screen. */
    fun categoryBreakdown(period: Flow<InsightsPeriod>, scope: CoroutineScope): ScreenDataStream<CategoryBreakdown>

    /** Income vs expense per month across the period, oldest-first — the cash-flow screen. */
    fun cashflow(period: Flow<InsightsPeriod>, scope: CoroutineScope): ScreenDataStream<CashflowSeries>
}
