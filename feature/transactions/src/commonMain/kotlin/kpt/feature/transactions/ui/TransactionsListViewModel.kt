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
import kpt.core.data.ledger.TransactionRepository
import kpt.core.model.ledger.MonthSummary
import kpt.core.model.ledger.Transaction
import kpt.core.model.ledger.currentYearMonth

/**
 * Read-side ViewModel for `TransactionsListScreen` — the MONTH-SCOPED LOCAL-LIST read shape.
 *
 * Both reads are scoped to [yearMonth] (the current month): [transactions] is the offline-local
 * [TransactionRepository.transactionsForMonth] stream the screen renders via `ScreenContent`, and
 * [monthSummary] is the SEPARATE reactive income/expense/net fold (different shape, not a split-read
 * of the same rows). The [filter] (all / income / expense) is pure UI state — the screen narrows the
 * rendered rows by it without re-querying. `S = Unit` — the stream owns Loading / Empty / Error.
 */
class TransactionsListViewModel(
    private val transactionRepository: TransactionRepository,
) : BaseViewModel<Unit, Nothing, Nothing>(Unit) {

    /** The month this screen shows (the device's current `YYYY-MM`). */
    val yearMonth: String = currentYearMonth()

    /** The month's transactions (newest first), as the stream the screen renders directly. */
    val transactions: ScreenDataStream<TransactionsListUiState> =
        transactionRepository.transactionsForMonth(yearMonth, viewModelScope).mapContent { txns, _ ->
            TransactionsListUiState(transactions = txns)
        }

    /** Income / expense / net for the month — the hero header (a separate reactive fold). */
    val monthSummary: StateFlow<MonthSummary> = transactionRepository.monthSummary(yearMonth)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), MonthSummary(0.0, 0.0))

    /** The in-state ledger filter (all / income / expense). Pure UI state — no re-query. */
    var filter by mutableStateOf(TransactionFilter.ALL)
        private set

    /** Narrow the rendered list to all, income-only or expense-only. */
    fun onFilterChange(value: TransactionFilter) {
        filter = value
    }

    override fun handleAction(action: Nothing) = Unit

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}

/** The transactions-list read-model: the month's transactions (the screen applies the day grouping). */
data class TransactionsListUiState(
    /** The month's transactions, newest first. */
    val transactions: List<Transaction>,
)

/** The in-state list filter. */
enum class TransactionFilter {
    /** Show every transaction. */
    ALL,

    /** Show income only. */
    INCOME,

    /** Show expense only. */
    EXPENSE,
}
