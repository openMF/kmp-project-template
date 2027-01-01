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

package kpt.feature.investments.ui

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kpt.core.base.store.screen.ScreenDataStream
import kpt.core.base.store.screen.ScreenState
import kpt.core.base.store.screen.screenDataStreamForTesting
import kpt.core.data.investments.HoldingRepository
import kpt.core.model.investments.Holding
import kpt.core.model.investments.Quote
import kpt.core.model.investments.WatchSymbol

/**
 * In-memory [HoldingRepository] for feature-level VM tests. Holdings + watchlist are local lists;
 * [quotes] returns the seeded quotes filtered to the requested symbols (no real network). Records
 * the last writes so the form tests can assert the contracts.
 */
internal class FakeHoldingRepository : HoldingRepository {

    private val holdingsState = MutableStateFlow<List<Holding>>(emptyList())
    private val watchlistState = MutableStateFlow<List<WatchSymbol>>(emptyList())
    private val quotesState = MutableStateFlow<List<Quote>>(emptyList())

    var lastUpsert: Holding? = null
        private set
    var lastDeleted: String? = null
        private set
    var lastWatchAdded: WatchSymbol? = null
        private set
    var lastWatchRemoved: String? = null
        private set

    /** Synchronous seed for tests. */
    fun seedHoldings(vararg items: Holding) {
        holdingsState.value = items.toList()
    }

    fun seedWatchlist(vararg items: WatchSymbol) {
        watchlistState.value = items.toList()
    }

    fun seedQuotes(vararg items: Quote) {
        quotesState.value = items.toList()
    }

    override fun holdings(scope: CoroutineScope): ScreenDataStream<List<Holding>> =
        screenDataStreamForTesting(holdingsState.map { ScreenState.Content(it) })

    override fun holdingDetail(id: String, scope: CoroutineScope): ScreenDataStream<Holding> =
        screenDataStreamForTesting(
            holdingsState.map { rows ->
                rows.firstOrNull { it.id == id }?.let { ScreenState.Content(it) } ?: ScreenState.Empty
            },
        )

    override fun watchlist(): Flow<List<WatchSymbol>> = watchlistState

    override fun quotes(symbols: List<String>, scope: CoroutineScope): ScreenDataStream<List<Quote>> =
        screenDataStreamForTesting(
            quotesState.map { rows ->
                val filtered = rows.filter { it.symbol in symbols }
                if (filtered.isEmpty()) ScreenState.Empty else ScreenState.Content(filtered)
            },
        )

    override suspend fun upsert(holding: Holding) {
        lastUpsert = holding
        holdingsState.value = holdingsState.value.filterNot { it.id == holding.id } + holding
    }

    override suspend fun delete(holdingId: String) {
        lastDeleted = holdingId
        holdingsState.value = holdingsState.value.filterNot { it.id == holdingId }
    }

    override suspend fun addToWatchlist(watch: WatchSymbol) {
        lastWatchAdded = watch
        watchlistState.value = watchlistState.value + watch
    }

    override suspend fun removeFromWatchlist(id: String) {
        lastWatchRemoved = id
        watchlistState.value = watchlistState.value.filterNot { it.id == id }
    }
}
