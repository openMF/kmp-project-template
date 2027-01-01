/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.goals.di

import kpt.feature.goals.ui.AddContributionViewModel
import kpt.feature.goals.ui.EditGoalViewModel
import kpt.feature.goals.ui.GoalDetailViewModel
import kpt.feature.goals.ui.GoalsListViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/**
 * Koin module for the goals feature (Money Toolkit F3).
 *
 * Wired into the app graph by `cmp-navigation/.../KoinModules.kt`
 * (`featureModule.includes(GoalsModule)`). The `GoalRepository` binding consumed here is provided
 * by `core/data` (generated from `@RepositoryBinding`); the `AccountRepository` reach (the
 * contribution's optional source-account picker + balance debit seam) is the F1 binding.
 *
 * The VMs stay factory-bound (`viewModel {}`), never singleton — nav-back-stack retention scopes
 * each to its `NavBackStackEntry` without promoting the binding to a process-lifetime singleton.
 */
val GoalsModule = module {
    viewModel { GoalsListViewModel(goalRepository = get()) }
    viewModel { params ->
        GoalDetailViewModel(goalRepository = get(), goalId = params.get())
    }
    viewModel { params ->
        EditGoalViewModel(goalRepository = get(), goalId = params.getOrNull())
    }
    viewModel { params ->
        AddContributionViewModel(
            goalRepository = get(),
            accountRepository = get(),
            goalId = params.get(),
        )
    }
}
