/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.calculators.amortizationcalc

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kpt.core.base.store.screen.ScreenDataStream
import kpt.core.base.store.screen.ScreenState
import kpt.core.base.store.screen.loadOnce
import kpt.core.base.store.screen.switchScreenStream
import kpt.core.base.ui.viewmodel.BaseViewModel
import kpt.core.data.banking.LoanRepository
import kpt.core.data.calc.AmortizationCalcRepository
import kpt.core.model.banking.Loan
import kpt.core.model.calc.AmortizationBreakdown
import kpt.core.store.calc.impl.AmortizationCalcParams

/**
 * VM for B3 Amortization Schedule.
 *
 * Two modes:
 * - **Loan-backed** — when [loanId] is non-null, on init the VM reads the
 *   matching loan from [LoanRepository.observeById] and pre-fills the inputs.
 *   Users can still tweak the values to model "what-if" scenarios without
 *   mutating the saved loan.
 * - **Inline** — when [loanId] is `null`, the user enters principal / rate /
 *   tenure from scratch.
 *
 * The schedule + summary come from the MEMORY_ONLY Store5 store keyed on the inputs
 * ([AmortizationCalcParams]), consumed as a `ScreenState` like every other read surface.
 */
class AmortizationViewModel(
    private val repository: LoanRepository,
    private val calcRepository: AmortizationCalcRepository,
    private val loanId: String? = null,
) : BaseViewModel<AmortizationState, Nothing, AmortizationAction>(AmortizationState()) {

    /**
     * Schedule AND summary as ONE Store-backed stream — the DYNAMIC-KEY read shape, rendered by
     * `ScreenContent(stream = breakdown)`.
     *
     * They were two independently-derived `StateFlow`s off the form state; both come from the
     * same inputs, so they are one Store value now — the screen can never show a schedule from
     * one parameter set beside a summary from another, and a 240-row schedule is no longer
     * rebuilt from scratch on every keystroke that returns to a previous value. `retry()` reaches
     * the stream for the CURRENT parameters, so the screen's state transitions the same way as on
     * first load.
     */
    val breakdown: ScreenDataStream<AmortizationBreakdown> = stateFlow
        .map { AmortizationCalcParams(it.principal, it.ratePercent, it.tenureMonths) }
        .switchScreenStream { params ->
            // Incomplete inputs are Empty (a null build), not Error — the user hasn't finished typing.
            if (params.isComputable) calcRepository.breakdownStream(params, viewModelScope) else null
        }

    init {
        if (loanId != null) {
            // Seed the form ONCE from the source loan, read THROUGH the store-backed detail stream
            // (not a raw `repository.observeById`). `loadOnce()` stops after the first Content, so a
            // later write to that loan never overwrites the what-if values the user has typed;
            // Loading/Empty/Error leave the inputs untouched.
            // stream-seed: one-shot form prefill — the form, not the store, owns these values afterwards
            repository.loanDetailStream(loanId, viewModelScope).loadOnce().state
                .onEach { screenState ->
                    (screenState as? ScreenState.Content<Loan>)?.data?.let {
                        updateState {
                            copy(
                                principal = it.principal,
                                ratePercent = it.annualRatePercent,
                                tenureMonths = it.tenureMonths,
                                sourceLoanId = it.id,
                                sourceLoanName = it.name,
                            )
                        }
                    }
                }
                .launchIn(viewModelScope)
        }
    }

    override fun handleAction(action: AmortizationAction) = when (action) {
        is AmortizationAction.UpdatePrincipal ->
            updateState { copy(principal = action.value) }
        is AmortizationAction.UpdateRate ->
            updateState { copy(ratePercent = action.value) }
        is AmortizationAction.UpdateTenure ->
            updateState { copy(tenureMonths = action.value) }
    }
}

/** The schedule's inputs, plus which tracked loan they were prefilled from. */
data class AmortizationState(
    /** Loan amount. */
    val principal: Double = 100_000.0,
    /** APR as a percentage. */
    val ratePercent: Double = 8.5,
    /**
     * Tenure in months. Drives the row count of the generated schedule, so a large value is what makes this screen
     * expensive.
     */
    val tenureMonths: Int = 60,
    /** Id of the tracked loan the inputs came from, or null when entered by hand. */
    val sourceLoanId: String? = null,
    /** Its name, so the screen can say which loan it is showing. */
    val sourceLoanName: String? = null,
)

/** One action per input. */
sealed class AmortizationAction {
    /**
     * Principal changed.
     *
     * @property value the new value.
     */
    data class UpdatePrincipal(val value: Double) : AmortizationAction()

    /**
     * Rate changed.
     *
     * @property value the new value.
     */
    data class UpdateRate(val value: Double) : AmortizationAction()

    /**
     * Tenure changed.
     *
     * @property value the new value.
     */
    data class UpdateTenure(val value: Int) : AmortizationAction()
}
