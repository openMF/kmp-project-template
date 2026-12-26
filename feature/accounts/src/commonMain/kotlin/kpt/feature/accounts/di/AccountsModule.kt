/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.accounts.di

import kpt.feature.accounts.ui.AccountDetailViewModel
import kpt.feature.accounts.ui.AccountsListViewModel
import kpt.feature.accounts.ui.EditAccountViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/**
 * Koin module for the accounts feature (Money Toolkit F1).
 *
 * Wired into the app graph by `cmp-navigation/.../KoinModules.kt`
 * (`featureModule.includes(AccountsModule)`). The `AccountRepository` binding consumed here is
 * provided by `core/data` (generated from `@RepositoryBinding`).
 *
 * The VMs stay factory-bound (`viewModel {}`), never singleton — nav-back-stack retention scopes
 * each to its `NavBackStackEntry` without promoting the binding to a process-lifetime singleton.
 */
val AccountsModule = module {
    viewModel { AccountsListViewModel(repository = get()) }
    viewModel { params ->
        AccountDetailViewModel(repository = get(), accountId = params.get())
    }
    viewModel { params ->
        EditAccountViewModel(repository = get(), accountId = params.getOrNull())
    }
}
