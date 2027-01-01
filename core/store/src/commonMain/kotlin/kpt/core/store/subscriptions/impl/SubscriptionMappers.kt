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

import kpt.core.database.subscriptions.entity.SubscriptionEntity
import kpt.core.database.subscriptions.entity.SubscriptionPaymentEntity
import kpt.core.model.subscriptions.Subscription
import kpt.core.model.subscriptions.SubscriptionPayment

/** Entity → domain for a subscription. */
fun SubscriptionEntity.toDomain(): Subscription = Subscription(
    id = id,
    name = name,
    kind = kind,
    amount = amount,
    cadence = cadence,
    nextDueMs = nextDueMs,
    category = category,
    createdAtMs = createdAtMs,
    updatedAtMs = updatedAtMs,
)

/** Domain → entity for a subscription. */
fun Subscription.toEntity(): SubscriptionEntity = SubscriptionEntity(
    id = id,
    name = name,
    kind = kind,
    amount = amount,
    cadence = cadence,
    nextDueMs = nextDueMs,
    category = category,
    createdAtMs = createdAtMs,
    updatedAtMs = updatedAtMs,
)

/** Entity → domain for a payment. */
fun SubscriptionPaymentEntity.toDomain(): SubscriptionPayment = SubscriptionPayment(
    id = id,
    subscriptionId = subscriptionId,
    amount = amount,
    accountId = accountId,
    paidAtMs = paidAtMs,
)

/** Domain → entity for a payment. */
fun SubscriptionPayment.toEntity(): SubscriptionPaymentEntity = SubscriptionPaymentEntity(
    id = id,
    subscriptionId = subscriptionId,
    amount = amount,
    accountId = accountId,
    paidAtMs = paidAtMs,
)
