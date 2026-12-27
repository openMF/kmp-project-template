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

import app.cash.turbine.test
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kpt.core.base.store.screen.ScreenState
import kpt.core.model.insights.CashflowSeries
import kpt.core.model.insights.InsightsPeriod
import kpt.core.model.insights.cashflowSeriesOf
import kpt.core.model.ledger.MonthSummary
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class CashflowTrendViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest fun tearDown() = Dispatchers.resetMain()

    @Test
    fun seriesStreamCarriesContentForThePeriod() = runTest {
        val repo = InsightsFixtures.repository()
        val vm = CashflowTrendViewModel(repo, InsightsPeriod.YEAR)

        vm.series.state.test {
            var s = awaitItem()
            while (s !is ScreenState.Content<CashflowSeries>) s = awaitItem()
            assertEquals(2, s.data.months.size)
            assertEquals("2026-11", s.data.months.first().yearMonth)
            assertEquals(InsightsPeriod.YEAR, repo.lastCashflowPeriod)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun cashflowSeriesPreservesOrderAndComputesNet() {
        val series = cashflowSeriesOf(
            listOf(
                "2026-11" to MonthSummary(income = 3000.0, expense = 1800.0),
                "2026-12" to MonthSummary(income = 3200.0, expense = 2100.0),
            ),
        )
        assertEquals(listOf("2026-11", "2026-12"), series.months.map { it.yearMonth })
        assertEquals(1200.0, series.months.first().net)
        assertEquals(1100.0, series.months.last().net)
    }
}
