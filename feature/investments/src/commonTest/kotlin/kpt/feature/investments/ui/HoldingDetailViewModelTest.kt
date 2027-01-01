/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.investments.ui

import app.cash.turbine.test
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kpt.core.base.store.screen.ScreenState
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class HoldingDetailViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest fun tearDown() = Dispatchers.resetMain()

    @Test
    fun contentCarriesTheHolding() = runTest {
        val repo = FakeHoldingRepository()
        repo.seedHoldings(sampleHolding(id = "btc", symbol = "bitcoin"))
        val vm = HoldingDetailViewModel(repo, holdingId = "btc")

        vm.holding.state.test {
            var s = awaitItem()
            while (s !is ScreenState.Content<HoldingDetailUiState>) s = awaitItem()
            assertEquals("bitcoin", s.data.holding.symbol)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun liveQuoteResolvesForTheHoldingSymbol() = runTest {
        val repo = FakeHoldingRepository()
        repo.seedHoldings(sampleHolding(id = "btc", symbol = "bitcoin"))
        repo.seedQuotes(sampleQuote(symbol = "bitcoin", price = 51_000.0))
        val vm = HoldingDetailViewModel(repo, holdingId = "btc")

        vm.quote.test {
            var q = awaitItem()
            while (q == null) q = awaitItem()
            assertEquals(51_000.0, q.price)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun deleteRemovesTheHolding() = runTest {
        val repo = FakeHoldingRepository()
        repo.seedHoldings(sampleHolding(id = "btc"))
        val vm = HoldingDetailViewModel(repo, holdingId = "btc")

        vm.delete()
        advanceUntilIdle()

        assertEquals("btc", repo.lastDeleted)
    }
}
