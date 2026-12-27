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
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kpt.core.base.store.screen.ScreenState
import kpt.core.model.investments.portfolioSummaryOf
import kpt.core.model.investments.positionValueOf
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class PortfolioListViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest fun tearDown() = Dispatchers.resetMain()

    @Test
    fun holdingsStreamCarriesContent() = runTest {
        val repo = FakeHoldingRepository()
        repo.seedHoldings(sampleHolding(id = "btc"), sampleHolding(id = "eth", symbol = "ethereum"))
        val vm = PortfolioListViewModel(repo)

        vm.holdings.state.test {
            var s = awaitItem()
            while (s !is ScreenState.Content<PortfolioListUiState>) s = awaitItem()
            assertEquals(2, s.data.holdings.size)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun quotesResolveForHeldAndWatchedSymbols() = runTest {
        val repo = FakeHoldingRepository()
        repo.seedHoldings(sampleHolding(symbol = "bitcoin"))
        repo.seedWatchlist(sampleWatch(symbol = "ethereum"))
        repo.seedQuotes(
            sampleQuote(symbol = "bitcoin", price = 50_000.0),
            sampleQuote(symbol = "ethereum", price = 3_000.0),
        )
        val vm = PortfolioListViewModel(repo)

        vm.quotes.test {
            var map = awaitItem()
            while (map.isEmpty()) map = awaitItem()
            assertTrue(map.containsKey("bitcoin"))
            assertEquals(50_000.0, map["bitcoin"]?.price)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun positionAndPortfolioFoldsAreCorrect() {
        // 0.5 BTC bought at 40k (cost 20k), now 50k (value 25k) → +5k gain, +25%.
        val holding = sampleHolding(quantity = 0.5, costBasisPerUnit = 40_000.0)
        val quote = sampleQuote(price = 50_000.0, dayChangePercent = 0.0)
        val pos = positionValueOf(holding, quote)
        assertEquals(25_000.0, pos.marketValue)
        assertEquals(20_000.0, pos.costBasis)
        assertEquals(5_000.0, pos.gainLoss)
        assertEquals(0.25, pos.gainLossPercent, absoluteTolerance = 1e-9)

        val summary = portfolioSummaryOf(listOf(pos))
        assertEquals(25_000.0, summary.totalValue)
        assertEquals(5_000.0, summary.totalGainLoss)
    }

    @Test
    fun positionWithoutQuoteHasZeroValue() {
        val pos = positionValueOf(sampleHolding(), quote = null)
        assertEquals(0.0, pos.marketValue)
        assertEquals(0.0, pos.gainLoss)
        assertTrue(!pos.hasQuote)
    }
}
