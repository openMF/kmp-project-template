/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.transactions.ui

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kpt.core.base.store.screen.ScreenDataStream
import kpt.core.base.store.screen.mapContent
import kpt.core.base.ui.viewmodel.BaseViewModel
import kpt.core.data.ledger.BudgetRepository
import kpt.core.model.ledger.BudgetSummary
import kpt.core.model.ledger.CategorySpend
import kpt.core.model.ledger.currentYearMonth

/**
 * Read-side ViewModel for `BudgetsScreen` — the COMPUTED budget-vs-actual read shape.
 *
 * All three reads are scoped to [yearMonth]. [budgets] is the store-backed stream that drives the
 * screen's ScreenState (no budgets → Empty); [categorySpend] is the COMPUTED projection (each
 * category's expense group-by joined against its limit — the F2 aggregation showcase); and
 * [summary] rolls up total budgeted vs total spent for the hero. `S = Unit` — the stream owns the
 * Loading / Empty / Error states; the screen renders the [categorySpend] rows when Content.
 */
class BudgetsViewModel(
    private val budgetRepository: BudgetRepository,
) : BaseViewModel<Unit, Nothing, Nothing>(Unit) {

    /** The month this screen shows (the device's current `YYYY-MM`). */
    val yearMonth: String = currentYearMonth()

    /** The month's budgets (store-backed) — drives Loading / Empty / Content. Count only in the read-model. */
    val budgets: ScreenDataStream<BudgetsUiState> =
        budgetRepository.budgetsForMonth(yearMonth, viewModelScope).mapContent { rows, _ ->
            BudgetsUiState(budgetCount = rows.size)
        }

    /** The computed per-category spend-vs-limit rows (newest-spend first) — the screen's cards. */
    val categorySpend: StateFlow<List<CategorySpend>> = budgetRepository.categorySpend(yearMonth)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    /** Total budgeted vs total spent for the month — the hero header. */
    val summary: StateFlow<BudgetSummary> = budgetRepository.budgetSummary(yearMonth)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), BudgetSummary(0.0, 0.0))

    override fun handleAction(action: Nothing) = Unit

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}

/**
 * Budgets read-model: the budget count drives Empty vs Content; the rows come from
 * [BudgetsViewModel.categorySpend].
 */
data class BudgetsUiState(
    /** Number of budgets set this month — zero means the Empty state. */
    val budgetCount: Int,
)
