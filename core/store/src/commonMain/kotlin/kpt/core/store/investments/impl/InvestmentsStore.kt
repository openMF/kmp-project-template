/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.store.investments.impl

import kotlinx.coroutines.flow.map
import kpt.core.base.store.annotation.CacheKey
import kpt.core.base.store.annotation.StoreProvider
import kpt.core.base.store.infra.StoreFactory
import kpt.core.database.investments.dao.HoldingDao
import kpt.core.database.investments.dao.WatchSymbolDao
import kpt.core.database.investments.entity.HoldingEntity
import kpt.core.database.investments.entity.WatchSymbolEntity
import kpt.core.model.investments.Holding
import kpt.core.model.investments.WatchSymbol
import org.mobilenativefoundation.store.store5.MutableStore
import org.mobilenativefoundation.store.store5.SourceOfTruth
import org.mobilenativefoundation.store.store5.Store

/**
 * Offline-only [Store] for all holdings (F6). OFFLINE_LOCAL_ONLY — the live price is layered on
 * in-domain from the networked [providePricesStore]. Key [Unit] returns every holding.
 */
@StoreProvider(id = "holdings")
@CacheKey(name = "LIST", key = "holdings")
@CacheKey(fn = "item", key = "holding:{id}", params = ["id:String"])
fun provideHoldingsStore(dao: HoldingDao): Store<Unit, List<Holding>> = StoreFactory.createOfflineStore(
    sourceOfTruth = SourceOfTruth.of(
        reader = { _: Unit -> dao.observeAll().map { rows -> rows.map(HoldingEntity::toDomain) } },
        writer = { _: Unit, items: List<Holding> -> items.forEach { dao.upsert(it.toEntity()) } },
        delete = { _: Unit -> dao.clear() },
        deleteAll = { dao.clear() },
    ),
)

/**
 * Keyed per-holding detail [Store] — the domain [Holding] for one id, or no-data (→ Empty) when
 * absent/deleted. Repository-internal (not DI-registered); backs the detail read.
 */
// store-binding: internal — repository-internal; HoldingRepository calls it directly.
fun provideHoldingDetailStore(dao: HoldingDao): Store<String, Holding> = StoreFactory.createOfflineStore(
    sourceOfTruth = SourceOfTruth.of(
        reader = { id: String -> dao.observeById(id).map { it?.toDomain() } },
        writer = { _: String, _: Holding -> },
        delete = { id: String -> dao.deleteById(id) },
        deleteAll = { dao.clear() },
    ),
)

/**
 * Per-item WRITE store for holdings (keyed by id). Every mutation flows through `store.write` /
 * `store.clear`, so the repository never touches the DAO for upsert/delete.
 */
@StoreProvider(id = "holdingsMutable", logout = false)
fun provideHoldingsWriteStore(dao: HoldingDao): MutableStore<String, Holding> =
    StoreFactory.createOfflineMutableStore(
        sourceOfTruth = SourceOfTruth.of(
            reader = { id: String -> dao.observeById(id).map { it?.toDomain() } },
            writer = { _: String, item: Holding -> dao.upsert(item.toEntity()) },
            delete = { id: String -> dao.deleteById(id) },
            deleteAll = { dao.clear() },
        ),
    )

/**
 * Offline-only [Store] for the watchlist (F6). Key [Unit] returns every watched symbol.
 */
@StoreProvider(id = "watchSymbols")
@CacheKey(name = "LIST", key = "watchSymbols")
fun provideWatchSymbolsStore(dao: WatchSymbolDao): Store<Unit, List<WatchSymbol>> =
    StoreFactory.createOfflineStore(
        sourceOfTruth = SourceOfTruth.of(
            reader = { _: Unit -> dao.observeAll().map { rows -> rows.map(WatchSymbolEntity::toDomain) } },
            writer = { _: Unit, items: List<WatchSymbol> -> items.forEach { dao.upsert(it.toEntity()) } },
            delete = { _: Unit -> dao.clear() },
            deleteAll = { dao.clear() },
        ),
    )

/**
 * Per-item WRITE store for watchlist symbols (keyed by id). Adds/removes flow through the store.
 */
@StoreProvider(id = "watchSymbolsMutable", logout = false)
fun provideWatchSymbolsWriteStore(dao: WatchSymbolDao): MutableStore<String, WatchSymbol> =
    StoreFactory.createOfflineMutableStore(
        sourceOfTruth = SourceOfTruth.of(
            reader = { id: String -> dao.observeAll().map { rows -> rows.firstOrNull { it.id == id }?.toDomain() } },
            writer = { _: String, item: WatchSymbol -> dao.upsert(item.toEntity()) },
            delete = { id: String -> dao.deleteById(id) },
            deleteAll = { dao.clear() },
        ),
    )
