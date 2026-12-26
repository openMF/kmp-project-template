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

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kpt.core.base.store.screen.ScreenDataStream
import kpt.core.base.store.screen.mapContent
import kpt.core.base.store.submit.SubmitHandler
import kpt.core.base.store.submit.submitHandler
import kpt.core.base.ui.viewmodel.BaseViewModel
import kpt.core.data.debts.DebtRepository
import kpt.core.model.debts.Debt
import kpt.core.model.debts.DebtPayment
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

/**
 * Read-side ViewModel for `DebtDetailScreen` plus a delete action. [debt] is the single-debt stream
 * the screen renders (payoff folded via `debtPayoffOf`); [payments] is the history; [deleteSubmit]
 * deletes the debt + its payments and the screen pops back on `Submitted`.
 */
class DebtDetailViewModel(
    private val debtRepository: DebtRepository,
    private val debtId: String,
) : BaseViewModel<Unit, Nothing, Nothing>(Unit) {

    /** The debt, as the stream the screen renders directly. */
    val debt: ScreenDataStream<DebtDetailUiState> =
        debtRepository.debtDetail(debtId, viewModelScope).mapContent { d, _ -> DebtDetailUiState(debt = d) }

    /** Payment history, newest first — the detail list. */
    val payments: StateFlow<List<DebtPayment>> = debtRepository.payments(debtId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    /** Write side for deletion. */
    val deleteSubmit: SubmitHandler<Unit> = viewModelScope.submitHandler()

    /** Current instant (epoch millis) for the payoff projection. */
    fun nowMs(): Long = Clock.System.now().toEpochMilliseconds()

    /** Delete this debt and all its payments. */
    fun delete() {
        deleteSubmit.submit { debtRepository.delete(debtId) }
    }

    override fun handleAction(action: Nothing) = Unit

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}

/** The debt-detail read-model: the debt (the screen folds payoff + reads payments). */
data class DebtDetailUiState(
    /** The debt being shown. */
    val debt: Debt,
)
