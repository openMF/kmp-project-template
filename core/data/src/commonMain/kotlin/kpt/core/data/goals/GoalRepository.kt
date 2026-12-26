/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.data.goals

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kpt.core.base.store.screen.ScreenDataStream
import kpt.core.model.goals.Goal
import kpt.core.model.goals.GoalContribution

/**
 * Local-only savings goals (F3). Read side is offline-local Store5 ([ScreenDataStream]); progress is
 * folded from the summed contributions. Writes are per-item mutations through the store.
 *
 * Logging a contribution that is linked to an F1 account also debits that account's balance — the
 * sanctioned cross-feature write seam (the only reach outside this feature's data).
 */
interface GoalRepository {

    /** Reactive stream of all goals, newest first (the list screen). */
    fun goals(scope: CoroutineScope): ScreenDataStream<List<Goal>>

    /** Reactive stream of a single goal (the detail screen); Empty when the id is absent/deleted. */
    fun goalDetail(id: String, scope: CoroutineScope): ScreenDataStream<Goal>

    /** Saved-so-far per goal id (goalId → summed contributions), for the list progress bars. */
    fun savedByGoal(): Flow<Map<String, Double>>

    /** Saved-so-far for one goal (the detail hero). */
    fun savedForGoal(goalId: String): Flow<Double>

    /** Total saved across every goal (the list hero). */
    fun totalSaved(): Flow<Double>

    /** Contribution history for one goal, newest first (the detail list). */
    fun contributions(goalId: String): Flow<List<GoalContribution>>

    /** Insert or update a goal. */
    suspend fun upsert(goal: Goal)

    /** Delete a goal and all its contributions. */
    suspend fun delete(goalId: String)

    /**
     * Log a contribution. When [GoalContribution.accountId] is set, the linked F1 account's balance
     * is debited by the amount (the cross-feature seam); otherwise it is a plain local record.
     */
    suspend fun addContribution(contribution: GoalContribution)
}
