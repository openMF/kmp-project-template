/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.debts.ui

import app.cash.turbine.test
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kpt.core.base.store.screen.ScreenState
import kpt.core.model.debts.PayoffStrategy
import kpt.core.model.debts.debtPayoffOf
import kpt.core.model.debts.orderByStrategy
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class DebtsListViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest fun tearDown() = Dispatchers.resetMain()

    @Test
    fun noDebtsProducesEmptyScreenState() = runTest {
        val vm = DebtsListViewModel(FakeDebtRepository())
        vm.debts.state.test {
            var s = awaitItem()
            while (s is ScreenState.Loading) s = awaitItem()
            assertEquals(ScreenState.Empty, s)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun debtsProduceContentAndTotalOwed() = runTest {
        val repo = FakeDebtRepository()
        repo.seedDebts(
            sampleDebt(id = "car", balance = 12_400.0),
            sampleDebt(id = "visa", balance = 3_900.0),
        )
        val vm = DebtsListViewModel(repo)

        vm.debts.state.test {
            var s = awaitItem()
            while (s !is ScreenState.Content<DebtsListUiState>) s = awaitItem()
            assertEquals(2, s.data.debts.size)
            cancelAndIgnoreRemainingEvents()
        }
        vm.totalOwed.test {
            var total = awaitItem()
            while (total == 0.0) total = awaitItem()
            assertEquals(16_300.0, total)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun strategyDefaultsToAvalancheAndSwitches() {
        val vm = DebtsListViewModel(FakeDebtRepository())
        assertEquals(PayoffStrategy.AVALANCHE, vm.strategy)
        vm.onStrategyChange(PayoffStrategy.SNOWBALL)
        assertEquals(PayoffStrategy.SNOWBALL, vm.strategy)
    }

    @Test
    fun orderByStrategyAndPayoffAreCorrect() {
        val car = sampleDebt(id = "car", apr = 6.5, balance = 12_400.0, originalBalance = 20_000.0)
        val visa = sampleDebt(id = "visa", apr = 19.99, balance = 3_900.0)
        val student = sampleDebt(id = "student", apr = 4.5, balance = 8_000.0)
        val debts = listOf(car, visa, student)

        // Avalanche = highest APR first.
        assertEquals(listOf("visa", "car", "student"), orderByStrategy(debts, PayoffStrategy.AVALANCHE).map { it.id })
        // Snowball = smallest balance first.
        assertEquals(listOf("visa", "student", "car"), orderByStrategy(debts, PayoffStrategy.SNOWBALL).map { it.id })

        // Payoff: paid 7,600 of 20,000 → 38%.
        val payoff = debtPayoffOf(car, nowMs = car.createdAtMs + 1L)
        assertEquals(38, (payoff.progress * 100).toInt())
        assertTrue(payoff.projectedPayoffMs != null)
    }
}
