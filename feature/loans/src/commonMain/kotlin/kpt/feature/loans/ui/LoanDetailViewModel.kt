/*
 * Copyright 2025 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.loans.ui

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kpt.core.base.store.screen.ScreenDataStream
import kpt.core.base.store.screen.ScreenState
import kpt.core.base.store.screen.loadOnce
import kpt.core.base.store.screen.onFirstContent
import kpt.core.base.store.submit.SubmitHandler
import kpt.core.base.store.submit.submitHandler
import kpt.core.base.ui.viewmodel.BaseViewModel
import kpt.core.data.banking.LoanRepository
import kpt.core.firebase.loans.LoansAnalyticsTracker
import kpt.core.model.banking.Loan

/**
 * ViewModel for [LoanDetailScreen] — the SINGLE-KEY DETAIL read shape, plus its two edit-side
 * companions.
 *
 * The repository's per-loan stream decides the state (loan exists → Content; never saved or deleted
 * → Empty); this class only EXPOSES it. `S = Unit` — nothing is re-wrapped in a `StateFlow`.
 * The [loanId] is injected via Koin `parametersOf(loanId)` (see `LoansModule`) so each navigation
 * event creates a fresh VM scoped to the route argument.
 *
 * **Archetype showcases (do not remove):**
 *
 * [loanOnce] demonstrates the **load-once** pattern: the stream stops after the first Content so
 * in-progress user edits are never overwritten by background refreshes from Room's reactive query.
 * Use it for any edit-capable detail screen backed by a reactive local store.
 *
 * [editSubmit] + [loanOnce] demonstrate the **read + mutation** screen: the screen hands both to
 * `MutationScreenContent(stream = loanOnce, submitState = editSubmit.state)`, which renders
 * Loading / Content / Error on the read side and Idle / Submitting / Submitted / Failed on the
 * write side from one wrapper. [submitEdit] is the screen-facing API to trigger a save.
 *
 * Analytics: `detail viewed` is tapped onto [loan] with `onFirstContent` (the loan's kind only — never
 * its id or figures, see [LoansAnalyticsTracker]); `deleted` fires from [handleAction].
 */
class LoanDetailViewModel(
    private val repository: LoanRepository,
    private val tracker: LoansAnalyticsTracker,
    private val loanId: String,
) : BaseViewModel<Unit, Nothing, LoanDetailAction>(Unit) {

    /**
     * Continuous reactive stream — emits every time the loan row changes in Room. The screen's
     * read-only detail view renders it via `ScreenContent(stream = loan)`; retry is the stream's.
     * `detail viewed` is tapped onto it with [onFirstContent] — it fires when the screen's own
     * collector first sees Content, never from an `init` side-collector.
     */
    val loan: ScreenDataStream<Loan> = repository.loanDetailStream(loanId, viewModelScope)
        .onFirstContent { tracker.trackDetailViewed(kind = it.kind.name) }

    /**
     * **Archetype: load-once** — [loan] terminated on its first Content. Loading and Empty keep
     * flowing (retry surfaces stay visible), but once Content lands the collector stops, so a
     * concurrent write elsewhere in the app or the offline syncer cannot overwrite an edit in
     * progress. Same semantics as `Store.asLoadOnceStream`, applied to the stream we already have.
     */
    val loanOnce: ScreenDataStream<Loan> = loan.loadOnce()

    /**
     * **Archetype: read + mutation** — the write side the edit screen pairs with [loanOnce]. Its
     * `state` is the `SubmitState` (Idle / Submitting / Submitted / Failed) that
     * `MutationScreenContent` renders beside the read state.
     */
    val editSubmit: SubmitHandler<Loan> = viewModelScope.submitHandler()

    /**
     * Submit an edit of the current loan. Transitions [editSubmit]'s state through
     * Submitting → Submitted on success, or Submitting → Failed on error.
     *
     * The actual persistence is a local Room upsert (purely offline — no network call).
     * Forks swapping in a remote API call replace the `repository.upsert(loan)` block.
     */
    fun submitEdit(loan: Loan) {
        editSubmit.submit {
            repository.upsert(loan)
            loan
        }
    }

    /** Dismiss any terminal mutation state (Submitted / Failed) → resets to Idle. */
    fun dismissEditResult() {
        editSubmit.reset()
    }

    override fun handleAction(action: LoanDetailAction) {
        when (action) {
            LoanDetailAction.Delete -> viewModelScope.launch {
                // The kind for the event comes THROUGH the store (first settled value of the stream
                // we already expose), never a raw DAO read beside it — same read path as the screen.
                val settled = loan.state.firstOrNull { it !is ScreenState.Loading }
                repository.delete(loanId)
                (settled as? ScreenState.Content<Loan>)?.data?.kind?.name?.let { tracker.trackDeleted(kind = it) }
            }
        }
    }

    /** Convenience: delete this loan (called from the screen's action button / dialog). */
    fun onDelete() {
        trySendAction(LoanDetailAction.Delete)
    }
}

/** Action sealed-hierarchy for the loan-detail MVI loop. */
sealed interface LoanDetailAction {
    /** User confirmed deletion of the currently-viewed loan. */
    data object Delete : LoanDetailAction
}
