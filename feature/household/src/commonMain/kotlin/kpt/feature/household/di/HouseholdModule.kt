/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.household.di

import kpt.feature.household.ui.AddSharedExpenseViewModel
import kpt.feature.household.ui.HouseholdHomeViewModel
import kpt.feature.household.ui.MemberInviteViewModel
import kpt.feature.household.ui.SyncSettingsViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/**
 * Koin module for the household feature (Money Toolkit F8).
 *
 * Auto-included by the `@FeatureDestination` KSP aggregator (GeneratedFeatureKoinBindings). The
 * `HouseholdRepository` binding is provided by `core/data` (local-first + demo cloud sync). VMs stay
 * factory-bound.
 */
val HouseholdModule = module {
    viewModel { HouseholdHomeViewModel(householdRepository = get()) }
    viewModel { AddSharedExpenseViewModel(householdRepository = get()) }
    viewModel { MemberInviteViewModel(householdRepository = get()) }
    viewModel { SyncSettingsViewModel(householdRepository = get()) }
}
