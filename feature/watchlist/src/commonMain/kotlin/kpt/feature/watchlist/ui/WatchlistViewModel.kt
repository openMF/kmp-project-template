/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.watchlist.ui

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kpt.core.base.store.combine.CombinedState
import kpt.core.base.store.combine.ScreenWithMutationStream
import kpt.core.base.store.infra.StoreFactory
import kpt.core.base.store.submit.SubmitState
import kpt.core.base.store.submit.submitHandler
import kpt.core.base.ui.viewmodel.BaseViewModel
import kpt.core.data.watchlist.WatchlistRepository
import kpt.core.model.watchlist.WatchlistItem

/**
 * Watchlist ViewModel — the canonical `read_local_list` demo AND the **mutation-stream showcase**.
 *
 * The repository's offline-local [WatchlistRepository.watchlistStream] is the read half; the inline
 * remove is the write half; [StoreFactory.createScreenWithMutation] fuses them into ONE
 * [CombinedState] so the screen renders the list and the in-flight removal from a single value —
 * no `submitState` flow beside the list, no ad-hoc "isRemoving" boolean. A removal that fails leaves
 * the list exactly as Room last emitted it and surfaces as [SubmitState.Failed] in the same value;
 * a removal that lands is simply gone from the read half when Room re-emits — a list needs no
 * "Saved" moment, and the handler accepts the next tap from Submitted (it only drops a submit while
 * one is Submitting). The stream is consumed exactly once: exposed, never re-wrapped or side-collected.
 */
class WatchlistViewModel(
    private val repository: WatchlistRepository,
) : BaseViewModel<Unit, Nothing, WatchlistAction>(Unit) {

    private val stream: ScreenWithMutationStream<List<WatchlistItem>, String> =
        StoreFactory.createScreenWithMutation(
            readStream = repository.watchlistStream(viewModelScope),
            submitHandler = viewModelScope.submitHandler(),
            submitBlock = { coinId ->
                repository.remove(coinId)
                coinId
            },
            scope = viewModelScope,
        )

    /** The list AND its in-flight removal — the one value the screen renders. */
    val combined: StateFlow<CombinedState<List<WatchlistItem>, String>> = stream.state

    private val requested = MutableStateFlow<String?>(null)

    /**
     * The coin whose removal was last asked for. With [combined]`.mutation` it is all the screen
     * needs: Submitting → that row's star shows progress; Failed → the banner names it and Retry
     * re-sends it. Not a derived flow on purpose — the stream is consumed once, not re-wrapped.
     */
    val lastRequestedCoinId: StateFlow<String?> = requested.asStateFlow()

    override fun handleAction(action: WatchlistAction) {
        when (action) {
            is WatchlistAction.Remove -> {
                requested.value = action.coinId
                stream.submit(action.coinId)
            }
            WatchlistAction.RetryRemove -> requested.value?.let(stream::submit)
            WatchlistAction.DismissRemoveError -> stream.cancelPendingSubmit()
        }
    }

    /** Convenience emitter so the screen calls `onRemove(id)` instead of `trySendAction`. */
    fun onRemove(coinId: String) {
        trySendAction(WatchlistAction.Remove(coinId))
    }

    /** Re-send the failed removal through the same stream. */
    fun onRetryRemove() {
        trySendAction(WatchlistAction.RetryRemove)
    }

    /** Hide the failure banner; the list was never changed by the failed write. */
    fun onDismissRemoveError() {
        trySendAction(WatchlistAction.DismissRemoveError)
    }

    /** Re-run the read pipeline (the framework's Retry on an errored read). */
    fun onRefresh() {
        stream.refresh()
    }
}

/** One-shot actions accepted by [WatchlistViewModel]. */
sealed interface WatchlistAction {
    /**
     * Remove a coin from the watchlist. Idempotent — no-op if not present.
     *
     * @property coinId which coin to remove.
     */
    data class Remove(val coinId: String) : WatchlistAction

    /** Re-send the last requested removal after it failed. */
    data object RetryRemove : WatchlistAction

    /** Dismiss the failed-removal banner. */
    data object DismissRemoveError : WatchlistAction
}
