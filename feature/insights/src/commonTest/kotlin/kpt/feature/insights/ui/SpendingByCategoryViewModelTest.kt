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
import kpt.core.model.insights.CategoryBreakdown
import kpt.core.model.insights.InsightsPeriod
import kpt.core.model.insights.categoryBreakdownOf
import kpt.core.model.ledger.Transaction
import kpt.core.model.ledger.TransactionCategory
import kpt.core.model.ledger.TransactionType
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class SpendingByCategoryViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest fun tearDown() = Dispatchers.resetMain()

    @Test
    fun breakdownStreamCarriesContentForThePeriod() = runTest {
        val repo = InsightsFixtures.repository()
        val vm = SpendingByCategoryViewModel(repo, InsightsPeriod.SIX_MONTHS)

        vm.breakdown.state.test {
            var s = awaitItem()
            while (s !is ScreenState.Content<CategoryBreakdown>) s = awaitItem()
            assertEquals(2, s.data.categories.size)
            assertEquals(1000.0, s.data.total)
            assertEquals(InsightsPeriod.SIX_MONTHS, repo.lastBreakdownPeriod)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun categoryBreakdownExcludesIncomeAndSortsDescendingWithShares() {
        val txns = listOf(
            expense(TransactionCategory.GROCERIES, 300.0),
            expense(TransactionCategory.GROCERIES, 300.0),
            expense(TransactionCategory.TRANSPORT, 400.0),
            income(5000.0),
        )
        val breakdown = categoryBreakdownOf(txns)
        assertEquals(1000.0, breakdown.total)
        // Highest-first: GROCERIES 600 then TRANSPORT 400.
        assertEquals(TransactionCategory.GROCERIES, breakdown.categories.first().category)
        assertEquals(600.0, breakdown.categories.first().amount)
        assertEquals(0.6, breakdown.categories.first().fractionOfTotal, absoluteTolerance = 1e-9)
    }

    private fun expense(category: TransactionCategory, amount: Double) = Transaction(
        id = "e-${category.name}-$amount",
        type = TransactionType.EXPENSE,
        amount = amount,
        category = category,
        accountId = null,
        note = null,
        occurredAtMs = 0L,
        createdAtMs = 0L,
        updatedAtMs = 0L,
    )

    private fun income(amount: Double) = Transaction(
        id = "i-$amount",
        type = TransactionType.INCOME,
        amount = amount,
        category = TransactionCategory.SALARY,
        accountId = null,
        note = null,
        occurredAtMs = 0L,
        createdAtMs = 0L,
        updatedAtMs = 0L,
    )
}
