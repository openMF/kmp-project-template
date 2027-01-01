/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.transactions.ui

import app.cash.turbine.test
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kpt.core.base.store.screen.ScreenState
import kpt.core.model.ledger.TransactionCategory
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class BudgetsViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest fun tearDown() = Dispatchers.resetMain()

    @Test
    fun noBudgetsProducesEmptyScreenState() = runTest {
        val vm = BudgetsViewModel(FakeBudgetRepository())
        vm.budgets.state.test {
            var s = awaitItem()
            while (s is ScreenState.Loading) s = awaitItem()
            assertEquals(ScreenState.Empty, s)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun categorySpendJoinsLimitWithSpendAndFlagsOverBudget() = runTest {
        val repo = FakeBudgetRepository()
        repo.seed(sampleBudget(category = TransactionCategory.FOOD, amountLimit = 100.0))
        repo.seedSpend(TransactionCategory.FOOD to 120.0, TransactionCategory.TRANSPORT to 30.0)
        val vm = BudgetsViewModel(repo)

        vm.categorySpend.test {
            var rows = awaitItem()
            while (rows.isEmpty()) rows = awaitItem()
            val food = rows.first { it.category == TransactionCategory.FOOD }
            assertEquals(120.0, food.spent)
            assertEquals(100.0, food.limit)
            assertTrue(food.isOverBudget)
            // Spend with no budget → limit null, not over.
            val transport = rows.first { it.category == TransactionCategory.TRANSPORT }
            assertNull(transport.limit)
            assertEquals(30.0, transport.spent)
            cancelAndIgnoreRemainingEvents()
        }
        vm.summary.test {
            var s = awaitItem()
            while (s.totalSpent == 0.0) s = awaitItem()
            assertEquals(100.0, s.totalBudgeted)
            assertEquals(150.0, s.totalSpent)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
