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
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kpt.core.base.store.screen.ScreenDataStream
import kpt.core.base.store.screen.ScreenState
import kpt.core.base.ui.viewmodel.BaseViewModel
import kpt.core.data.ledger.TransactionRepository
import kpt.core.data.money.AccountRepository
import kpt.core.model.ledger.Transaction
import kpt.core.model.money.Account

/**
 * ViewModel for `TransactionDetailScreen` — the SINGLE-KEY DETAIL read shape plus delete.
 *
 * [transaction] is the repository's per-transaction stream (exists → Content; deleted → Empty); the
 * screen renders it via `ScreenContent(stream = transaction)`. [accountNames] resolves the linked
 * account's display name from the F1 [AccountRepository] (a SEPARATE read — the account list, not a
 * second read of the transaction). Delete flows through [handleAction]; the repository reverts the
 * linked account's balance (the cross-feature seam). [transactionId] is injected via Koin
 * `parametersOf(transactionId)`, so each navigation creates a fresh VM scoped to the route argument.
 */
class TransactionDetailViewModel(
    private val transactionRepository: TransactionRepository,
    accountRepository: AccountRepository,
    private val transactionId: String,
) : BaseViewModel<Unit, Nothing, TransactionDetailAction>(Unit) {

    /** Continuous reactive stream of the transaction — the screen's read side (`ScreenContent`). */
    val transaction: ScreenDataStream<Transaction> =
        transactionRepository.transactionDetail(transactionId, viewModelScope)

    /** Account id → display name, for resolving the linked account on the detail screen. */
    val accountNames: StateFlow<Map<String, String>> = accountRepository.accountsStream(viewModelScope).state
        .map { state -> (state as? ScreenState.Content<List<Account>>)?.data.orEmpty().associate { it.id to it.name } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyMap())

    override fun handleAction(action: TransactionDetailAction) {
        when (action) {
            TransactionDetailAction.Delete -> viewModelScope.launch { transactionRepository.delete(transactionId) }
        }
    }

    /** Convenience: delete this transaction (called from the screen's delete dialog). */
    fun onDelete() {
        trySendAction(TransactionDetailAction.Delete)
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}

/** Action sealed-hierarchy for the transaction-detail MVI loop. */
sealed interface TransactionDetailAction {
    /** User confirmed deletion of the currently-viewed transaction. */
    data object Delete : TransactionDetailAction
}
