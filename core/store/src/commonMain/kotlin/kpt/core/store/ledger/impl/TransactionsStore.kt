/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.store.ledger.impl

import kotlinx.coroutines.flow.map
import kpt.core.base.store.annotation.CacheKey
import kpt.core.base.store.annotation.StoreProvider
import kpt.core.base.store.infra.StoreFactory
import kpt.core.database.ledger.dao.TransactionDao
import kpt.core.database.ledger.entity.TransactionEntity
import kpt.core.model.ledger.Transaction
import org.mobilenativefoundation.store.store5.MutableStore
import org.mobilenativefoundation.store.store5.SourceOfTruth
import org.mobilenativefoundation.store.store5.Store

/**
 * Build an offline-only [Store] for one month's ledger transactions (F2).
 *
 * Backed exclusively by [TransactionDao] (OFFLINE_LOCAL_ONLY archetype) — transactions are
 * user-managed local records with no remote sync. The KEY is the `YYYY-MM` month bucket, so the list
 * screen observes exactly the current month (the F2 month-scoped-read showcase); the repository writes
 * individual transactions via the mutable store below.
 */
@StoreProvider(id = "transactions")
@CacheKey(fn = "month", key = "transactions:{yearMonth}", params = ["yearMonth:String"])
@CacheKey(fn = "item", key = "transaction:{id}", params = ["id:String"])
fun provideTransactionsStore(dao: TransactionDao): Store<String, List<Transaction>> =
    StoreFactory.createOfflineStore(
        sourceOfTruth = SourceOfTruth.of(
            reader = { yearMonth: String ->
                dao.observeForMonth(yearMonth).map { rows -> rows.map(TransactionEntity::toDomain) }
            },
            writer = { _: String, txns: List<Transaction> -> txns.forEach { dao.upsert(it.toEntity()) } },
            delete = { _: String -> dao.deleteAll() },
            deleteAll = { dao.deleteAll() },
        ),
    )

/**
 * Keyed per-transaction detail [Store] (`Store<String, Transaction>`) — emits the DOMAIN model for a
 * single id, or no-data (→ Empty) when absent. Backs the detail screen. Repository-internal.
 */
// store-binding: internal — repository-internal; TransactionRepository calls it directly.
fun provideTransactionDetailStore(dao: TransactionDao): Store<String, Transaction> =
    StoreFactory.createOfflineStore(
        sourceOfTruth = SourceOfTruth.of(
            reader = { id: String -> dao.observeById(id).map { it?.toDomain() } },
            writer = { _: String, _: Transaction -> },
            delete = { id: String -> dao.deleteById(id) },
            deleteAll = { dao.deleteAll() },
        ),
    )

/**
 * Per-item WRITE store for transactions (keyed by transaction id). Every mutation flows through
 * `store.write` / `store.clear`, so the repository never touches the DAO for upsert/delete directly.
 * Local-only ([StoreFactory.createOfflineMutableStore] — no-op Updater).
 */
@StoreProvider(id = "transactionsMutable", logout = false)
fun provideTransactionsWriteStore(dao: TransactionDao): MutableStore<String, Transaction> =
    StoreFactory.createOfflineMutableStore(
        sourceOfTruth = SourceOfTruth.of(
            reader = { id: String -> dao.observeById(id).map { it?.toDomain() } },
            writer = { _: String, txn: Transaction -> dao.upsert(txn.toEntity()) },
            delete = { id: String -> dao.deleteById(id) },
            deleteAll = { dao.deleteAll() },
        ),
    )
