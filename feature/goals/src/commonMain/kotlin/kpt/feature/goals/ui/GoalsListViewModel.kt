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
import kpt.core.base.ui.viewmodel.BaseViewModel
import kpt.core.data.goals.GoalRepository
import kpt.core.model.goals.Goal
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

/**
 * Read-side ViewModel for `GoalsListScreen` — the LOCAL-LIST read shape.
 *
 * [goals] is the offline-local [GoalRepository.goals] stream the screen renders via `ScreenContent`
 * (Loading / Empty / Error owned by the stream). [savedByGoal] and [totalSaved] are the SEPARATE
 * reactive folds of the contributions (goalId → saved, and the grand total for the hero); the screen
 * joins each goal with its saved total through `goalProgressOf` to draw the progress bars.
 * `S = Unit` — no screen-local MVI state.
 */
class GoalsListViewModel(
    private val goalRepository: GoalRepository,
) : BaseViewModel<Unit, Nothing, Nothing>(Unit) {

    /** All goals (newest first), as the stream the screen renders directly. */
    val goals: ScreenDataStream<GoalsListUiState> =
        goalRepository.goals(viewModelScope).mapContent { list, _ -> GoalsListUiState(goals = list) }

    /** goalId → amount saved so far (summed contributions) — drives each card's progress. */
    val savedByGoal: StateFlow<Map<String, Double>> = goalRepository.savedByGoal()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyMap())

    /** Total saved across every goal — the list hero. */
    val totalSaved: StateFlow<Double> = goalRepository.totalSaved()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), 0.0)

    /** Current instant (epoch millis) for the projected-completion math; read once per recomposition. */
    fun nowMs(): Long = Clock.System.now().toEpochMilliseconds()

    override fun handleAction(action: Nothing) = Unit

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}

/** The goals-list read-model: every goal (the screen folds in each goal's saved total for progress). */
data class GoalsListUiState(
    /** All goals, newest first. */
    val goals: List<Goal>,
)
