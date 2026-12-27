/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.investments.di

import kpt.feature.investments.ui.AddWatchSymbolViewModel
import kpt.feature.investments.ui.EditHoldingViewModel
import kpt.feature.investments.ui.HoldingDetailViewModel
import kpt.feature.investments.ui.PortfolioListViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/**
 * Koin module for the investments feature (Money Toolkit F6).
 *
 * Auto-included by the `@FeatureDestination` KSP aggregator (GeneratedFeatureKoinBindings). The
 * `HoldingRepository` binding is provided by `core/data` (holdings + watchlist local, prices
 * networked). VMs stay factory-bound.
 */
val InvestmentsModule = module {
    viewModel { PortfolioListViewModel(holdingRepository = get()) }
    viewModel { params ->
        HoldingDetailViewModel(holdingRepository = get(), holdingId = params.get())
    }
    viewModel { params ->
        EditHoldingViewModel(holdingRepository = get(), holdingId = params.getOrNull())
    }
    viewModel { AddWatchSymbolViewModel(holdingRepository = get()) }
}
