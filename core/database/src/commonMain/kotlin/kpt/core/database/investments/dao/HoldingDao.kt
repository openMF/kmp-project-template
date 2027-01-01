/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.database.investments.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow
import kpt.core.base.database.annotation.DbDao
import kpt.core.database.investments.entity.HoldingEntity

/** Room DAO for portfolio holdings (F6). Reactive list + single reads; upsert + delete writes. */
@DbDao
@Dao
interface HoldingDao {
    /** All holdings, newest first. */
    @Query("SELECT * FROM money_holdings ORDER BY createdAtMs DESC")
    fun observeAll(): Flow<List<HoldingEntity>>

    /** One holding by id, reactive; null when absent/deleted. */
    @Query("SELECT * FROM money_holdings WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<HoldingEntity?>

    /** One holding by id, one-shot (form hydrate). */
    @Query("SELECT * FROM money_holdings WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): HoldingEntity?

    /** Insert or replace a holding. */
    @Upsert
    suspend fun upsert(holding: HoldingEntity)

    /** Delete a holding by id. */
    @Query("DELETE FROM money_holdings WHERE id = :id")
    suspend fun deleteById(id: String)

    /** Wipe all holdings (logout / cache clear). */
    @Query("DELETE FROM money_holdings")
    suspend fun clear()
}
