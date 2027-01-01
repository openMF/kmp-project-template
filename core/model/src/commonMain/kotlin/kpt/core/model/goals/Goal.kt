/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.model.goals

import kotlinx.serialization.Serializable

/**
 * A named savings goal the user works toward (F3 Money Toolkit). Purely local, no remote sync.
 *
 * A goal has a [targetAmount] and an optional [targetDateMs] deadline; progress comes from the sum
 * of its [GoalContribution]s (held separately, so the goal row never has to be rewritten on every
 * contribution). The computed [GoalProgress] projection joins a goal with its saved total.
 *
 * @property id Stable identifier (client-generated UUID). Primary key.
 * @property name User-facing goal name, e.g. "Emergency Fund".
 * @property targetAmount The amount to reach, in the user's currency (> 0).
 * @property targetDateMs Optional deadline (epoch millis), or null for no date.
 * @property createdAtMs Epoch millis when the goal was created.
 * @property updatedAtMs Epoch millis of the most recent edit.
 */
@Serializable
data class Goal(
    val id: String,
    val name: String,
    val targetAmount: Double,
    val targetDateMs: Long?,
    val createdAtMs: Long,
    val updatedAtMs: Long,
)

/**
 * One contribution toward a [Goal]. Purely local.
 *
 * @property id Stable identifier (client-generated UUID). Primary key.
 * @property goalId The goal this contributes to (FK to [Goal.id]).
 * @property amount The contributed amount (> 0).
 * @property accountId Optional F1 account the money came from (the cross-feature seam), or null.
 * @property contributedAtMs Epoch millis of the contribution.
 */
@Serializable
data class GoalContribution(
    val id: String,
    val goalId: String,
    val amount: Double,
    val accountId: String?,
    val contributedAtMs: Long,
)

/**
 * Computed progress for one goal — the goals list + detail read model. Not persisted; folded at the
 * repository/VM layer from a [Goal] and its summed contributions.
 *
 * @property goal The goal.
 * @property saved Total contributed so far (≥ 0).
 * @property projectedCompletionMs Estimated completion instant from recent contribution pace, or
 *   null when there is too little history (< 2 contributions) or the goal is already reached.
 */
@Serializable
data class GoalProgress(
    val goal: Goal,
    val saved: Double,
    val projectedCompletionMs: Long?,
) {
    /** Fraction of the target saved in [0, ∞); 1.0+ means reached. Guards a non-positive target. */
    val fraction: Double get() = if (goal.targetAmount <= 0.0) 1.0 else saved / goal.targetAmount

    /** Amount still needed to reach the target; 0 when reached. */
    val remaining: Double get() = (goal.targetAmount - saved).coerceAtLeast(0.0)

    /** True once the saved total has met or passed the target. */
    val isReached: Boolean get() = saved >= goal.targetAmount
}

/**
 * Build a [GoalProgress], computing the projected completion instant from the goal's funding pace
 * (saved so far over elapsed time since creation, extrapolated to the remaining amount). Pure — no
 * clock, no I/O — so it is fully testable; callers pass [nowMs].
 *
 * Projection is null when the goal is already reached, nothing has been saved yet, or no time has
 * elapsed (can't infer a rate) — the UI then shows no date rather than a misleading one.
 */
fun goalProgressOf(goal: Goal, saved: Double, nowMs: Long): GoalProgress {
    val remaining = (goal.targetAmount - saved).coerceAtLeast(0.0)
    val elapsedMs = nowMs - goal.createdAtMs
    val projectedCompletionMs: Long? = if (saved > 0.0 && remaining > 0.0 && elapsedMs > 0L) {
        val ratePerMs = saved / elapsedMs
        if (ratePerMs > 0.0) nowMs + (remaining / ratePerMs).toLong() else null
    } else {
        null
    }
    return GoalProgress(goal = goal, saved = saved, projectedCompletionMs = projectedCompletionMs)
}
