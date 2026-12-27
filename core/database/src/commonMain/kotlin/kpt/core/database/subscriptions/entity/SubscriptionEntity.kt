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
import androidx.room3.PrimaryKey
import kpt.core.base.database.annotation.DbEntity
import kpt.core.model.subscriptions.Cadence
import kpt.core.model.subscriptions.SubscriptionKind

/**
 * Persistent row for a recurring bill / subscription (F5). Stored locally only. Mirrors
 * [kpt.core.model.subscriptions.Subscription]; mapping lives in `core/store/subscriptions/`. `kind`
 * and `cadence` use the [kpt.core.database.subscriptions.converter.SubscriptionTypeConverters].
 */
@DbEntity
@Entity(tableName = "money_subscriptions")
data class SubscriptionEntity(
    /** Client-generated UUID. Primary key. */
    @PrimaryKey
    val id: String,
    /** User-facing name. */
    val name: String,
    /** Bill or subscription. */
    val kind: SubscriptionKind,
    /** The per-cycle charge. */
    val amount: Double,
    /** How often it charges. */
    val cadence: Cadence,
    /** Epoch millis of the next due date. */
    val nextDueMs: Long,
    /** Optional free-text category, or null. */
    val category: String?,
    /** Epoch millis when the item was added. */
    val createdAtMs: Long,
    /** Epoch millis of the most recent edit. */
    val updatedAtMs: Long,
)
