/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.data.subscriptions

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kpt.core.base.store.screen.ScreenDataStream
import kpt.core.model.subscriptions.Subscription
import kpt.core.model.subscriptions.SubscriptionPayment

/**
 * Local-only bills & subscriptions (F5). Read side is offline-local Store5 ([ScreenDataStream]); the
 * monthly-cost roll-up normalizes each item's cadence. Writes are per-item mutations through the store.
 *
 * Marking an item paid advances its next-due date by its cadence and, when linked to an F1 account,
 * debits that account — the sanctioned cross-feature write seam (the only reach outside this feature).
 */
interface SubscriptionRepository {

    /** Reactive stream of all items (the list screen buckets by due date in-domain). */
    fun subscriptions(scope: CoroutineScope): ScreenDataStream<List<Subscription>>

    /** Reactive stream of a single item (the detail screen); Empty when the id is absent/deleted. */
    fun subscriptionDetail(id: String, scope: CoroutineScope): ScreenDataStream<Subscription>

    /** Total normalized monthly cost across every item (the list hero). */
    fun totalMonthlyCost(): Flow<Double>

    /** Payment history for one item, newest first (the detail list). */
    fun payments(subscriptionId: String): Flow<List<SubscriptionPayment>>

    /** Insert or update an item. */
    suspend fun upsert(subscription: Subscription)

    /** Delete an item and all its payments. */
    suspend fun delete(subscriptionId: String)

    /**
     * Mark an item paid: inserts the [SubscriptionPayment], advances the item's next-due date by its
     * cadence, and — when [SubscriptionPayment.accountId] is set — debits the linked F1 account by
     * the amount (the cross-feature seam).
     */
    suspend fun markPaid(payment: SubscriptionPayment)
}
