/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.debts.di

import kpt.feature.debts.ui.AddPaymentViewModel
import kpt.feature.debts.ui.DebtDetailViewModel
import kpt.feature.debts.ui.DebtsListViewModel
import kpt.feature.debts.ui.EditDebtViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/**
 * Koin module for the debts feature (Money Toolkit F4).
 *
 * Auto-included by the `@FeatureDestination` KSP aggregator (GeneratedFeatureKoinBindings). The
 * `DebtRepository` binding is provided by `core/data`; the `AccountRepository` reach (the payment's
 * optional source-account picker + debit seam) is the F1 binding. VMs stay factory-bound.
 */
val DebtsModule = module {
    viewModel { DebtsListViewModel(debtRepository = get()) }
    viewModel { params ->
        DebtDetailViewModel(debtRepository = get(), debtId = params.get())
    }
    viewModel { params ->
        EditDebtViewModel(debtRepository = get(), debtId = params.getOrNull())
    }
    viewModel { params ->
        AddPaymentViewModel(
            debtRepository = get(),
            accountRepository = get(),
            debtId = params.get(),
        )
    }
}
