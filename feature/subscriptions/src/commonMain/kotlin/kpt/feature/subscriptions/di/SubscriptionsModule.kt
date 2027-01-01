/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.subscriptions.di

import kpt.feature.subscriptions.ui.EditSubscriptionViewModel
import kpt.feature.subscriptions.ui.MarkPaidViewModel
import kpt.feature.subscriptions.ui.SubscriptionDetailViewModel
import kpt.feature.subscriptions.ui.SubscriptionsListViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/**
 * Koin module for the subscriptions feature (Money Toolkit F5).
 *
 * Auto-included by the `@FeatureDestination` KSP aggregator (GeneratedFeatureKoinBindings). The
 * `SubscriptionRepository` binding is provided by `core/data`; the `AccountRepository` reach (the
 * mark-paid optional source-account picker + debit seam) is the F1 binding. VMs stay factory-bound.
 */
val SubscriptionsModule = module {
    viewModel { SubscriptionsListViewModel(subscriptionRepository = get()) }
    viewModel { params ->
        SubscriptionDetailViewModel(subscriptionRepository = get(), subscriptionId = params.get())
    }
    viewModel { params ->
        EditSubscriptionViewModel(subscriptionRepository = get(), subscriptionId = params.getOrNull())
    }
    viewModel { params ->
        MarkPaidViewModel(
            subscriptionRepository = get(),
            accountRepository = get(),
            subscriptionId = params.get(),
        )
    }
}
