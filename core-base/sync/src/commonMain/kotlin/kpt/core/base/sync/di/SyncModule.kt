/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.base.sync.di

import io.github.mobilebytelabs.worker.WorkManager
import io.github.mobilebytelabs.worker.sync.di.SyncObserverKoinModule
import kpt.core.base.common.manager.DispatcherManager
import kpt.core.base.sync.DataSyncWorkerClass
import kpt.core.base.sync.WorkScheduler
import kpt.core.base.sync.infra.DefaultSyncManager
import kpt.core.base.sync.infra.DefaultWorkScheduler
import kpt.core.base.sync.infra.SyncManager
import org.koin.dsl.module

/**
 * Framework Koin module for `core-base/sync` — the demo-agnostic scheduling layer.
 *
 * Worker-kmp single-API migration (v4.0.0):
 *  - The 4 per-platform `expect/actual provideSyncManager(...)` files are gone. `SyncManager` is now
 *    bound ONCE in commonMain to [DefaultSyncManager], a thin façade over the worker-kmp single-API:
 *    `isSyncing` ← `UniqueWorkObserver.isRunning(DATA_SYNC_WORK_NAME)` (bound by the included
 *    [SyncObserverKoinModule], commonMain-only, no per-platform actuals — web/wasmJs real as of
 *    worker-kmp 4.0.12); `requestSync()` → [WorkScheduler.enqueueDataSync] on `DispatcherManager.appScope`.
 *  - KEPT: the `single<WorkScheduler> { DefaultWorkScheduler(...) }` binding. The scheduler is
 *    demo-agnostic — it schedules the data-sync worker by its registered class-NAME, read from the
 *    optional [DataSyncWorkerClass] the fork binds (the template's demo binds `"DataSyncWorker"` in
 *    `core/sync`'s `SyncDemoModule`). Absent that binding, data-sync enqueues fail fast with a clear
 *    message while notification scheduling still works — so a notifications-only fork needs no worker.
 *
 * Requires the host app to have already wired `single<WorkManager> { ... }` via
 * `WorkerKmpAuto.install()` (codegen-emitted by `cmp-worker-app-plugin` from the
 * `@WorkerKmpWorkers` annotation in `cmp-shared`), and `DispatcherManager` from `core-base/common`'s
 * `CommonModule` (both already in `KoinModules.allModules`).
 */
public val SyncModule = module {
    includes(SyncObserverKoinModule)
    single<WorkScheduler> {
        DefaultWorkScheduler(
            workManager = get<WorkManager>(),
            dataSyncWorkerClassName = getOrNull<DataSyncWorkerClass>()?.value,
        )
    }
    single<SyncManager> {
        DefaultSyncManager(
            workScheduler = get(),
            uniqueWorkObserver = get(),
            scope = get<DispatcherManager>().appScope,
        )
    }
}
