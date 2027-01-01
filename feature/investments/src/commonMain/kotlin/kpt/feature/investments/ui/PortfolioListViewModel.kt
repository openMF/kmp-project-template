/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
@file:OptIn(ExperimentalCoroutinesApi::class)

package kpt.feature.investments.ui

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kpt.core.base.store.screen.ScreenDataStream
import kpt.core.base.store.screen.ScreenState
import kpt.core.base.store.screen.mapContent
import kpt.core.base.ui.viewmodel.BaseViewModel
import kpt.core.data.investments.HoldingRepository
import kpt.core.model.investments.Holding
import kpt.core.model.investments.Quote
import kpt.core.model.investments.WatchSymbol

/**
 * Read-side ViewModel for `PortfolioListScreen`. [holdings] is the local stream the screen renders;
 * [quotes] is the networked live-price map (NETWORK_WITH_CACHE), re-keyed whenever the held/watched
 * symbol set changes; [watchlist] backs the strip. The screen folds holdings × quotes into positions
 * and the [kpt.core.model.investments.PortfolioSummary] via the pure calculators. `S = Unit`.
 */
class PortfolioListViewModel(
    private val holdingRepository: HoldingRepository,
) : BaseViewModel<Unit, Nothing, Nothing>(Unit) {

    /** All holdings, as the stream the screen renders directly. */
    val holdings: ScreenDataStream<PortfolioListUiState> =
        holdingRepository.holdings(viewModelScope)
            .mapContent { list, _ -> PortfolioListUiState(holdings = list) }

    /** The watchlist, newest first — the strip. */
    val watchlist: StateFlow<List<WatchSymbol>> = holdingRepository.watchlist()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    // The held symbols, derived from the holdings stream content.
    private val heldSymbols = holdings.state.map { state ->
        (state as? ScreenState.Content<PortfolioListUiState>)?.data?.holdings?.map { it.symbol }.orEmpty()
    }

    /**
     * Live quotes keyed by symbol (NETWORK_WITH_CACHE). Re-fetches whenever the union of held +
     * watched symbols changes; an empty set skips the network entirely.
     */
    val quotes: StateFlow<Map<String, Quote>> =
        combine(heldSymbols, holdingRepository.watchlist()) { held, watched ->
            (held + watched.map { it.symbol }).distinct().sorted()
        }
            .flatMapLatest { symbols ->
                if (symbols.isEmpty()) {
                    flowOf(emptyMap())
                } else {
                    holdingRepository.quotes(symbols, viewModelScope).state.map { state ->
                        (state as? ScreenState.Content<List<Quote>>)?.data
                            ?.associateBy { it.symbol }
                            .orEmpty()
                    }
                }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyMap())

    override fun handleAction(action: Nothing) = Unit

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}

/** The portfolio-list read-model: every holding (the screen folds quotes + the roll-up). */
data class PortfolioListUiState(
    /** All holdings, newest first. */
    val holdings: List<Holding>,
)
