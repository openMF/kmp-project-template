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
import kpt.core.database.household.entity.HouseholdMemberEntity

/** Room DAO for household members (F8). */
@DbDao
@Dao
interface HouseholdMemberDao {
    /** Members of a household, join order. */
    @Query("SELECT * FROM money_household_members WHERE householdId = :householdId ORDER BY joinedAtMs ASC")
    fun observeByHousehold(householdId: String): Flow<List<HouseholdMemberEntity>>

    /** One member by id, reactive; null when absent. */
    @Query("SELECT * FROM money_household_members WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<HouseholdMemberEntity?>

    /** Insert or replace a member. */
    @Upsert
    suspend fun upsert(member: HouseholdMemberEntity)

    /** Remove a member. */
    @Query("DELETE FROM money_household_members WHERE id = :id")
    suspend fun deleteById(id: String)

    /** Wipe (logout / cache clear). */
    @Query("DELETE FROM money_household_members")
    suspend fun clear()
}
