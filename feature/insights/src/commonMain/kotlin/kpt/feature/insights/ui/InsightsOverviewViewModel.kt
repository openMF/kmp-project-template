/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.insights.ui

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kpt.core.base.store.screen.ScreenDataStream
import kpt.core.base.ui.viewmodel.BaseViewModel
import kpt.core.data.insights.InsightsRepository
import kpt.core.model.insights.InsightsOverview
import kpt.core.model.insights.InsightsPeriod

/**
 * Read-side ViewModel for `InsightsOverviewScreen`. The selected [InsightsPeriod] is a reactive input
 * ([periodFlow]); the repository `flatMapLatest`-es over it, so changing the period re-folds [overview]
 * without the screen re-subscribing. `S = Unit` (no MVI actions — the only input is the period picker).
 */
class InsightsOverviewViewModel(
    insightsRepository: InsightsRepository,
) : BaseViewModel<Unit, Nothing, Nothing>(Unit) {

    private val periodFlow = MutableStateFlow(InsightsPeriod.THIS_MONTH)

    /** The currently-selected analytics period (drives the segmented picker). */
    val period: StateFlow<InsightsPeriod> = periodFlow.asStateFlow()

    /** The composed overview projection for [period] — summary, spending trend, top categories, net worth. */
    val overview: ScreenDataStream<InsightsOverview> =
        insightsRepository.overview(periodFlow, viewModelScope)

    /** Change the analytics period; the overview re-folds automatically. */
    fun setPeriod(value: InsightsPeriod) {
        periodFlow.value = value
    }

    override fun handleAction(action: Nothing) = Unit
}
