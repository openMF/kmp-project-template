/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.data.subscriptions.impl

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kpt.core.base.data.annotation.FromStore
import kpt.core.base.data.annotation.RepositoryBinding
import kpt.core.base.store.screen.FetchPolicy
import kpt.core.base.store.screen.ScreenDataStream
import kpt.core.base.store.screen.asScreenStream
import kpt.core.data.money.AccountRepository
import kpt.core.data.subscriptions.SubscriptionRepository
import kpt.core.database.subscriptions.dao.SubscriptionDao
import kpt.core.database.subscriptions.dao.SubscriptionPaymentDao
import kpt.core.model.subscriptions.Subscription
import kpt.core.model.subscriptions.SubscriptionPayment
import kpt.core.model.subscriptions.advanceDue
import kpt.core.model.subscriptions.monthlyCost
import kpt.core.store.config.AppCacheKeys
import kpt.core.store.config.AppStoreIds
import kpt.core.store.subscriptions.impl.provideSubscriptionDetailStore
import kpt.core.store.subscriptions.impl.toDomain
import org.mobilenativefoundation.store.store5.MutableStore
import org.mobilenativefoundation.store.store5.Store
import org.mobilenativefoundation.store.store5.StoreWriteRequest

/**
 * Local-only impl of [SubscriptionRepository].
 *
 * Read-path contract: [subscriptions] builds the offline-local [ScreenDataStream] (CACHE_ONLY) over
 * the domain-emitting `provideSubscriptionsStore` (key [Unit]); the ViewModel buckets by due date.
 * [totalMonthlyCost] normalizes each item's cadence to a monthly figure. Writes go through the
 * per-item write stores ([upsert]/[delete]/[markPaid]).
 *
 * Cross-feature write seam: [markPaid] advances the item's next-due date and, when the payment
 * carries an [SubscriptionPayment.accountId], debits that F1 account via
 * [AccountRepository.adjustBalance]. This is the sole dependency on another feature's data.
 */
@RepositoryBinding(binds = SubscriptionRepository::class)
internal class SubscriptionRepositoryImpl(
    @FromStore(AppStoreIds.Subscriptions) private val subscriptionsStore: Store<Unit, List<Subscription>>,
    @FromStore(AppStoreIds.SubscriptionsMutable)
    private val subscriptionsWriteStore: MutableStore<String, Subscription>,
    @FromStore(AppStoreIds.SubscriptionPaymentsMutable)
    private val paymentsWriteStore: MutableStore<String, SubscriptionPayment>,
    private val subscriptionDao: SubscriptionDao,
    private val paymentDao: SubscriptionPaymentDao,
    private val accountRepository: AccountRepository,
) : SubscriptionRepository {

    override fun subscriptions(scope: CoroutineScope): ScreenDataStream<List<Subscription>> =
        subscriptionsStore.asScreenStream(
            key = Unit,
            cacheKey = AppCacheKeys.Subscriptions.LIST,
            scope = scope,
            fetchPolicy = FetchPolicy.CACHE_ONLY,
            isEmpty = { it.isEmpty() },
        )

    // Repository-internal keyed detail store — a single item as a ScreenDataStream.
    private val subscriptionDetailStore = provideSubscriptionDetailStore(subscriptionDao)

    override fun subscriptionDetail(id: String, scope: CoroutineScope): ScreenDataStream<Subscription> =
        subscriptionDetailStore.asScreenStream(
            key = id,
            cacheKey = AppCacheKeys.Subscriptions.item(id),
            scope = scope,
            fetchPolicy = FetchPolicy.CACHE_ONLY,
        )

    override fun totalMonthlyCost(): Flow<Double> =
        subscriptionDao.observeAll().map { rows -> rows.sumOf { it.toDomain().monthlyCost() } }

    override fun payments(subscriptionId: String): Flow<List<SubscriptionPayment>> =
        paymentDao.observeForSubscription(subscriptionId).map { rows -> rows.map { it.toDomain() } }

    override suspend fun upsert(subscription: Subscription) {
        subscriptionsWriteStore.write(
            StoreWriteRequest.of<String, Subscription, Any>(key = subscription.id, value = subscription),
        )
    }

    override suspend fun delete(subscriptionId: String) {
        paymentDao.deleteForSubscription(subscriptionId)
        subscriptionsWriteStore.clear(subscriptionId)
    }

    override suspend fun markPaid(payment: SubscriptionPayment) {
        paymentsWriteStore.write(
            StoreWriteRequest.of<String, SubscriptionPayment, Any>(key = payment.id, value = payment),
        )
        // Advance the item's next-due date by its cadence through the write store.
        subscriptionDao.getById(payment.subscriptionId)?.toDomain()?.let { item ->
            subscriptionsWriteStore.write(
                StoreWriteRequest.of<String, Subscription, Any>(
                    key = item.id,
                    value = item.copy(
                        nextDueMs = advanceDue(item.nextDueMs, item.cadence),
                        updatedAtMs = payment.paidAtMs,
                    ),
                ),
            )
        }
        // Cross-feature seam: a linked account is debited by the paid amount.
        payment.accountId?.let { accountId ->
            accountRepository.adjustBalance(accountId, -payment.amount, payment.paidAtMs)
        }
    }
}
