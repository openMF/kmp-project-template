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
import androidx.room3.Query
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow
import kpt.core.base.database.annotation.DbDao
import kpt.core.database.subscriptions.entity.SubscriptionEntity

/** Room DAO for subscriptions (F5). Reactive list + single reads; upsert + delete writes. */
@DbDao
@Dao
interface SubscriptionDao {
    /** All items, soonest-due first (the list buckets by due in-domain). */
    @Query("SELECT * FROM money_subscriptions ORDER BY nextDueMs ASC")
    fun observeAll(): Flow<List<SubscriptionEntity>>

    /** One item by id, reactive; null when absent/deleted. */
    @Query("SELECT * FROM money_subscriptions WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<SubscriptionEntity?>

    /** One item by id, one-shot (form hydrate + mark-paid advance read). */
    @Query("SELECT * FROM money_subscriptions WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): SubscriptionEntity?

    /** Insert or replace an item. */
    @Upsert
    suspend fun upsert(subscription: SubscriptionEntity)

    /** Delete an item by id. */
    @Query("DELETE FROM money_subscriptions WHERE id = :id")
    suspend fun deleteById(id: String)

    /** Wipe all items (logout / cache clear). */
    @Query("DELETE FROM money_subscriptions")
    suspend fun clear()
}
