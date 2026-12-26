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

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kpt.core.base.store.screen.ScreenDataStream
import kpt.core.base.store.screen.ScreenState
import kpt.core.base.store.screen.combineContent
import kpt.core.base.store.submit.BatchSubmitHandler
import kpt.core.base.store.submit.BatchSubmitMode
import kpt.core.base.ui.viewmodel.BaseViewModel
import kpt.core.data.banking.BillReminderRepository
import kpt.core.model.banking.BillReminder
import kpt.feature.bills.notification.BillNotificationGateway
import kotlin.time.Clock

/**
 * Read-side ViewModel for the Bill Reminders dashboard.
 *
 * Composes three reactive sources into one [BillRemindersUiState] via [combine]:
 *  - `observeAll()` — every reminder ordered by due-day,
 *  - `observeUpcoming(7)` — reminders due in the next week (drives the "Upcoming" tile),
 *  - `observeTotalUpcomingAmount(30)` — sum of amounts due in the next 30 days.
 *
 * Side-actions ([BillRemindersAction.MarkPaid], [BillRemindersAction.Delete],
 * [BillRemindersAction.ToggleEnabled]) hit the repository directly — the read-side state
 * re-emits as soon as Room propagates the change. Notifications are re-scheduled on
 * `MarkPaid` and cancelled on `Delete` so the OS state mirrors the user's intent.
 *
 * **Multi-select (the `batch-submit` capability showcase).** [BillRemindersAction.EnterSelection]
 * flips the SCREEN into its `selecting` state — selection is UI state ([BillRemindersListUiState],
 * exposed through [stateFlow]), never part of the data stream, which keeps `reminders` a pure
 * read. [BillRemindersAction.MarkSelectedPaid] runs ONE [BatchSubmitHandler] in
 * [BatchSubmitMode.Independent] over the selection: each bill is bumped and its reminder
 * cancelled, a failing bill does not stop the others, and the aggregate lands as a single
 * [BillRemindersEvent.BatchPaid] the screen turns into a toast. The ViewModel never formats the
 * message itself — Compose resources need platform resources an Android host test does not have.
 */
class BillRemindersListViewModel(
    private val repository: BillReminderRepository,
    private val scheduler: BillNotificationGateway,
    private val clock: Clock = Clock.System,
) : BaseViewModel<BillRemindersListUiState, BillRemindersEvent, BillRemindersAction>(BillRemindersListUiState()) {

    private val upcomingTiles = combine(
        repository.observeUpcoming(UPCOMING_WINDOW_DAYS),
        repository.observeTotalUpcomingAmount(TOTAL_WINDOW_DAYS),
    ) { upcoming, total -> upcoming to total }

    /**
     * The reminders plus the header totals, as ONE stream. `Empty` when zero bills exist (the Store
     * decides); `Content` otherwise, with the per-tile splits inside [BillRemindersUiState]. Grouped
     * in the stream rather than in the composable, so the grouping is testable without composition.
     * The screen hands it to `ScreenContent(stream = …)` — retry is the stream's own.
     */
    val reminders: ScreenDataStream<BillRemindersUiState> = repository.billRemindersStream(viewModelScope)
        .combineContent(upcomingTiles) { all, (upcoming, total), _ ->
            BillRemindersUiState(all = all, upcoming = upcoming, totalUpcomingAmount = total)
        }

    /** One handler for the whole screen — a batch is a sequence of independent per-bill writes. */
    private val batchSubmit = BatchSubmitHandler<String>(mode = BatchSubmitMode.Independent)

    override fun handleAction(action: BillRemindersAction) {
        when (action) {
            is BillRemindersAction.MarkPaid -> viewModelScope.launch { markPaid(action.billId) }
            is BillRemindersAction.Delete -> viewModelScope.launch { delete(action.billId) }
            is BillRemindersAction.ToggleEnabled -> viewModelScope.launch { toggle(action.billId) }
            is BillRemindersAction.EnterSelection -> updateState {
                copy(selecting = true, selectedIds = setOfNotNull(action.preselect))
            }
            is BillRemindersAction.ToggleSelected -> updateState {
                val id = action.billId
                copy(selectedIds = if (id in selectedIds) selectedIds - id else selectedIds + id)
            }
            BillRemindersAction.ExitSelection -> updateState { BillRemindersListUiState() }
            BillRemindersAction.MarkSelectedPaid -> viewModelScope.launch { markSelectedPaid() }
        }
    }

    /** Convenience emitter so the screen calls `onMarkPaid(id)` instead of `trySendAction`. */
    fun onMarkPaid(billId: String) {
        trySendAction(BillRemindersAction.MarkPaid(billId))
    }

    /** Convenience emitter — see [onMarkPaid]. */
    fun onDelete(billId: String) {
        trySendAction(BillRemindersAction.Delete(billId))
    }

    /** Convenience emitter — see [onMarkPaid]. */
    fun onToggleEnabled(billId: String) {
        trySendAction(BillRemindersAction.ToggleEnabled(billId))
    }

    /** Enter multi-select mode, optionally with one bill already ticked (row long-press). */
    fun onEnterSelection(preselect: String? = null) {
        trySendAction(BillRemindersAction.EnterSelection(preselect))
    }

    /** Tick or untick one bill while selecting. */
    fun onToggleSelected(billId: String) {
        trySendAction(BillRemindersAction.ToggleSelected(billId))
    }

    /** Leave multi-select mode without writing anything. */
    fun onExitSelection() {
        trySendAction(BillRemindersAction.ExitSelection)
    }

    /** Mark every selected bill paid in one batch. */
    fun onMarkSelectedPaid() {
        trySendAction(BillRemindersAction.MarkSelectedPaid)
    }

    /**
     * One-shot read of ONE reminder THROUGH the store — the read half of a read-modify-write.
     * Was `repository.getById(...)`, which went straight to the DAO and bypassed the store read
     * path while the paired `upsert` went through the write store (the S5-2 split-read defect).
     */
    private suspend fun loadOne(billId: String): BillReminder? =
        (
            repository.billReminderDetailStream(billId, viewModelScope).state
                .firstOrNull { it is ScreenState.Content<BillReminder> || it is ScreenState.Empty }
                as? ScreenState.Content<BillReminder>
            )?.data

    /**
     * Marks a bill paid. For recurring bills this is a domain no-op in the row itself
     * (the next-due-date is derived from `dueDay` + today, not stored), but we bump
     * `updatedAtMs` so the row sorts to the top of "recently touched" surfaces and the
     * notification scheduler re-registers a fresh request — pinning the contract even
     * before per-row "lastPaidAtMs" lands.
     */
    private suspend fun markPaid(billId: String) {
        val existing = loadOne(billId) ?: return
        repository.upsert(existing.copy(updatedAtMs = clock.now().toEpochMilliseconds()))
        // Re-scheduling is the responsibility of [EditBillReminderViewModel] on the
        // happy path; here we just cancel-and-let-the-next-edit-or-app-launch reschedule.
        scheduler.cancel(billId)
    }

    /**
     * The batch: every selected bill through the same per-bill write as [markPaid], under ONE
     * [BatchSubmitHandler]. Independent mode — a bill that fails to persist is recorded in the
     * result and the rest still run. The outcome is one event; the selection is cleared whatever
     * the outcome, because the user's intent ("these are paid") has been acted on.
     */
    private suspend fun markSelectedPaid() {
        val ids = state.selectedIds.toList()
        if (ids.isEmpty() || state.batchInFlight) return
        updateState { copy(batchInFlight = true) }
        val result = batchSubmit.submitBatch(ids) { _, billId, _ ->
            val existing = loadOne(billId) ?: error("bill $billId no longer exists")
            repository.upsert(existing.copy(updatedAtMs = clock.now().toEpochMilliseconds()))
            scheduler.cancel(billId)
        }
        updateState { BillRemindersListUiState() }
        sendEvent(BillRemindersEvent.BatchPaid(succeeded = result.succeeded, failed = result.failed))
    }

    private suspend fun delete(billId: String) {
        repository.delete(billId)
        scheduler.cancel(billId)
    }

    private suspend fun toggle(billId: String) {
        val existing = loadOne(billId) ?: return
        val flipped = existing.copy(
            enabled = !existing.enabled,
            updatedAtMs = clock.now().toEpochMilliseconds(),
        )
        repository.upsert(flipped)
        if (!flipped.enabled) {
            scheduler.cancel(billId)
        }
    }

    private companion object {
        const val UPCOMING_WINDOW_DAYS = 7
        const val TOTAL_WINDOW_DAYS = 30
    }
}

/**
 * Combined dashboard state — surfaced as the `data` slot of a single [ScreenState.Content].
 *
 * @property all Every bill reminder in due-day order.
 * @property upcoming Reminders due in the next [BillRemindersListViewModel.UPCOMING_WINDOW_DAYS] days.
 * @property totalUpcomingAmount Sum of [BillReminder.amount] for reminders due in the next
 *   [BillRemindersListViewModel.TOTAL_WINDOW_DAYS] days. Drives the summary tile.
 */
data class BillRemindersUiState(
    val all: List<BillReminder>,
    val upcoming: List<BillReminder>,
    val totalUpcomingAmount: Double,
)

/**
 * The screen's own UI state — multi-select, kept apart from the data stream.
 *
 * @property selecting `true` renders the `selecting` state: checkboxes on every row, no FAB, the
 *   bottom action bar.
 * @property selectedIds The ticked bills.
 * @property batchInFlight `true` while [BillRemindersAction.MarkSelectedPaid] runs — disables the
 *   action and shows progress.
 */
data class BillRemindersListUiState(
    val selecting: Boolean = false,
    val selectedIds: Set<String> = emptySet(),
    val batchInFlight: Boolean = false,
)

/** One-shot events the screen turns into user-visible feedback. */
sealed interface BillRemindersEvent {
    /**
     * A batch mark-paid finished.
     *
     * @property succeeded bills written and un-scheduled.
     * @property failed bills whose write threw (Independent mode kept going past them).
     */
    data class BatchPaid(val succeeded: Int, val failed: Int) : BillRemindersEvent
}

/** One-shot actions accepted by [BillRemindersListViewModel]. */
sealed interface BillRemindersAction {
    /**
     * Bump `updatedAtMs` + cancel the pending notification — the user has just paid this bill.
     *
     * @property billId which bill was paid.
     */
    data class MarkPaid(val billId: String) : BillRemindersAction

    /**
     * Permanently delete the reminder + cancel any pending notification.
     *
     * @property billId which bill to delete.
     */
    data class Delete(val billId: String) : BillRemindersAction

    /**
     * Flip the `enabled` flag — disabling cancels the pending notification but keeps the row.
     *
     * @property billId which bill to enable or disable.
     */
    data class ToggleEnabled(val billId: String) : BillRemindersAction

    /**
     * Enter multi-select mode.
     *
     * @property preselect a bill to tick immediately (a long-pressed row), or null.
     */
    data class EnterSelection(val preselect: String? = null) : BillRemindersAction

    /**
     * Tick or untick one bill while selecting.
     *
     * @property billId the bill whose selection flips.
     */
    data class ToggleSelected(val billId: String) : BillRemindersAction

    /** Leave multi-select mode; nothing is written. */
    data object ExitSelection : BillRemindersAction

    /** Mark every selected bill paid in one [BatchSubmitHandler] batch. */
    data object MarkSelectedPaid : BillRemindersAction
}
