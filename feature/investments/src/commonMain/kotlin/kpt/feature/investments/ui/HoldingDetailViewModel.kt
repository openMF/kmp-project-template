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
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kpt.core.base.store.screen.ScreenDataStream
import kpt.core.base.store.screen.ScreenState
import kpt.core.base.store.screen.mapContent
import kpt.core.base.store.submit.SubmitHandler
import kpt.core.base.store.submit.submitHandler
import kpt.core.base.ui.viewmodel.BaseViewModel
import kpt.core.data.investments.HoldingRepository
import kpt.core.model.investments.Holding
import kpt.core.model.investments.Quote

/**
 * Read-side ViewModel for `HoldingDetailScreen` plus a delete action. [holding] is the single-holding
 * stream; [quote] is its networked live price (NETWORK_WITH_CACHE); [deleteSubmit] removes the
 * holding and the screen pops back on `Submitted`.
 */
class HoldingDetailViewModel(
    private val holdingRepository: HoldingRepository,
    private val holdingId: String,
) : BaseViewModel<Unit, Nothing, Nothing>(Unit) {

    /** The holding, as the stream the screen renders directly. */
    val holding: ScreenDataStream<HoldingDetailUiState> =
        holdingRepository.holdingDetail(holdingId, viewModelScope)
            .mapContent { h, _ -> HoldingDetailUiState(holding = h) }

    /** The live quote for this holding's symbol, or null until fetched. */
    val quote: StateFlow<Quote?> = holding.state
        .map { state -> (state as? ScreenState.Content<HoldingDetailUiState>)?.data?.holding?.symbol }
        .flatMapLatest { symbol ->
            if (symbol == null) {
                flowOf(null)
            } else {
                holdingRepository.quotes(listOf(symbol), viewModelScope).state.map { state ->
                    (state as? ScreenState.Content<List<Quote>>)?.data?.firstOrNull { it.symbol == symbol }
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), null)

    /** Write side for deletion. */
    val deleteSubmit: SubmitHandler<Unit> = viewModelScope.submitHandler()

    /** Delete this holding. */
    fun delete() {
        deleteSubmit.submit { holdingRepository.delete(holdingId) }
    }

    override fun handleAction(action: Nothing) = Unit

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}

/** The holding-detail read-model: the holding (the screen folds in the live quote). */
data class HoldingDetailUiState(
    /** The holding being shown. */
    val holding: Holding,
)
