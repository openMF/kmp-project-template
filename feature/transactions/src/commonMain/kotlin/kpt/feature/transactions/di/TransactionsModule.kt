/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.transactions.di

import kpt.feature.transactions.ui.BudgetsViewModel
import kpt.feature.transactions.ui.EditBudgetViewModel
import kpt.feature.transactions.ui.EditTransactionViewModel
import kpt.feature.transactions.ui.TransactionDetailViewModel
import kpt.feature.transactions.ui.TransactionsListViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/**
 * Koin module for the transactions feature (Money Toolkit F2).
 *
 * Wired into the app graph by `cmp-navigation/.../KoinModules.kt`
 * (`featureModule.includes(TransactionsModule)`). The `TransactionRepository` + `BudgetRepository`
 * bindings consumed here are provided by `core/data` (generated from `@RepositoryBinding`); the
 * `AccountRepository` reach (detail account name + add/edit account picker) is the F1 binding.
 *
 * The VMs stay factory-bound (`viewModel {}`), never singleton — nav-back-stack retention scopes
 * each to its `NavBackStackEntry` without promoting the binding to a process-lifetime singleton.
 */
val TransactionsModule = module {
    viewModel { TransactionsListViewModel(transactionRepository = get()) }
    viewModel { params ->
        TransactionDetailViewModel(
            transactionRepository = get(),
            accountRepository = get(),
            transactionId = params.get(),
        )
    }
    viewModel { params ->
        EditTransactionViewModel(
            transactionRepository = get(),
            accountRepository = get(),
            transactionId = params.getOrNull(),
        )
    }
    viewModel { BudgetsViewModel(budgetRepository = get()) }
    viewModel { params ->
        EditBudgetViewModel(budgetRepository = get(), categoryName = params.getOrNull())
    }
}
