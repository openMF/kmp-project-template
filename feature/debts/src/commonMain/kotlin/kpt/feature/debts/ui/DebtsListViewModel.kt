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

package kpt.feature.debts.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kpt.core.base.store.screen.ScreenDataStream
import kpt.core.base.store.screen.mapContent
import kpt.core.base.ui.viewmodel.BaseViewModel
import kpt.core.data.debts.DebtRepository
import kpt.core.model.debts.Debt
import kpt.core.model.debts.PayoffStrategy
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

/**
 * Read-side ViewModel for `DebtsListScreen`. [debts] is the offline-local stream the screen renders;
 * [totalOwed] is the hero fold; [strategy] is in-state (avalanche/snowball) and the screen reorders
 * the cards by it (`orderByStrategy`) + folds each into a DebtPayoff. `S = Unit`.
 */
class DebtsListViewModel(
    private val debtRepository: DebtRepository,
) : BaseViewModel<Unit, Nothing, Nothing>(Unit) {

    /** All debts, as the stream the screen renders directly. */
    val debts: ScreenDataStream<DebtsListUiState> =
        debtRepository.debts(viewModelScope).mapContent { list, _ -> DebtsListUiState(debts = list) }

    /** Total owed across all debts — the list hero. */
    val totalOwed: StateFlow<Double> = debtRepository.totalOwed()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), 0.0)

    /** The in-state payoff strategy (avalanche / snowball). Pure UI state — reorders without re-query. */
    var strategy by mutableStateOf(PayoffStrategy.AVALANCHE)
        private set

    /** Switch the payoff strategy. */
    fun onStrategyChange(value: PayoffStrategy) {
        strategy = value
    }

    /** Current instant (epoch millis) for the payoff projection. */
    fun nowMs(): Long = Clock.System.now().toEpochMilliseconds()

    override fun handleAction(action: Nothing) = Unit

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}

/** The debts-list read-model: every debt (the screen reorders by strategy + folds payoff). */
data class DebtsListUiState(
    /** All debts, newest first. */
    val debts: List<Debt>,
)
