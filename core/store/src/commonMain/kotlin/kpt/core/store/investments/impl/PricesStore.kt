/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
@file:OptIn(ExperimentalTime::class)

package kpt.core.store.investments.impl

import io.github.mobilebytelabs.kmptoolkit.networkmonitor.NetworkMonitor
import io.github.mobilebytelabs.kmptoolkit.networkmonitor.RetryPolicy
import io.github.mobilebytelabs.kmptoolkit.networkmonitor.executeWithRetry
import kotlinx.coroutines.flow.map
import kpt.core.base.store.annotation.CacheKey
import kpt.core.base.store.annotation.StoreProvider
import kpt.core.base.store.infra.DefaultValidator
import kpt.core.base.store.infra.StoreFactory
import kpt.core.database.investments.dao.QuoteDao
import kpt.core.model.investments.Quote
import kpt.core.network.coingecko.api.CoinGeckoApi
import kpt.core.store.config.AppStoreRegistry
import org.mobilenativefoundation.store.store5.Fetcher
import org.mobilenativefoundation.store.store5.SourceOfTruth
import org.mobilenativefoundation.store.store5.Store
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

/**
 * Live price feed for the F6 Investments portfolio — `NETWORK_WITH_CACHE`, keyed by a comma-joined
 * sorted set of symbols (CoinGecko coin ids). Reuses the CoinGecko client lineage via [CoinGeckoApi].
 *
 * The cache ([QuoteDao]) is the source-of-truth, so offline the portfolio still values its positions
 * from last-known prices (the screen shows a staleness note from [Quote.asOfMs]). A [DefaultValidator]
 * TTL triggers a refresh when the cache is stale and the network is up.
 */
@StoreProvider(id = "prices", ttl = "2m")
@CacheKey(fn = "forSymbols", key = "prices:{symbols}", params = ["symbols:String"])
fun providePricesStore(
    api: CoinGeckoApi,
    networkMonitor: NetworkMonitor,
    dao: QuoteDao,
): Store<String, List<Quote>> {
    val validator = DefaultValidator.withTtl<List<Quote>>(AppStoreRegistry.Ttl.PRICES)
    return StoreFactory.createStore(
        fetcher = Fetcher.of { symbols: String ->
            networkMonitor.executeWithRetry(RetryPolicy { maxAttempts = 1 }) {
                val now = Clock.System.now().toEpochMilliseconds()
                api.getSimplePrices(ids = symbols).mapNotNull { (id, entry) ->
                    entry.usd?.let { price ->
                        Quote(
                            symbol = id,
                            price = price,
                            dayChangePercent = entry.usd24hChange ?: 0.0,
                            asOfMs = now,
                        )
                    }
                }
            }
        },
        sourceOfTruth = SourceOfTruth.of(
            reader = { symbols: String ->
                dao.observeForSymbols(symbols.split(","))
                    .map { rows -> rows.map { it.toDomain() }.ifEmpty { null } }
            },
            // S5-3: one atomic batch upsert, not delete-then-insert — a reader never sees a gap.
            writer = { _: String, quotes: List<Quote> ->
                dao.upsertAll(quotes.map { it.toEntity() })
                validator.markFresh()
            },
            delete = { _: String -> dao.clear() },
            deleteAll = { dao.clear() },
        ),
        validator = validator,
    )
}
