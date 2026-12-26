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
import androidx.room3.PrimaryKey
import kpt.core.base.database.annotation.DbEntity

/**
 * Persistent row for a savings goal (F3). Stored locally only. Mirrors
 * [kpt.core.model.goals.Goal]; mapping lives in `core/store/goals/`. All primitives — no converter.
 * Progress is NOT stored; it is summed from `money_goal_contributions` so the goal row is never
 * rewritten on every contribution.
 */
@DbEntity
@Entity(tableName = "money_goals")
data class GoalEntity(
    /** Client-generated UUID. Primary key. */
    @PrimaryKey
    val id: String,
    /** User-facing goal name. */
    val name: String,
    /** The amount to reach. */
    val targetAmount: Double,
    /** Optional deadline (epoch millis), or null. */
    val targetDateMs: Long?,
    /** Epoch millis when the goal was created. */
    val createdAtMs: Long,
    /** Epoch millis of the most recent edit. */
    val updatedAtMs: Long,
)
