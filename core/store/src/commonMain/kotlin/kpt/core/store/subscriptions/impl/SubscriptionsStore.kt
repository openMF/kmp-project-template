/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.store.subscriptions.impl

import kotlinx.coroutines.flow.map
import kpt.core.base.store.annotation.CacheKey
import kpt.core.base.store.annotation.StoreProvider
import kpt.core.base.store.infra.StoreFactory
import kpt.core.database.subscriptions.dao.SubscriptionDao
import kpt.core.database.subscriptions.dao.SubscriptionPaymentDao
import kpt.core.database.subscriptions.entity.SubscriptionEntity
import kpt.core.model.subscriptions.Subscription
import kpt.core.model.subscriptions.SubscriptionPayment
import org.mobilenativefoundation.store.store5.MutableStore
import org.mobilenativefoundation.store.store5.SourceOfTruth
import org.mobilenativefoundation.store.store5.Store

/**
 * Build an offline-only [Store] for all subscriptions (F5).
 *
 * Backed exclusively by [SubscriptionDao] (OFFLINE_LOCAL_ONLY archetype). Key [Unit] returns every
 * item; the repository folds the monthly-cost roll-up and the ViewModel buckets by due date.
 */
@StoreProvider(id = "subscriptions")
@CacheKey(name = "LIST", key = "subscriptions")
@CacheKey(fn = "item", key = "subscription:{id}", params = ["id:String"])
fun provideSubscriptionsStore(dao: SubscriptionDao): Store<Unit, List<Subscription>> =
    StoreFactory.createOfflineStore(
        sourceOfTruth = SourceOfTruth.of(
            reader = { _: Unit -> dao.observeAll().map { rows -> rows.map(SubscriptionEntity::toDomain) } },
            writer = { _: Unit, items: List<Subscription> -> items.forEach { dao.upsert(it.toEntity()) } },
            delete = { _: Unit -> dao.clear() },
            deleteAll = { dao.clear() },
        ),
    )

/**
 * Keyed per-item detail [Store] — emits the DOMAIN [Subscription] for a single id, or no-data
 * (→ Empty) when absent/deleted. Repository-internal (not DI-registered); backs the detail read.
 */
// store-binding: internal — repository-internal; SubscriptionRepository calls it directly.
fun provideSubscriptionDetailStore(dao: SubscriptionDao): Store<String, Subscription> =
    StoreFactory.createOfflineStore(
        sourceOfTruth = SourceOfTruth.of(
            reader = { id: String -> dao.observeById(id).map { it?.toDomain() } },
            writer = { _: String, _: Subscription -> },
            delete = { id: String -> dao.deleteById(id) },
            deleteAll = { dao.clear() },
        ),
    )

/**
 * Per-item WRITE store for subscriptions (keyed by id). Every mutation flows through `store.write` /
 * `store.clear`, so the repository never touches the DAO for upsert/delete.
 */
@StoreProvider(id = "subscriptionsMutable", logout = false)
fun provideSubscriptionsWriteStore(dao: SubscriptionDao): MutableStore<String, Subscription> =
    StoreFactory.createOfflineMutableStore(
        sourceOfTruth = SourceOfTruth.of(
            reader = { id: String -> dao.observeById(id).map { it?.toDomain() } },
            writer = { _: String, item: Subscription -> dao.upsert(item.toEntity()) },
            delete = { id: String -> dao.deleteById(id) },
            deleteAll = { dao.clear() },
        ),
    )

/**
 * Per-item WRITE store for subscription payments (keyed by payment id). Payments are append-only;
 * the repository writes each via `store.write`, keeping mutations on the store path. Local-only.
 */
@StoreProvider(id = "subscriptionPaymentsMutable", logout = false)
fun provideSubscriptionPaymentsWriteStore(
    dao: SubscriptionPaymentDao,
): MutableStore<String, SubscriptionPayment> =
    StoreFactory.createOfflineMutableStore(
        sourceOfTruth = SourceOfTruth.of(
            reader = { _: String -> dao.observeAll().map { rows -> rows.firstOrNull()?.toDomain() } },
            writer = { _: String, p: SubscriptionPayment -> dao.insert(p.toEntity()) },
            delete = { _: String -> dao.clear() },
            deleteAll = { dao.clear() },
        ),
    )

/**
 * Paired read [Store] for subscription payments — carries the logout purge for the payments table.
 * [provideSubscriptionPaymentsWriteStore] opts out (Store5 cannot register a `MutableStore`); this
 * registered read store over the same [SubscriptionPaymentDao] wipes the table on sign-out.
 */
@StoreProvider(id = "subscriptionPayments")
fun provideSubscriptionPaymentsReadStore(dao: SubscriptionPaymentDao): Store<Unit, List<SubscriptionPayment>> =
    StoreFactory.createOfflineStore(
        sourceOfTruth = SourceOfTruth.of(
            reader = { _: Unit -> dao.observeAll().map { rows -> rows.map { it.toDomain() } } },
            writer = { _: Unit, _: List<SubscriptionPayment> -> },
            delete = { _: Unit -> dao.clear() },
            deleteAll = { dao.clear() },
        ),
    )
