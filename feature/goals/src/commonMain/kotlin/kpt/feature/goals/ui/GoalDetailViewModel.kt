/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
@file:OptIn(ExperimentalTime::class)

package kpt.feature.goals.ui

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kpt.core.base.store.screen.ScreenDataStream
import kpt.core.base.store.screen.mapContent
import kpt.core.base.store.submit.SubmitHandler
import kpt.core.base.store.submit.submitHandler
import kpt.core.base.ui.viewmodel.BaseViewModel
import kpt.core.data.goals.GoalRepository
import kpt.core.model.goals.Goal
import kpt.core.model.goals.GoalContribution
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

/**
 * Read-side ViewModel for `GoalDetailScreen` — the DETAIL read shape plus a delete action.
 *
 * [goal] is the single-goal offline stream the screen renders via `ScreenContent` (Empty when the id
 * is absent/deleted). [saved] and [contributions] are the SEPARATE reactive folds the hero + history
 * read; the screen computes progress with `goalProgressOf(goal, saved, nowMs)`. [deleteSubmit] is the
 * write side: on confirm it deletes the goal and its contributions, and the screen pops back on
 * `Submitted`.
 */
class GoalDetailViewModel(
    private val goalRepository: GoalRepository,
    private val goalId: String,
) : BaseViewModel<Unit, Nothing, Nothing>(Unit) {

    /** The goal, as the stream the screen renders directly. */
    val goal: ScreenDataStream<GoalDetailUiState> =
        goalRepository.goalDetail(goalId, viewModelScope).mapContent { g, _ -> GoalDetailUiState(goal = g) }

    /** Amount saved so far — the progress hero. */
    val saved: StateFlow<Double> = goalRepository.savedForGoal(goalId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), 0.0)

    /** Contribution history, newest first — the detail list. */
    val contributions: StateFlow<List<GoalContribution>> = goalRepository.contributions(goalId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    /** Write side for deletion — its `state` is the SubmitState the delete dialog surfaces. */
    val deleteSubmit: SubmitHandler<Unit> = viewModelScope.submitHandler()

    /** Current instant (epoch millis) for the projected-completion math. */
    fun nowMs(): Long = Clock.System.now().toEpochMilliseconds()

    /** Delete this goal and all its contributions. */
    fun delete() {
        deleteSubmit.submit { goalRepository.delete(goalId) }
    }

    override fun handleAction(action: Nothing) = Unit

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}

/** The goal-detail read-model: the goal (the screen folds in saved + contributions for the hero). */
data class GoalDetailUiState(
    /** The goal being shown. */
    val goal: Goal,
)
