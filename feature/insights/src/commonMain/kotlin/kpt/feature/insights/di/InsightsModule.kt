/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.insights.di

import kpt.core.model.insights.InsightsPeriod
import kpt.feature.insights.ui.CashflowTrendViewModel
import kpt.feature.insights.ui.InsightsOverviewViewModel
import kpt.feature.insights.ui.ReportExportViewModel
import kpt.feature.insights.ui.SpendingByCategoryViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/**
 * Koin module for the insights feature (Money Toolkit F7).
 *
 * Auto-included by the `@FeatureDestination` KSP aggregator (GeneratedFeatureKoinBindings). The
 * `InsightsRepository` binding is provided by `core/data` (a pure projection over the ledger +
 * net-worth trend). Drill-down VMs take their period as a parameter from the nav route. VMs stay
 * factory-bound.
 */
val InsightsModule = module {
    viewModel { InsightsOverviewViewModel(insightsRepository = get()) }
    viewModel { params ->
        SpendingByCategoryViewModel(insightsRepository = get(), period = params.get<InsightsPeriod>())
    }
    viewModel { params ->
        CashflowTrendViewModel(insightsRepository = get(), period = params.get<InsightsPeriod>())
    }
    viewModel { params ->
        ReportExportViewModel(insightsRepository = get(), initialPeriod = params.get<InsightsPeriod>())
    }
}
