/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.database.money.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow
import kpt.core.base.database.annotation.DbDao
import kpt.core.database.money.entity.BalanceSnapshotEntity

/**
 * Data-access object for the `money_balance_snapshots` table (append-only balance history).
 *
 * A single account's trend reads [observeForAccount] (newest first); the net-worth sparkline
 * reads [observeAll] (oldest first, chronological). Writes are `suspend`. Deleting an account
 * removes its snapshots via [deleteForAccount].
 */
@DbDao
@Dao
interface BalanceSnapshotDao {

    /** Observe one account's snapshots, newest first — for the detail screen's history + trend. */
    @Query("SELECT * FROM money_balance_snapshots WHERE accountId = :accountId ORDER BY recordedAtMs DESC")
    fun observeForAccount(accountId: String): Flow<List<BalanceSnapshotEntity>>

    /** Observe every snapshot, oldest first — the chronological series the net-worth sparkline folds. */
    @Query("SELECT * FROM money_balance_snapshots ORDER BY recordedAtMs ASC")
    fun observeAll(): Flow<List<BalanceSnapshotEntity>>

    /** Insert-or-replace a snapshot by its [BalanceSnapshotEntity.id]. */
    @Upsert(entity = BalanceSnapshotEntity::class)
    suspend fun insert(entity: BalanceSnapshotEntity)

    /** Remove every snapshot of an account — called when the account is deleted. */
    @Query("DELETE FROM money_balance_snapshots WHERE accountId = :accountId")
    suspend fun deleteForAccount(accountId: String)

    /** Clears every row. Called on logout via `StoreCacheManager.clearAll()` and the store's `deleteAll`. */
    @Query("DELETE FROM money_balance_snapshots")
    suspend fun deleteAll()
}
