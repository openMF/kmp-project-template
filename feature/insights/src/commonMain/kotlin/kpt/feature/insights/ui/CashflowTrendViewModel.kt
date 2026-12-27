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
import kotlinx.coroutines.flow.flowOf
import kpt.core.base.store.screen.ScreenDataStream
import kpt.core.base.ui.viewmodel.BaseViewModel
import kpt.core.data.insights.InsightsRepository
import kpt.core.model.insights.CashflowSeries
import kpt.core.model.insights.InsightsPeriod

/**
 * Read-side ViewModel for `CashflowTrendScreen`. The [period] is fixed for the screen (carried in from
 * the overview via the nav route). `S = Unit`.
 */
class CashflowTrendViewModel(
    insightsRepository: InsightsRepository,
    period: InsightsPeriod,
) : BaseViewModel<Unit, Nothing, Nothing>(Unit) {

    /** Per-month income / expense / net across the fixed period, oldest-first. */
    val series: ScreenDataStream<CashflowSeries> =
        insightsRepository.cashflow(flowOf(period), viewModelScope)

    override fun handleAction(action: Nothing) = Unit
}
