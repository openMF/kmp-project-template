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
import com.mobilebytelabs.kmptoolkit.toast.ToastDispatcher
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kpt.core.base.store.screen.ScreenDataStream
import kpt.core.base.store.screen.ScreenState
import kpt.core.base.store.screen.mapContent
import kpt.core.base.store.screen.onFirstContent
import kpt.core.base.ui.viewmodel.BaseViewModel
import kpt.core.data.banking.LoanRepository
import kpt.core.firebase.loans.LoansAnalyticsTracker
import kpt.core.model.banking.Loan
import kpt.feature.loans.generated.resources.Res
import kpt.feature.loans.generated.resources.screens_loans_list_deleted_toast
import org.jetbrains.compose.resources.getString

/**
 * Read-side ViewModel for [PersonalLoansListScreen] — the LOCAL-LIST read shape.
 *
 * Derives the header totals from the repository's offline-local [LoanRepository.loansStream] with
 * the stream-preserving [mapContent] and EXPOSES the stream: the screen hands [loans] to
 * `ScreenContent(stream = …)`, which owns Loading / Empty / Error / NoNetwork and is already wired
 * to `retry()`. `S = Unit` because the stream owns the state — nothing here is re-wrapped in a
 * `StateFlow`, and there is no `onRetry` to keep in step with the stream.
 *
 * Two cross-cutting capabilities are exercised here, deliberately in the ViewModel rather than
 * the screen, so they are testable without composition:
 * - **Analytics** — [LoansAnalyticsTracker.trackListViewed] once, when the screen's collector
 *   reaches the first Content ([onFirstContent] on the exposed stream — never an `init` collector),
 *   carrying the loan count (banding and PII decisions live in the tracker, not here).
 * - **Toast** — a delete confirms itself through the injected [ToastDispatcher]; the shell's
 *   `KptToastHost` renders whatever any ViewModel raises, so there is no screen-side wiring.
 */
class PersonalLoansListViewModel(
    private val repository: LoanRepository,
    private val tracker: LoansAnalyticsTracker,
    private val toast: ToastDispatcher,
) : BaseViewModel<Unit, Nothing, LoansListAction>(Unit) {

    // Portfolio totals are DERIVED from the store's own list — they were two extra
    // `loanDao.observeAll()` queries summing the SAME rows this stream already
    // carries, i.e. a second read path over identical data (the S5-2 split-read defect) and
    // three concurrent collectors on one table. Deriving here means one read, one source of
    // truth, and totals that can never disagree with the list rendered beside them.
    /**
     * The loans plus the header totals, as ONE stream — the screen renders it directly. The
     * `list viewed` analytics event is a TAP on the same stream ([onFirstContent]): it fires when the
     * screen's collector reaches the first Content, so no `init` side-collector starts the read early.
     */
    val loans: ScreenDataStream<LoansListUiState> = repository.loansStream(viewModelScope)
        .mapContent { loans, _ ->
            LoansListUiState(
                loans = loans,
                totalMonthlyEmi = loans.sumOf { it.monthlyPayment },
                totalPrincipalRemaining = loans.sumOf { it.principalRemaining },
            )
        }
        .onFirstContent { tracker.trackListViewed(loanCount = it.loans.size) }

    override fun handleAction(action: LoansListAction) {
        when (action) {
            is LoansListAction.DeleteLoan -> viewModelScope.launch {
                // The kind for the event is read THROUGH the store's detail stream (first settled
                // value), never a raw DAO lookup beside it — one read path, same as the screens.
                val settled = repository.loanDetailStream(action.id, viewModelScope).state
                    .firstOrNull { it !is ScreenState.Loading }
                repository.delete(action.id)
                (settled as? ScreenState.Content<Loan>)?.data?.kind?.name?.let { tracker.trackDeleted(kind = it) }
                toast.showToast(message = getString(Res.string.screens_loans_list_deleted_toast))
            }
        }
    }

    /** Convenience: delete a loan from the screen without dropping into the action channel. */
    fun onDeleteLoan(id: String) {
        trySendAction(LoansListAction.DeleteLoan(id))
    }
}

/**
 * Aggregated read-model for the loans list screen: the user-visible loans plus the consolidated
 * totals tile rendered at the top of the screen.
 */
data class LoansListUiState(
    /** The loans, ordered by next due-date. */
    val loans: List<Loan>,
    /** Sum of every loan's EMI — the summary header's headline figure. */
    val totalMonthlyEmi: Double,
    /** Sum of every outstanding balance. */
    val totalPrincipalRemaining: Double,
)

/** Action sealed-hierarchy for the loans-list MVI loop. */
sealed interface LoansListAction {
    /**
     * User confirmed deletion of [id] (typically via long-press / swipe-to-dismiss).
     *
     * @property id which loan to delete.
     */
    data class DeleteLoan(val id: String) : LoansListAction
}
