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
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kpt.core.base.store.screen.ScreenState
import kpt.core.model.insights.InsightsOverview
import kpt.core.model.insights.InsightsPeriod
import kpt.core.model.insights.periodSummaryOf
import kpt.core.model.insights.recentYearMonths
import kpt.core.model.insights.spendingTrendOf
import kpt.core.model.ledger.MonthSummary
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class InsightsOverviewViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest fun tearDown() = Dispatchers.resetMain()

    @Test
    fun overviewStreamCarriesContent() = runTest {
        val vm = InsightsOverviewViewModel(InsightsFixtures.repository())

        vm.overview.state.test {
            var s = awaitItem()
            while (s !is ScreenState.Content<InsightsOverview>) s = awaitItem()
            assertEquals(3200.0, s.data.summary.income)
            assertEquals(1100.0, s.data.summary.net)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun setPeriodThreadsThroughToTheRepository() = runTest {
        val repo = InsightsFixtures.repository()
        val vm = InsightsOverviewViewModel(repo)

        vm.overview.state.test {
            // Drain the initial emission for the default period.
            var s = awaitItem()
            while (s !is ScreenState.Content<InsightsOverview>) s = awaitItem()
            assertEquals(InsightsPeriod.THIS_MONTH, repo.lastOverviewPeriod)

            vm.setPeriod(InsightsPeriod.YEAR)
            advanceUntilIdle()
            assertEquals(InsightsPeriod.YEAR, vm.period.value)
            assertEquals(InsightsPeriod.YEAR, repo.lastOverviewPeriod)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun periodSummaryFoldsIncomeAndExpense() {
        val summary = periodSummaryOf(
            listOf(MonthSummary(income = 1000.0, expense = 600.0), MonthSummary(income = 2000.0, expense = 900.0)),
        )
        assertEquals(3000.0, summary.income)
        assertEquals(1500.0, summary.expense)
        assertEquals(1500.0, summary.net)
    }

    @Test
    fun spendingTrendIsPerMonthExpenseOldestFirst() {
        val trend = spendingTrendOf(
            listOf(
                "2026-11" to MonthSummary(income = 1000.0, expense = 600.0),
                "2026-12" to MonthSummary(income = 2000.0, expense = 900.0),
            ),
        )
        assertEquals(listOf(600.0, 900.0), trend)
    }

    @Test
    fun recentYearMonthsIsOldestFirstAndRollsOverTheYear() {
        // 2026-02-15 (ms). Three months back, oldest-first, crossing the year boundary.
        val feb2026Ms = 1_771_200_000_000L // 2026-02-16T00:00:00Z — within Feb 2026.
        val months = recentYearMonths(feb2026Ms, count = 3)
        assertEquals(listOf("2025-12", "2026-01", "2026-02"), months)
    }
}
