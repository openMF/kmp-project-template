/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.data.investments

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kpt.core.base.store.screen.ScreenDataStream
import kpt.core.model.investments.Holding
import kpt.core.model.investments.Quote
import kpt.core.model.investments.WatchSymbol

/**
 * Investments & watchlist (F6). Holdings + the watchlist are local (OFFLINE_LOCAL_ONLY Room); live
 * prices come from a NETWORK_WITH_CACHE feed ([quotes]) that caches to Room so the portfolio values
 * offline from last-known prices. The portfolio roll-up + gain/loss are folded in-domain at the
 * ViewModel from holdings × quotes — no cross-feature write seam here.
 */
interface HoldingRepository {

    /** Reactive stream of all holdings (local). */
    fun holdings(scope: CoroutineScope): ScreenDataStream<List<Holding>>

    /** Reactive stream of a single holding (the detail screen); Empty when absent/deleted. */
    fun holdingDetail(id: String, scope: CoroutineScope): ScreenDataStream<Holding>

    /** The watchlist, newest first (local). */
    fun watchlist(): Flow<List<WatchSymbol>>

    /**
     * Networked live quotes for [symbols] (NETWORK_WITH_CACHE). Empty list key → no fetch. Offline
     * yields last-cached quotes with a stale [Quote.asOfMs].
     */
    fun quotes(symbols: List<String>, scope: CoroutineScope): ScreenDataStream<List<Quote>>

    /** Insert or update a holding. */
    suspend fun upsert(holding: Holding)

    /** Delete a holding. */
    suspend fun delete(holdingId: String)

    /** Add a symbol to the watchlist. */
    suspend fun addToWatchlist(watch: WatchSymbol)

    /** Remove a watchlist symbol by id. */
    suspend fun removeFromWatchlist(id: String)
}
