/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.database.goals.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow
import kpt.core.base.database.annotation.DbDao
import kpt.core.database.goals.entity.GoalEntity

/**
 * Room DAO for savings goals (F3). Reactive reads back the goals list + a single goal; writes are
 * upsert + delete. The reactive queries feed the Store5 OFFLINE_LOCAL_ONLY `GoalsStore`.
 */
@DbDao
@Dao
interface GoalDao {
    /** All goals, newest first. */
    @Query("SELECT * FROM money_goals ORDER BY createdAtMs DESC")
    fun observeAll(): Flow<List<GoalEntity>>

    /** One goal by id, reactive; null when absent (deleted). */
    @Query("SELECT * FROM money_goals WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<GoalEntity?>

    /** One goal by id, one-shot (form hydrate). */
    @Query("SELECT * FROM money_goals WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): GoalEntity?

    /** Insert or replace a goal. */
    @Upsert
    suspend fun upsert(goal: GoalEntity)

    /** Delete a goal by id. */
    @Query("DELETE FROM money_goals WHERE id = :id")
    suspend fun deleteById(id: String)

    /** Wipe all goals (logout / cache clear). */
    @Query("DELETE FROM money_goals")
    suspend fun clear()
}
