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
import kpt.core.database.household.entity.SharedExpenseEntity

/** Room DAO for shared expenses (F8) — the MUTABLE write store's source of truth. */
@DbDao
@Dao
interface SharedExpenseDao {
    /** A household's expenses, newest first (the activity list). */
    @Query("SELECT * FROM money_shared_expenses WHERE householdId = :householdId ORDER BY occurredAtMs DESC")
    fun observeByHousehold(householdId: String): Flow<List<SharedExpenseEntity>>

    /** One expense by id, reactive; null when absent. */
    @Query("SELECT * FROM money_shared_expenses WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<SharedExpenseEntity?>

    /** One expense by id, one-shot (sync replay rebuilds the payload from here). */
    @Query("SELECT * FROM money_shared_expenses WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): SharedExpenseEntity?

    /** A household's expenses, one-shot (the sync drain + cloud-toggle backlog). */
    @Query("SELECT * FROM money_shared_expenses WHERE householdId = :householdId ORDER BY occurredAtMs DESC")
    suspend fun getExpenses(householdId: String): List<SharedExpenseEntity>

    /** Insert or replace an expense. */
    @Upsert
    suspend fun upsert(expense: SharedExpenseEntity)

    /** Update just the sync state (after a mirror lands, fails, or conflicts). */
    @Query("UPDATE money_shared_expenses SET syncState = :syncState WHERE id = :id")
    suspend fun setSyncState(id: String, syncState: String)

    /** Delete an expense by id. */
    @Query("DELETE FROM money_shared_expenses WHERE id = :id")
    suspend fun deleteById(id: String)

    /** Wipe (logout / cache clear). */
    @Query("DELETE FROM money_shared_expenses")
    suspend fun clear()
}
