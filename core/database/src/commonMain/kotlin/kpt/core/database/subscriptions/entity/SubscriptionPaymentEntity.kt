/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.database.subscriptions.entity

import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey
import kpt.core.base.database.annotation.DbEntity

/**
 * Persistent row for one payment toward a subscription (F5). Stored locally only. Mirrors
 * [kpt.core.model.subscriptions.SubscriptionPayment]. The `subscriptionId` index keeps the per-item
 * history read fast.
 */
@DbEntity
@Entity(tableName = "money_subscription_payments", indices = [Index("subscriptionId")])
data class SubscriptionPaymentEntity(
    /** Client-generated UUID. Primary key. */
    @PrimaryKey
    val id: String,
    /** The item this pays (FK to money_subscriptions.id). */
    val subscriptionId: String,
    /** The paid amount. */
    val amount: Double,
    /** Optional F1 account the money came from (cross-feature seam), or null. */
    val accountId: String?,
    /** Epoch millis of the payment. */
    val paidAtMs: Long,
)
