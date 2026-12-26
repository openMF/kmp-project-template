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
import androidx.room3.Insert
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow
import kpt.core.base.database.annotation.DbDao
import kpt.core.database.goals.entity.GoalContributionEntity

/**
 * Room DAO for goal contributions (F3). The per-goal history + the summed-saved projections are
 * reactive so the goals list, detail progress and total-saved hero all stay live as contributions
 * land.
 */
@DbDao
@Dao
interface GoalContributionDao {
    /** Contributions for one goal, newest first. */
    @Query("SELECT * FROM money_goal_contributions WHERE goalId = :goalId ORDER BY contributedAtMs DESC")
    fun observeForGoal(goalId: String): Flow<List<GoalContributionEntity>>

    /** All contributions, newest first (used to fold per-goal saved totals for the list). */
    @Query("SELECT * FROM money_goal_contributions ORDER BY contributedAtMs DESC")
    fun observeAll(): Flow<List<GoalContributionEntity>>

    /** Summed saved for one goal (0 when none). */
    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM money_goal_contributions WHERE goalId = :goalId")
    fun observeSavedForGoal(goalId: String): Flow<Double>

    /** Summed saved across every goal (the total-saved hero). */
    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM money_goal_contributions")
    fun observeTotalSaved(): Flow<Double>

    /** Insert a contribution. */
    @Insert
    suspend fun insert(contribution: GoalContributionEntity)

    /** Delete all contributions for a goal (when the goal is deleted). */
    @Query("DELETE FROM money_goal_contributions WHERE goalId = :goalId")
    suspend fun deleteForGoal(goalId: String)

    /** Null out a deleted account's link on contributions (keeps history, drops the seam). */
    @Query("UPDATE money_goal_contributions SET accountId = NULL WHERE accountId = :accountId")
    suspend fun clearAccountLink(accountId: String)

    /** Wipe all contributions (logout / cache clear). */
    @Query("DELETE FROM money_goal_contributions")
    suspend fun clear()
}
