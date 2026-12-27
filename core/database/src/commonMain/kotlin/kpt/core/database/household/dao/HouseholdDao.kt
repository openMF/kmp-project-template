/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.database.household.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow
import kpt.core.base.database.annotation.DbDao
import kpt.core.database.household.entity.HouseholdEntity

/** Room DAO for the single local household (F8). The demo seeds at most one. */
@DbDao
@Dao
interface HouseholdDao {
    /** The current household, reactive; null until one is created/joined. */
    @Query("SELECT * FROM money_households ORDER BY createdAtMs ASC LIMIT 1")
    fun observeCurrent(): Flow<HouseholdEntity?>

    /** The current household, one-shot. */
    @Query("SELECT * FROM money_households ORDER BY createdAtMs ASC LIMIT 1")
    suspend fun getCurrent(): HouseholdEntity?

    /** Insert or replace the household. */
    @Upsert
    suspend fun upsert(household: HouseholdEntity)

    /** Toggle cloud sync for a household. */
    @Query("UPDATE money_households SET cloudSyncEnabled = :enabled WHERE id = :id")
    suspend fun setCloudSync(id: String, enabled: Boolean)

    /** Wipe (logout / cache clear). */
    @Query("DELETE FROM money_households")
    suspend fun clear()
}
