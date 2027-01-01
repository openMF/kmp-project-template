/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.store.debts.impl

import kotlinx.coroutines.flow.map
import kpt.core.base.store.annotation.CacheKey
import kpt.core.base.store.annotation.StoreProvider
import kpt.core.base.store.infra.StoreFactory
import kpt.core.database.debts.dao.DebtDao
import kpt.core.database.debts.dao.DebtPaymentDao
import kpt.core.database.debts.entity.DebtEntity
import kpt.core.model.debts.Debt
import kpt.core.model.debts.DebtPayment
import org.mobilenativefoundation.store.store5.MutableStore
import org.mobilenativefoundation.store.store5.SourceOfTruth
import org.mobilenativefoundation.store.store5.Store

/**
 * Build an offline-only [Store] for all debts (F4).
 *
 * Backed exclusively by [DebtDao] (OFFLINE_LOCAL_ONLY archetype). Key [Unit] returns every debt;
 * the repository folds each into a DebtPayoff and the ViewModel reorders by payoff strategy.
 */
@StoreProvider(id = "debts")
@CacheKey(name = "LIST", key = "debts")
@CacheKey(fn = "item", key = "debt:{id}", params = ["id:String"])
fun provideDebtsStore(dao: DebtDao): Store<Unit, List<Debt>> = StoreFactory.createOfflineStore(
    sourceOfTruth = SourceOfTruth.of(
        reader = { _: Unit -> dao.observeAll().map { rows -> rows.map(DebtEntity::toDomain) } },
        writer = { _: Unit, debts: List<Debt> -> debts.forEach { dao.upsert(it.toEntity()) } },
        delete = { _: Unit -> dao.clear() },
        deleteAll = { dao.clear() },
    ),
)

/**
 * Keyed per-debt detail [Store] — emits the DOMAIN [Debt] for a single id, or no-data (→ Empty)
 * when absent/deleted. Repository-internal (not DI-registered); backs the detail screen's read.
 */
// store-binding: internal — repository-internal; DebtRepository calls it directly.
fun provideDebtDetailStore(dao: DebtDao): Store<String, Debt> = StoreFactory.createOfflineStore(
    sourceOfTruth = SourceOfTruth.of(
        reader = { id: String -> dao.observeById(id).map { it?.toDomain() } },
        writer = { _: String, _: Debt -> },
        delete = { id: String -> dao.deleteById(id) },
        deleteAll = { dao.clear() },
    ),
)

/**
 * Per-item WRITE store for debts (keyed by debt id). Every debt mutation flows through
 * `store.write` / `store.clear`, so the repository never touches the DAO for upsert/delete.
 */
@StoreProvider(id = "debtsMutable", logout = false)
fun provideDebtsWriteStore(dao: DebtDao): MutableStore<String, Debt> =
    StoreFactory.createOfflineMutableStore(
        sourceOfTruth = SourceOfTruth.of(
            reader = { id: String -> dao.observeById(id).map { it?.toDomain() } },
            writer = { _: String, debt: Debt -> dao.upsert(debt.toEntity()) },
            delete = { id: String -> dao.deleteById(id) },
            deleteAll = { dao.clear() },
        ),
    )

/**
 * Per-item WRITE store for debt payments (keyed by payment id). Payments are append-only; the
 * repository writes each via `store.write`, keeping mutations on the store path. Local-only.
 */
@StoreProvider(id = "debtPaymentsMutable", logout = false)
fun provideDebtPaymentsWriteStore(dao: DebtPaymentDao): MutableStore<String, DebtPayment> =
    StoreFactory.createOfflineMutableStore(
        sourceOfTruth = SourceOfTruth.of(
            reader = { _: String -> dao.observeAll().map { rows -> rows.firstOrNull()?.toDomain() } },
            writer = { _: String, p: DebtPayment -> dao.insert(p.toEntity()) },
            delete = { _: String -> dao.clear() },
            deleteAll = { dao.clear() },
        ),
    )

/**
 * Paired read [Store] for debt payments — its only job is to carry the logout purge for the payments
 * table. [provideDebtPaymentsWriteStore] opts out of the purge because Store5 5.1 cannot register a
 * `MutableStore`; this read store over the same [DebtPaymentDao] IS registered (`logout = true`), so
 * signing out wipes `debt_payments` and the mutable store's rows go with it.
 */
@StoreProvider(id = "debtPayments")
fun provideDebtPaymentsReadStore(dao: DebtPaymentDao): Store<Unit, List<DebtPayment>> =
    StoreFactory.createOfflineStore(
        sourceOfTruth = SourceOfTruth.of(
            reader = { _: Unit -> dao.observeAll().map { rows -> rows.map { it.toDomain() } } },
            writer = { _: Unit, _: List<DebtPayment> -> },
            delete = { _: Unit -> dao.clear() },
            deleteAll = { dao.clear() },
        ),
    )
