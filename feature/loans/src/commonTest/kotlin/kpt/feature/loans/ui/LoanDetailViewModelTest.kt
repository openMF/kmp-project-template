/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.loans.ui

import app.cash.turbine.test
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kpt.core.base.store.screen.ScreenState
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull

@OptIn(ExperimentalCoroutinesApi::class)
class LoanDetailViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun unknownLoanIdEmitsEmpty() = runTest {
        val repo = FakeLoanRepository()
        val vm = LoanDetailViewModel(repository = repo, tracker = recordingLoansTracker(), loanId = "missing")

        vm.loan.state.test {
            var item = awaitItem()
            while (item is ScreenState.Loading) item = awaitItem()
            assertEquals(ScreenState.Empty, item)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun knownLoanIdEmitsContentThenEmptyAfterDelete() = runTest {
        val repo = FakeLoanRepository()
        val loan = sampleLoan(id = "L1", name = "Mortgage")
        repo.upsert(loan)
        val vm = LoanDetailViewModel(repository = repo, tracker = recordingLoansTracker(), loanId = "L1")

        vm.loan.state.test {
            // Skip Loading.
            var item = awaitItem()
            while (item is ScreenState.Loading) item = awaitItem()
            val content = assertIs<ScreenState.Content<*>>(item)
            assertEquals(loan, content.data)

            vm.onDelete()
            dispatcher.scheduler.advanceUntilIdle()
            // After deletion, the stream emits Empty.
            assertEquals(ScreenState.Empty, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    /**
     * **Archetype showcase: load-once**
     *
     * [LoanDetailViewModel.loanOnce] must stop emitting after the first [ScreenState.Content] so
     * that background Room updates never overwrite in-progress user edits on the detail/edit
     * screen — and because it is a DERIVED stream, its `retry()` must still reach the source.
     *
     * Verifies: after Content arrives the stream completes (no further emissions), meaning
     * a subsequent Room write does NOT push a new state downstream.
     */
    @Test
    fun loadOnce_stream_is_used() = runTest {
        val repo = FakeLoanRepository()
        val loan = sampleLoan(id = "L2", name = "Car Loan")
        repo.upsert(loan)
        val vm = LoanDetailViewModel(repository = repo, tracker = recordingLoansTracker(), loanId = "L2")

        // The edit side is exposed beside it for MutationScreenContent(stream = loanOnce, submitState = …).
        assertNotNull(vm.editSubmit)

        vm.loanOnce.state.test {
            // Skip Loading emission.
            var item = awaitItem()
            while (item is ScreenState.Loading) item = awaitItem()

            // First Content lands — the stream captures the loan.
            val content = assertIs<ScreenState.Content<*>>(item)
            assertEquals(loan, content.data)

            // Now simulate a background Room update (e.g. a concurrent write).
            val updated = loan.copy(name = "Updated Car Loan")
            repo.upsert(updated)
            dispatcher.scheduler.advanceUntilIdle()

            // The stream must NOT emit the updated value — load-once semantics terminate the stream
            // after the first Content, so the only remaining event is completion and a later Room
            // write can never reach the screen.
            awaitComplete()
        }
    }
}
