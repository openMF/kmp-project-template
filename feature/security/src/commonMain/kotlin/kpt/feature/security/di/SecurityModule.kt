/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.security.di

import kpt.feature.security.ui.AddDocumentViewModel
import kpt.feature.security.ui.DocumentVaultViewModel
import kpt.feature.security.ui.SecurityHomeViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/**
 * Koin module for the security feature (Money Toolkit F9).
 *
 * Auto-included by the `@FeatureDestination` KSP aggregator (GeneratedFeatureKoinBindings). The
 * `VaultRepository` binding is provided by `core/data`. VMs stay factory-bound.
 */
val SecurityModule = module {
    viewModel { SecurityHomeViewModel(vaultRepository = get()) }
    viewModel { DocumentVaultViewModel(vaultRepository = get()) }
    viewModel { AddDocumentViewModel(vaultRepository = get()) }
}
