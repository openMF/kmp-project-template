/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.database.goals.entity

import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey
import kpt.core.base.database.annotation.DbEntity

/**
 * Persistent row for one contribution toward a goal (F3). Stored locally only. Mirrors
 * [kpt.core.model.goals.GoalContribution]. The `goalId` index keeps the per-goal sum + history
 * reads fast.
 */
@DbEntity
@Entity(tableName = "money_goal_contributions", indices = [Index("goalId")])
data class GoalContributionEntity(
    /** Client-generated UUID. Primary key. */
    @PrimaryKey
    val id: String,
    /** The goal this contributes to (FK to money_goals.id). */
    val goalId: String,
    /** The contributed amount. */
    val amount: Double,
    /** Optional F1 account the money came from (cross-feature seam), or null. */
    val accountId: String?,
    /** Epoch millis of the contribution. */
    val contributedAtMs: Long,
)
