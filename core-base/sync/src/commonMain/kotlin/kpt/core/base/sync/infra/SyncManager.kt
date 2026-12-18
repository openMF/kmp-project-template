/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.base.sync.infra

import kotlinx.coroutines.flow.Flow

/**
 * Observer surface for the in-flight sync state. NiA-port.
 *
 * Single binary signal — `isSyncing` — collected by composables that want to
 * surface "Refreshing…" indicators globally (typically the top app bar, the
 * home dashboard hero, etc.). `requestSync()` lets any caller kick off a
 * one-shot data sync without depending on `WorkScheduler` directly.
 *
 * **One commonMain implementation, every platform.** The implementation is
 * [kpt.core.base.sync.infra.DefaultSyncManager] in the `sync/` module, bound once in
 * `kpt.core.base.sync.di.SyncModule` — there are no per-platform actuals. It is a thin façade over the
 * worker-kmp single-API surface:
 *  - `isSyncing` delegates to worker-kmp's `UniqueWorkObserver.isRunning(DATA_SYNC_WORK_NAME)`
 *    (bound via `SyncObserverKoinModule`, which `SyncModule` includes) — real work-state observation
 *    on Android / iOS / Desktop / Web alike (web incl. wasmJs as of worker-kmp 4.0.12).
 *  - `requestSync()` enqueues a one-shot sync through `WorkScheduler.enqueueDataSync()`.
 *
 * Keeping this template-owned façade (rather than exposing `UniqueWorkObserver`/`WorkScheduler`
 * directly) gives consumers a stable, intention-revealing `isSyncing`/`requestSync()` API decoupled
 * from the worker-kmp types — the same decoupling rationale as `WorkScheduler` over `WorkManager`.
 */
interface SyncManager {
    /** Whether a sync is in flight — drives the refreshing affordance without each screen tracking it. */
    val isSyncing: Flow<Boolean>

    /** Requests a sync. Advisory: the manager may coalesce it with one already running. */
    fun requestSync()
}
