/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.data.investments.impl

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kpt.core.base.data.annotation.FromStore
import kpt.core.base.data.annotation.RepositoryBinding
import kpt.core.base.store.screen.FetchPolicy
import kpt.core.base.store.screen.ScreenDataStream
import kpt.core.base.store.screen.asScreenStream
import kpt.core.data.investments.HoldingRepository
import kpt.core.database.investments.dao.HoldingDao
import kpt.core.database.investments.dao.WatchSymbolDao
import kpt.core.model.investments.Holding
import kpt.core.model.investments.Quote
import kpt.core.model.investments.WatchSymbol
import kpt.core.store.config.AppCacheKeys
import kpt.core.store.config.AppStoreIds
import kpt.core.store.investments.impl.provideHoldingDetailStore
import kpt.core.store.investments.impl.toDomain
import org.mobilenativefoundation.store.store5.MutableStore
import org.mobilenativefoundation.store.store5.Store
import org.mobilenativefoundation.store.store5.StoreWriteRequest

/**
 * Local-first impl of [HoldingRepository].
 *
 * Holdings + watchlist are offline-local Store5 reads/writes; [quotes] is the NETWORK_WITH_CACHE
 * price feed (fetch-then-cache, offline-tolerant). The ViewModel folds holdings × quotes into the
 * portfolio value — this repository stays single-feature (no cross-feature seam).
 */
@RepositoryBinding(binds = HoldingRepository::class)
internal class HoldingRepositoryImpl(
    @FromStore(AppStoreIds.Holdings) private val holdingsStore: Store<Unit, List<Holding>>,
    @FromStore(AppStoreIds.HoldingsMutable) private val holdingsWriteStore: MutableStore<String, Holding>,
    @FromStore(AppStoreIds.WatchSymbolsMutable)
    private val watchSymbolsWriteStore: MutableStore<String, WatchSymbol>,
    @FromStore(AppStoreIds.Prices) private val pricesStore: Store<String, List<Quote>>,
    private val holdingDao: HoldingDao,
    private val watchSymbolDao: WatchSymbolDao,
) : HoldingRepository {

    override fun holdings(scope: CoroutineScope): ScreenDataStream<List<Holding>> =
        holdingsStore.asScreenStream(
            key = Unit,
            cacheKey = AppCacheKeys.Holdings.LIST,
            scope = scope,
            fetchPolicy = FetchPolicy.CACHE_ONLY,
            // Never Empty: the list screen always renders the hero + watchlist (+ an inline empty
            // CTA when there are no holdings yet), so the watchlist stays reachable.
            isEmpty = { false },
        )

    // Repository-internal keyed detail store — a single holding as a ScreenDataStream.
    private val holdingDetailStore = provideHoldingDetailStore(holdingDao)

    override fun holdingDetail(id: String, scope: CoroutineScope): ScreenDataStream<Holding> =
        holdingDetailStore.asScreenStream(
            key = id,
            cacheKey = AppCacheKeys.Holdings.item(id),
            scope = scope,
            fetchPolicy = FetchPolicy.CACHE_ONLY,
        )

    override fun watchlist(): Flow<List<WatchSymbol>> =
        watchSymbolDao.observeAll().map { rows -> rows.map { it.toDomain() } }

    override fun quotes(symbols: List<String>, scope: CoroutineScope): ScreenDataStream<List<Quote>> {
        val key = symbols.sorted().joinToString(",")
        return pricesStore.asScreenStream(
            key = key,
            cacheKey = AppCacheKeys.Prices.forSymbols(key),
            scope = scope,
            isEmpty = { it.isEmpty() },
        )
    }

    override suspend fun upsert(holding: Holding) {
        holdingsWriteStore.write(StoreWriteRequest.of<String, Holding, Any>(key = holding.id, value = holding))
    }

    override suspend fun delete(holdingId: String) {
        holdingsWriteStore.clear(holdingId)
    }

    override suspend fun addToWatchlist(watch: WatchSymbol) {
        watchSymbolsWriteStore.write(StoreWriteRequest.of<String, WatchSymbol, Any>(key = watch.id, value = watch))
    }

    override suspend fun removeFromWatchlist(id: String) {
        watchSymbolsWriteStore.clear(id)
    }
}
