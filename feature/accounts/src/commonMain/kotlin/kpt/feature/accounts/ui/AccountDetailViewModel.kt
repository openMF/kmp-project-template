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

package kpt.feature.accounts.ui

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kpt.core.base.store.screen.ScreenDataStream
import kpt.core.base.store.submit.SubmitHandler
import kpt.core.base.store.submit.submitHandler
import kpt.core.base.ui.viewmodel.BaseViewModel
import kpt.core.data.money.AccountRepository
import kpt.core.model.money.Account
import kpt.core.model.money.BalanceSnapshot
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

/**
 * ViewModel for `AccountDetailScreen` — the SINGLE-KEY DETAIL read shape, plus the balance-update
 * mutation and delete.
 *
 * [account] is the repository's per-account stream (account exists → Content; deleted → Empty); the
 * screen renders it via `ScreenContent(stream = account)`. [snapshots] is a SEPARATE flow (the
 * account's balance history — different data, not a second read of the account) folded into a
 * `StateFlow` for the sparkline + history list. [recordBalanceSubmit] is the write side for "update
 * balance" (a `SubmitHandler` whose state the dialog surfaces). Delete flows through [handleAction].
 * The [accountId] is injected via Koin `parametersOf(accountId)` so each navigation creates a fresh
 * VM scoped to the route argument.
 */
class AccountDetailViewModel(
    private val repository: AccountRepository,
    private val accountId: String,
) : BaseViewModel<Unit, Nothing, AccountDetailAction>(Unit) {

    /** Continuous reactive stream of the account — the screen's read side (`ScreenContent`). */
    val account: ScreenDataStream<Account> = repository.accountDetailStream(accountId, viewModelScope)

    /** The account's balance snapshots, newest first — the detail trend sparkline + history list. */
    val snapshots: StateFlow<List<BalanceSnapshot>> = repository.accountSnapshots(accountId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    /**
     * Write side for "update balance": its `state` is the `SubmitState` (Idle / Submitting /
     * Submitted / Failed) the update-balance dialog surfaces. The persistence appends a snapshot and
     * updates the account's current balance (local Room commit, purely offline).
     */
    val recordBalanceSubmit: SubmitHandler<Unit> = viewModelScope.submitHandler()

    /** Record a new balance for this account (appends a snapshot + updates current balance). */
    fun recordBalance(amount: Double) {
        recordBalanceSubmit.submit {
            repository.recordBalance(accountId, amount, Clock.System.now().toEpochMilliseconds())
        }
    }

    /** Dismiss any terminal mutation state (Submitted / Failed) → resets to Idle. */
    fun dismissRecordResult() {
        recordBalanceSubmit.reset()
    }

    override fun handleAction(action: AccountDetailAction) {
        when (action) {
            AccountDetailAction.Delete -> viewModelScope.launch { repository.delete(accountId) }
        }
    }

    /** Convenience: delete this account (called from the screen's delete dialog). */
    fun onDelete() {
        trySendAction(AccountDetailAction.Delete)
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}

/** Action sealed-hierarchy for the account-detail MVI loop. */
sealed interface AccountDetailAction {
    /** User confirmed deletion of the currently-viewed account. */
    data object Delete : AccountDetailAction
}
