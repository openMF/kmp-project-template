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
import kpt.core.model.ledger.TransactionType
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class TransactionsListViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest fun tearDown() = Dispatchers.resetMain()

    @Test
    fun emptyMonthProducesEmptyScreenState() = runTest {
        val vm = TransactionsListViewModel(FakeTransactionRepository())
        vm.transactions.state.test {
            var s = awaitItem()
            while (s is ScreenState.Loading) s = awaitItem()
            assertEquals(ScreenState.Empty, s)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun transactionsProduceContentAndMonthSummary() = runTest {
        val repo = FakeTransactionRepository()
        repo.seed(
            sampleTransaction(id = "pay", type = TransactionType.INCOME, amount = 4000.0),
            sampleTransaction(id = "rent", type = TransactionType.EXPENSE, amount = 1200.0),
            sampleTransaction(id = "food", type = TransactionType.EXPENSE, amount = 50.0),
        )
        val vm = TransactionsListViewModel(repo)

        vm.transactions.state.test {
            var s = awaitItem()
            while (s !is ScreenState.Content<TransactionsListUiState>) s = awaitItem()
            assertEquals(3, s.data.transactions.size)
            cancelAndIgnoreRemainingEvents()
        }
        vm.monthSummary.test {
            var summary = awaitItem()
            while (summary.income == 0.0 && summary.expense == 0.0) summary = awaitItem()
            assertEquals(4000.0, summary.income)
            assertEquals(1250.0, summary.expense)
            assertEquals(2750.0, summary.net)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun filterIsInStateAndDefaultsToAll() {
        val vm = TransactionsListViewModel(FakeTransactionRepository())
        assertEquals(TransactionFilter.ALL, vm.filter)
        vm.onFilterChange(TransactionFilter.EXPENSE)
        assertEquals(TransactionFilter.EXPENSE, vm.filter)
    }
}
