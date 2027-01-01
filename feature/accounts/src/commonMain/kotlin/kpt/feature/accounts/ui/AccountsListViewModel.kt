/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.accounts.ui

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kpt.core.base.store.screen.ScreenDataStream
import kpt.core.base.store.screen.mapContent
import kpt.core.base.ui.viewmodel.BaseViewModel
import kpt.core.data.money.AccountRepository
import kpt.core.model.money.Account

/**
 * Read-side ViewModel for `AccountsListScreen` — the LOCAL-LIST read shape.
 *
 * The net-worth header figures are DERIVED from the repository's offline-local
 * [AccountRepository.accountsStream] with the stream-preserving [mapContent]: net worth, total
 * assets and total liabilities all fold from the SAME list this stream carries, so there is one read
 * path and the hero can never disagree with the rows rendered below it (the S5-2 split-read is
 * avoided — no second DAO aggregate query over identical rows). The screen hands [accounts] to
 * `ScreenContent(stream = …)`, which owns Loading / Empty / Error / NoNetwork and retry. `S = Unit`
 * — the stream owns the state; nothing is re-wrapped. The list is read-only: row taps navigate (the
 * Screen's concern), and account mutation lives on the detail and add/edit screens.
 */
class AccountsListViewModel(
    private val repository: AccountRepository,
) : BaseViewModel<Unit, Nothing, Nothing>(Unit) {

    /** The accounts plus the derived net-worth header, as ONE stream the screen renders directly. */
    val accounts: ScreenDataStream<AccountsListUiState> =
        repository.accountsStream(viewModelScope).mapContent { accounts, _ ->
            AccountsListUiState(
                accounts = accounts,
                netWorth = accounts.sumOf { it.netWorthContribution },
                totalAssets = accounts.filterNot { it.isLiability }.sumOf { it.currentBalance },
                totalLiabilities = accounts.filter { it.isLiability }.sumOf { it.currentBalance },
            )
        }

    /**
     * The net-worth trend series (oldest first), folded from every account's balance snapshots —
     * DIFFERENT data from the account list, so it is a second flow, not a split-read of the same
     * rows. Drives the sparkline in the hero.
     */
    val netWorthTrend: StateFlow<List<Double>> = repository.netWorthTrend()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    override fun handleAction(action: Nothing) = Unit

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}

/**
 * Aggregated read-model for the accounts list: the user's accounts plus the net-worth header
 * figures (assets minus liabilities) rendered in the hero at the top of the screen.
 */
data class AccountsListUiState(
    /** The accounts, grouped-by-kind order from the DAO. */
    val accounts: List<Account>,
    /** Net worth: assets minus liabilities. */
    val netWorth: Double,
    /** Sum of asset balances. */
    val totalAssets: Double,
    /** Sum of liability balances (shown as a positive figure in the hero). */
    val totalLiabilities: Double,
)
