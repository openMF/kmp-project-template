/*
 * Copyright 2025 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.emicalculator.ui

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.map
import kpt.core.base.store.screen.ScreenDataStream
import kpt.core.base.store.screen.switchScreenStream
import kpt.core.base.ui.viewmodel.BaseViewModel
import kpt.core.data.emi.EmiCalculatorRepository
import kpt.core.model.emi.EmiResult
import kpt.core.store.emi.impl.EmiParams

/**
 * EMI calculator — the `calculator_pure` combo on the DYNAMIC-KEY read shape.
 *
 * The form inputs ARE the Store key, so each distinct parameter set is its own cache entry and
 * [switchScreenStream] re-keys on every change. The result reaches the screen as a stream like every
 * other read surface — `ScreenContent(stream = emi)` — instead of a bespoke nullable `StateFlow`
 * with a hand-rolled `?.let` in the composable. The inputs live in `S` ([EmiState]); the result does not.
 */
class EmiCalculatorViewModel(
    private val repository: EmiCalculatorRepository,
) : BaseViewModel<EmiState, Nothing, EmiAction>(EmiState()) {

    /** The computed EMI, derived from [stateFlow] so it cannot disagree with the inputs on screen. */
    val emi: ScreenDataStream<EmiResult> = stateFlow
        .map { EmiParams(it.principal, it.ratePercent, it.tenureMonths) }
        .switchScreenStream { params ->
            // Incomplete inputs are Empty (a null build), not Error — the user simply hasn't finished
            // typing. Emitting Error here would render a failure for a valid in-progress form.
            if (params.isComputable) repository.emiStream(params, viewModelScope) else null
        }

    override fun handleAction(action: EmiAction) = when (action) {
        is EmiAction.UpdatePrincipal -> updateState { copy(principal = action.value) }
        is EmiAction.UpdateRate -> updateState { copy(ratePercent = action.value) }
        is EmiAction.UpdateTenure -> updateState { copy(tenureMonths = action.value) }
    }
}

/** The calculator's inputs. */
data class EmiState(
    /** Loan amount. */
    val principal: Double = 100000.0,
    /** APR as a percentage. */
    val ratePercent: Double = 8.5,
    /** Tenure in months. Must be > 0; the EMI formula divides by it, so the store validates before computing. */
    val tenureMonths: Int = 12,
)

/** One action per input. */
sealed class EmiAction {
    /**
     * Principal changed.
     *
     * @property value the new value.
     */
    data class UpdatePrincipal(val value: Double) : EmiAction()

    /**
     * Rate changed.
     *
     * @property value the new value.
     */
    data class UpdateRate(val value: Double) : EmiAction()

    /**
     * Tenure changed.
     *
     * @property value the new value.
     */
    data class UpdateTenure(val value: Int) : EmiAction()
}
