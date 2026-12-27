/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.subscriptions.ui

import kpt.core.model.subscriptions.Cadence
import kpt.core.model.subscriptions.Subscription
import kpt.core.model.subscriptions.SubscriptionKind
import kpt.core.model.subscriptions.SubscriptionPayment

private const val BASE_MS = 1_759_276_800_000L

/** A sample subscription with deterministic timestamps. */
internal fun sampleSubscription(
    id: String = "sub-netflix",
    name: String = "Netflix",
    kind: SubscriptionKind = SubscriptionKind.SUBSCRIPTION,
    amount: Double = 15.99,
    cadence: Cadence = Cadence.MONTHLY,
    nextDueMs: Long = BASE_MS,
    category: String? = "Streaming",
    createdAtMs: Long = BASE_MS,
): Subscription = Subscription(
    id = id,
    name = name,
    kind = kind,
    amount = amount,
    cadence = cadence,
    nextDueMs = nextDueMs,
    category = category,
    createdAtMs = createdAtMs,
    updatedAtMs = createdAtMs,
)

/** A sample payment toward [subscriptionId]. */
internal fun samplePayment(
    id: String = "pay-01",
    subscriptionId: String = "sub-netflix",
    amount: Double = 15.99,
    accountId: String? = null,
    paidAtMs: Long = BASE_MS,
): SubscriptionPayment = SubscriptionPayment(
    id = id,
    subscriptionId = subscriptionId,
    amount = amount,
    accountId = accountId,
    paidAtMs = paidAtMs,
)
