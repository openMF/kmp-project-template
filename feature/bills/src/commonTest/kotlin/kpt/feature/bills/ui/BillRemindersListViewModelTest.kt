/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.bills.ui

import app.cash.turbine.test
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kpt.core.base.store.screen.ScreenState
import kpt.core.data.banking.BillReminderRepository
import kpt.core.model.banking.BillReminder
import kpt.feature.bills.testing.FakeBillReminderRepository
import kpt.feature.bills.testing.FakeBillReminderScheduler
import kpt.feature.bills.testing.bill
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Pins [BillRemindersListViewModel] behaviour:
 *  - Empty repo → `ScreenState.Empty`.
 *  - Non-empty repo → `ScreenState.Content` with `all` / `upcoming` / `totalUpcomingAmount`
 *    populated.
 *  - `onDelete` deletes + cancels the OS notification.
 *  - `onToggleEnabled` flips the row + cancels OS notification only when transitioning
 *    `enabled = true → false`.
 *  - `onMarkPaid` updates `updatedAtMs` and cancels the pending notification.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class BillRemindersListViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setMainDispatcher() {
        kotlinx.coroutines.Dispatchers.setMain(dispatcher)
    }

    @AfterTest
    fun resetMainDispatcher() {
        kotlinx.coroutines.Dispatchers.resetMain()
    }

    @Test
    fun emptyRepositoryProducesEmptyScreenState() = runTest {
        val viewModel = BillRemindersListViewModel(
            repository = FakeBillReminderRepository(),
            scheduler = FakeBillReminderScheduler(),
        )
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals(ScreenState.Empty, viewModel.reminders.state.first { it !is ScreenState.Loading })
    }

    @Test
    fun nonEmptyRepositoryProducesContentWithSums() = runTest {
        val repo = FakeBillReminderRepository().apply {
            upsert(bill(id = "a", amount = 100.0, dueDay = 5))
            upsert(bill(id = "b", amount = 50.0, dueDay = 10))
        }
        val viewModel = BillRemindersListViewModel(
            repository = repo,
            scheduler = FakeBillReminderScheduler(),
        )
        dispatcher.scheduler.advanceUntilIdle()
        val state = viewModel.reminders.state.first { it is ScreenState.Content<*> }
        val content = state as ScreenState.Content<BillRemindersUiState>
        assertEquals(2, content.data.all.size)
        // Sum is whatever the fake's "upcoming amount" returns; the fake aggregates ALL rows
        // for simplicity.
        assertEquals(150.0, content.data.totalUpcomingAmount)
    }

    @Test
    fun onDeleteRemovesBillAndCancelsNotification() = runTest {
        val repo = FakeBillReminderRepository().apply {
            upsert(bill(id = "b1"))
        }
        val scheduler = FakeBillReminderScheduler()
        val viewModel = BillRemindersListViewModel(repo, scheduler)

        viewModel.onDelete("b1")
        // Allow the action channel to drain (UnconfinedTestDispatcher runs eagerly, but
        // the coroutine launched in handleAction needs one round-trip).
        dispatcher.scheduler.advanceUntilIdle()

        assertTrue(repo.observeAll().first().isEmpty())
        assertTrue(scheduler.cancelledIds.contains("b1"))
    }

    @Test
    fun onToggleEnabledFlipsRowAndCancelsWhenDisabling() = runTest {
        val repo = FakeBillReminderRepository().apply {
            upsert(bill(id = "b1", enabled = true))
        }
        val scheduler = FakeBillReminderScheduler()
        val viewModel = BillRemindersListViewModel(repo, scheduler)

        viewModel.onToggleEnabled("b1")
        dispatcher.scheduler.advanceUntilIdle()

        val flipped = repo.observeAll().first().single()
        assertFalse(flipped.enabled)
        assertTrue(scheduler.cancelledIds.contains("b1"))
    }

    @Test
    fun onMarkPaidBumpsUpdatedAtAndCancelsNotification() = runTest {
        val repo = FakeBillReminderRepository().apply {
            upsert(bill(id = "b1", updatedAtMs = 1L))
        }
        val scheduler = FakeBillReminderScheduler()
        val viewModel = BillRemindersListViewModel(repo, scheduler)

        viewModel.onMarkPaid("b1")
        dispatcher.scheduler.advanceUntilIdle()

        val after = repo.observeAll().first().single()
        assertTrue(after.updatedAtMs > 1L)
        assertTrue(scheduler.cancelledIds.contains("b1"))
    }

    @Test
    fun selectionIsUiStateNotStreamState() = runTest {
        val repo = FakeBillReminderRepository().apply {
            upsert(bill(id = "a"))
            upsert(bill(id = "b"))
        }
        val viewModel = BillRemindersListViewModel(repo, FakeBillReminderScheduler())

        viewModel.onEnterSelection(preselect = "a")
        viewModel.onToggleSelected("b")
        viewModel.onToggleSelected("a")
        dispatcher.scheduler.advanceUntilIdle()

        val ui = viewModel.stateFlow.value
        assertTrue(ui.selecting)
        assertEquals(setOf("b"), ui.selectedIds)

        viewModel.onExitSelection()
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals(BillRemindersListUiState(), viewModel.stateFlow.value)
    }

    @Test
    fun markSelectedPaidRunsOneIndependentBatchAndEmitsBatchPaid() = runTest {
        val repo = FakeBillReminderRepository().apply {
            upsert(bill(id = "a", updatedAtMs = 1L))
            upsert(bill(id = "b", updatedAtMs = 1L))
            upsert(bill(id = "c", updatedAtMs = 1L))
        }
        val scheduler = FakeBillReminderScheduler()
        val viewModel = BillRemindersListViewModel(repo, scheduler)

        viewModel.eventFlow.test {
            viewModel.onEnterSelection()
            viewModel.onToggleSelected("a")
            viewModel.onToggleSelected("b")
            viewModel.onMarkSelectedPaid()
            dispatcher.scheduler.advanceUntilIdle()

            assertEquals(BillRemindersEvent.BatchPaid(succeeded = 2, failed = 0), awaitItem())
            expectNoEvents()
            cancelAndIgnoreRemainingEvents()
        }

        val rows = repo.observeAll().first().associateBy { it.id }
        assertTrue(rows.getValue("a").updatedAtMs > 1L)
        assertTrue(rows.getValue("b").updatedAtMs > 1L)
        assertEquals(1L, rows.getValue("c").updatedAtMs)
        assertEquals(setOf("a", "b"), scheduler.cancelledIds.toSet())
        assertEquals(BillRemindersListUiState(), viewModel.stateFlow.value)
    }

    @Test
    fun markSelectedPaidIndependentModeContinuesPastAFailure() = runTest {
        val inner = FakeBillReminderRepository().apply {
            upsert(bill(id = "a", updatedAtMs = 1L))
            upsert(bill(id = "b", updatedAtMs = 1L))
            upsert(bill(id = "c", updatedAtMs = 1L))
        }
        val repo = FailingUpsertRepository(inner, failFor = setOf("b"))
        val scheduler = FakeBillReminderScheduler()
        val viewModel = BillRemindersListViewModel(repo, scheduler)

        viewModel.eventFlow.test {
            viewModel.onEnterSelection()
            listOf("a", "b", "c").forEach(viewModel::onToggleSelected)
            viewModel.onMarkSelectedPaid()
            dispatcher.scheduler.advanceUntilIdle()

            assertEquals(BillRemindersEvent.BatchPaid(succeeded = 2, failed = 1), awaitItem())
            expectNoEvents()
            cancelAndIgnoreRemainingEvents()
        }

        val rows = inner.observeAll().first().associateBy { it.id }
        assertTrue(rows.getValue("a").updatedAtMs > 1L)
        assertEquals(1L, rows.getValue("b").updatedAtMs)
        assertTrue(rows.getValue("c").updatedAtMs > 1L)
        assertFalse(viewModel.stateFlow.value.selecting)
    }
}

/**
 * Delegates to [inner] but throws on `upsert` for the ids in [failFor] — the per-item failure the
 * Independent batch mode must survive.
 */
private class FailingUpsertRepository(
    private val inner: FakeBillReminderRepository,
    private val failFor: Set<String>,
) : BillReminderRepository by inner {
    override suspend fun upsert(bill: BillReminder) {
        if (bill.id in failFor) error("disk full for ${bill.id}")
        inner.upsert(bill)
    }
}
