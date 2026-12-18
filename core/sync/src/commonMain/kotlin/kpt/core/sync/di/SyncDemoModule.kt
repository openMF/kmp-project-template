/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.sync.di

import kpt.core.base.sync.DataSyncWorkerClass
import org.koin.dsl.module

/**
 * Fork-seam Koin module for `core/sync` — registers WHICH worker is the data-sync worker.
 *
 * `core-base/sync`'s scheduler is demo-agnostic: it schedules the data-sync worker by its registered
 * class-NAME ([DataSyncWorkerClass]) rather than by a compile-time type. This module supplies that name
 * for the template's demo worker (`DataSyncWorker`, in `kpt.core.sync.infra`). A fork swaps the value for
 * its own data-sync worker's simple class-name (the key worker-kmp resolves a worker by) — and nothing in
 * `core-base/sync` changes.
 *
 * Aggregated into the app graph via `cmp-navigation`'s `KoinModules.allModules`, alongside `core-base/sync`'s
 * `SyncModule`.
 */
public val SyncDemoModule = module {
    single { DataSyncWorkerClass(value = "DataSyncWorker") }
}
