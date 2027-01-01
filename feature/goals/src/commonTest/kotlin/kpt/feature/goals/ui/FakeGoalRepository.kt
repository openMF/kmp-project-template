/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
@file:OptIn(kpt.core.base.store.screen.ExperimentalScreenDataStreamTestingApi::class)

package kpt.feature.goals.ui

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kpt.core.base.store.screen.ScreenDataStream
import kpt.core.base.store.screen.ScreenState
import kpt.core.base.store.screen.screenDataStreamForTesting
import kpt.core.data.goals.GoalRepository
import kpt.core.model.goals.Goal
import kpt.core.model.goals.GoalContribution

/**
 * In-memory [GoalRepository] for feature-level VM tests — no Room, no Store5. Mirrors the production
 * read shape (goals newest-first; saved folds from the contributions) and records the last writes
 * ([lastUpsert], [lastDeleted], [lastContribution]) so the form + detail tests can assert the save /
 * delete / contribution contracts — including that a contribution carries its linked account id.
 */
internal class FakeGoalRepository : GoalRepository {

    private val goalsState = MutableStateFlow<List<Goal>>(emptyList())
    private val contributionsState = MutableStateFlow<List<GoalContribution>>(emptyList())

    /** The last goal written / goal id deleted / contribution recorded. */
    var lastUpsert: Goal? = null
        private set
    var lastDeleted: String? = null
        private set
    var lastContribution: GoalContribution? = null
        private set

    /** Synchronous seed for tests. */
    fun seedGoals(vararg items: Goal) {
        goalsState.value = items.toList()
    }

    /** Synchronous contribution seed for tests. */
    fun seedContributions(vararg items: GoalContribution) {
        contributionsState.value = items.toList()
    }

    override fun goals(scope: CoroutineScope): ScreenDataStream<List<Goal>> =
        screenDataStreamForTesting(
            goalsState.map { rows -> if (rows.isEmpty()) ScreenState.Empty else ScreenState.Content(rows) },
        )

    override fun goalDetail(id: String, scope: CoroutineScope): ScreenDataStream<Goal> =
        screenDataStreamForTesting(
            goalsState.map { rows ->
                rows.firstOrNull { it.id == id }?.let { ScreenState.Content(it) } ?: ScreenState.Empty
            },
        )

    override fun savedByGoal(): Flow<Map<String, Double>> = contributionsState.map { rows ->
        rows.groupBy { it.goalId }.mapValues { (_, cs) -> cs.sumOf { it.amount } }
    }

    override fun savedForGoal(goalId: String): Flow<Double> = contributionsState.map { rows ->
        rows.filter { it.goalId == goalId }.sumOf { it.amount }
    }

    override fun totalSaved(): Flow<Double> = contributionsState.map { rows -> rows.sumOf { it.amount } }

    override fun contributions(goalId: String): Flow<List<GoalContribution>> = contributionsState.map { rows ->
        rows.filter { it.goalId == goalId }.sortedByDescending { it.contributedAtMs }
    }

    override suspend fun upsert(goal: Goal) {
        lastUpsert = goal
        goalsState.value = goalsState.value.filterNot { it.id == goal.id } + goal
    }

    override suspend fun delete(goalId: String) {
        lastDeleted = goalId
        goalsState.value = goalsState.value.filterNot { it.id == goalId }
        contributionsState.value = contributionsState.value.filterNot { it.goalId == goalId }
    }

    override suspend fun addContribution(contribution: GoalContribution) {
        lastContribution = contribution
        contributionsState.value = contributionsState.value + contribution
    }
}
