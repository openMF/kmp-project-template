/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.loans.di

import kpt.core.data.config.AppOutboxQualifiers
import kpt.core.firebase.loans.LoansAnalyticsTracker
import kpt.feature.loans.LoanReminderUseCase
import kpt.feature.loans.ui.EditLoanViewModel
import kpt.feature.loans.ui.LoanDetailViewModel
import kpt.feature.loans.ui.PersonalLoansListViewModel
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/**
 * Koin module for the personal-loans feature.
 *
 * Wired into the app graph by `cmp-navigation/.../KoinModules.kt`
 * (`featureModule.includes(LoansModule)`). The `SubmitOutbox<Loan>` and `LoanRepository`
 * bindings consumed here are provided by `core/data/.../RepositoryModule.kt`.
 *
 * **D14 fence — the loans VMs stay factory-bound (`viewModel {}`), never singleton
 * (`single<*ViewModel>`).** Nav-back-stack retention (Phase 03 `retainedKoinViewModel`)
 * scopes each VM to the enclosing `NavBackStackEntry` so re-entry gets the same
 * instance across nav pops without promoting the binding to a process-lifetime
 * singleton — the latter would leak state across navigation boundaries and defeat
 * scoped disposal. A `single<*ViewModel>` here would be refused by the fence gate.
 *
 * The [LoanReminderUseCase] binding is the cross-module proof-of-concept that
 * consumes `core/sync`'s `SyncManager` (template `SyncModule`, re-exported from
 * `core-base/sync`) to trigger the global `sync`-tagged data sync.
 */
val LoansModule = module {
    // One tracker per feature, built over the app's single injected AnalyticsHelper (no-op until a
    // fork opts in). Banding lives in the tracker, so a ViewModel never decides what leaves the device.
    factory { LoansAnalyticsTracker(analyticsHelper = get()) }

    viewModel { PersonalLoansListViewModel(repository = get(), tracker = get()) }
    viewModel { params ->
        LoanDetailViewModel(repository = get(), tracker = get(), loanId = params.get())
    }
    viewModel { params ->
        EditLoanViewModel(
            repository = get(),
            outbox = get(qualifier = AppOutboxQualifiers.Loan),
            drafts = get(),
            tracker = get(),
            loanId = params.getOrNull(),
        )
    }

    // Cross-module use case — depends on SyncManager from core/sync's SyncModule.
    singleOf(::LoanReminderUseCase)
}
