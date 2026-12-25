/*
 * Copyright 2025 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.settings.di

import kpt.feature.settings.ConflictInboxViewModel
import kpt.feature.settings.DeveloperToolsViewModel
import kpt.feature.settings.SettingsViewModel
import kpt.feature.settings.SyncAndDraftsViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/** Koin bindings for the settings feature. */
val SettingsModule = module {
    viewModelOf(::SettingsViewModel)
    viewModelOf(::SyncAndDraftsViewModel)
    // Developer tools (debug builds) — raw-SQL maintenance + Fineract sandbox sign-in over core/data ports.
    viewModelOf(::DeveloperToolsViewModel)
    // Sync conflicts screen — a live window over the framework ConflictInbox (provided by
    // core-base StoreModule, included via appStoreModule).
    viewModelOf(::ConflictInboxViewModel)
}
