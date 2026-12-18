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

import io.github.mobilebytelabs.worker.sync.UniqueWorkObserver
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kpt.core.base.sync.DATA_SYNC_WORK_NAME
import kpt.core.base.sync.WorkScheduler

/**
 * The one commonMain [SyncManager] — a thin template-owned façade over the worker-kmp single-API
 * surface, bound once in [kpt.core.base.sync.di.SyncModule]. No per-platform actuals: the cross-platform
 * behavior (incl. web/wasmJs as of worker-kmp 4.0.12) comes from worker-kmp, not from this class.
 *
 * - [isSyncing] delegates to [UniqueWorkObserver.isRunning] for the unique data-sync work name, so the
 *   global "Refreshing…" affordance reflects the ACTUAL worker state on every platform.
 * - [requestSync] enqueues a one-shot [WorkScheduler.enqueueDataSync] on [scope] (the app-lifetime
 *   `DispatcherManager.appScope`), since the interface method is advisory and non-suspending while
 *   `enqueueDataSync` is a suspend call.
 */
public class DefaultSyncManager(
    private val workScheduler: WorkScheduler,
    uniqueWorkObserver: UniqueWorkObserver,
    private val scope: CoroutineScope,
) : SyncManager {

    override val isSyncing: Flow<Boolean> = uniqueWorkObserver.isRunning(DATA_SYNC_WORK_NAME)

    override fun requestSync() {
        scope.launch { workScheduler.enqueueDataSync() }
    }
}
