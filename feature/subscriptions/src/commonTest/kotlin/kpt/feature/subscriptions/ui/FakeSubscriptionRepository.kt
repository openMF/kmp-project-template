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

package kpt.feature.subscriptions.ui

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kpt.core.base.store.screen.ScreenDataStream
import kpt.core.base.store.screen.ScreenState
import kpt.core.base.store.screen.screenDataStreamForTesting
import kpt.core.data.subscriptions.SubscriptionRepository
import kpt.core.model.subscriptions.Subscription
import kpt.core.model.subscriptions.SubscriptionPayment
import kpt.core.model.subscriptions.advanceDue
import kpt.core.model.subscriptions.monthlyCost

/**
 * In-memory [SubscriptionRepository] for feature-level VM tests. Mirrors the mark-paid write (advance
 * next-due + record payment) and records the last writes so the form + detail tests can assert the
 * contracts (including that a payment carries its linked account id and advances the due date).
 */
internal class FakeSubscriptionRepository : SubscriptionRepository {

    private val itemsState = MutableStateFlow<List<Subscription>>(emptyList())
    private val paymentsState = MutableStateFlow<List<SubscriptionPayment>>(emptyList())

    /** The last item written / id deleted / payment recorded. */
    var lastUpsert: Subscription? = null
        private set
    var lastDeleted: String? = null
        private set
    var lastPayment: SubscriptionPayment? = null
        private set

    /** Synchronous seed for tests. */
    fun seed(vararg items: Subscription) {
        itemsState.value = items.toList()
    }

    override fun subscriptions(scope: CoroutineScope): ScreenDataStream<List<Subscription>> =
        screenDataStreamForTesting(
            itemsState.map { rows -> if (rows.isEmpty()) ScreenState.Empty else ScreenState.Content(rows) },
        )

    override fun subscriptionDetail(id: String, scope: CoroutineScope): ScreenDataStream<Subscription> =
        screenDataStreamForTesting(
            itemsState.map { rows ->
                rows.firstOrNull { it.id == id }?.let { ScreenState.Content(it) } ?: ScreenState.Empty
            },
        )

    override fun totalMonthlyCost(): Flow<Double> = itemsState.map { rows -> rows.sumOf { it.monthlyCost() } }

    override fun payments(subscriptionId: String): Flow<List<SubscriptionPayment>> = paymentsState.map { rows ->
        rows.filter { it.subscriptionId == subscriptionId }.sortedByDescending { it.paidAtMs }
    }

    override suspend fun upsert(subscription: Subscription) {
        lastUpsert = subscription
        itemsState.value = itemsState.value.filterNot { it.id == subscription.id } + subscription
    }

    override suspend fun delete(subscriptionId: String) {
        lastDeleted = subscriptionId
        itemsState.value = itemsState.value.filterNot { it.id == subscriptionId }
        paymentsState.value = paymentsState.value.filterNot { it.subscriptionId == subscriptionId }
    }

    override suspend fun markPaid(payment: SubscriptionPayment) {
        lastPayment = payment
        paymentsState.value = paymentsState.value + payment
        // Mirror production: advance the item's next-due date by its cadence.
        itemsState.value = itemsState.value.map { item ->
            if (item.id == payment.subscriptionId) {
                item.copy(nextDueMs = advanceDue(item.nextDueMs, item.cadence))
            } else {
                item
            }
        }
    }
}
