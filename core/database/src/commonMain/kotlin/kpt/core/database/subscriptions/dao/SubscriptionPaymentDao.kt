/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.database.subscriptions.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow
import kpt.core.base.database.annotation.DbDao
import kpt.core.database.subscriptions.entity.SubscriptionPaymentEntity

/** Room DAO for subscription payments (F5). Per-item history + append-only inserts. */
@DbDao
@Dao
interface SubscriptionPaymentDao {
    /** Payments for one item, newest first. */
    @Query("SELECT * FROM money_subscription_payments WHERE subscriptionId = :subscriptionId ORDER BY paidAtMs DESC")
    fun observeForSubscription(subscriptionId: String): Flow<List<SubscriptionPaymentEntity>>

    /** All payments, newest first (for the write store's reader contract). */
    @Query("SELECT * FROM money_subscription_payments ORDER BY paidAtMs DESC")
    fun observeAll(): Flow<List<SubscriptionPaymentEntity>>

    /** Insert a payment. */
    @Insert
    suspend fun insert(payment: SubscriptionPaymentEntity)

    /** Delete all payments for an item (when the item is deleted). */
    @Query("DELETE FROM money_subscription_payments WHERE subscriptionId = :subscriptionId")
    suspend fun deleteForSubscription(subscriptionId: String)

    /** Null out a deleted account's link on payments (keeps history, drops the seam). */
    @Query("UPDATE money_subscription_payments SET accountId = NULL WHERE accountId = :accountId")
    suspend fun clearAccountLink(accountId: String)

    /** Wipe all payments (logout / cache clear). */
    @Query("DELETE FROM money_subscription_payments")
    suspend fun clear()
}
