/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
@file:OptIn(ExperimentalUuidApi::class, ExperimentalCoroutinesApi::class)

package kpt.core.base.sync.infra

import io.github.mobilebytelabs.worker.WorkInfo
import io.github.mobilebytelabs.worker.sync.UniqueWorkObserver
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kpt.core.base.sync.DATA_SYNC_WORK_NAME
import kpt.core.base.sync.NotificationContent
import kpt.core.base.sync.UniqueWorkPolicy
import kpt.core.base.sync.WorkConstraints
import kpt.core.base.sync.WorkHandle
import kpt.core.base.sync.WorkMode
import kpt.core.base.sync.WorkScheduler
import kpt.core.base.sync.WorkStatus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/**
 * `DefaultSyncManager` is a thin façade over worker-kmp's single-API surface. These tests pin the
 * two delegations the global "Refreshing…" affordance + manual-refresh rely on: `isSyncing` reads
 * the unique data-sync work name from [UniqueWorkObserver], and `requestSync()` enqueues one sync
 * through [WorkScheduler].
 */
class DefaultSyncManagerTest {

    /** Returns a fixed `isRunning` flow and records which unique-work name was observed. */
    private class FakeUniqueWorkObserver(private val running: Boolean) : UniqueWorkObserver {
        val observedNames = mutableListOf<String>()

        override fun isRunning(uniqueWorkName: String): Flow<Boolean> {
            observedNames += uniqueWorkName
            return flowOf(running)
        }

        override fun work(uniqueWorkName: String): Flow<List<WorkInfo>> = flowOf(emptyList())
    }

    /** Records data-sync enqueues; everything else is an inert stub (never exercised here). */
    private class FakeWorkScheduler : WorkScheduler {
        var dataSyncEnqueues = 0
        private val handle = WorkHandle(id = Uuid.random(), uniqueName = DATA_SYNC_WORK_NAME)

        override suspend fun enqueueDataSync(mode: WorkMode): WorkHandle {
            dataSyncEnqueues++
            return handle
        }

        override suspend fun scheduleNotification(
            content: NotificationContent,
            delay: Duration,
            mode: WorkMode,
            uniqueName: String?,
            tags: List<String>,
        ): WorkHandle = handle

        override fun observeWork(handle: WorkHandle): Flow<WorkStatus> = flowOf(WorkStatus.Pending)
        override suspend fun cancelWork(handle: WorkHandle) = Unit
        override suspend fun cancelWorkByTag(tag: String) = Unit

        override suspend fun enqueueUniqueData(
            workerClassName: String,
            uniqueName: String,
            constraints: WorkConstraints,
            input: Map<String, Any?>,
            policy: UniqueWorkPolicy,
            tags: List<String>,
        ): WorkHandle = handle

        override suspend fun schedulePeriodicData(
            workerClassName: String,
            uniqueName: String,
            interval: Duration,
            constraints: WorkConstraints,
            input: Map<String, Any?>,
            tags: List<String>,
        ): WorkHandle = handle
    }

    @Test
    fun isSyncing_reads_the_running_state_of_the_unique_data_sync_work() = runTest {
        val observer = FakeUniqueWorkObserver(running = true)
        val manager = DefaultSyncManager(FakeWorkScheduler(), observer, this)

        val syncing = manager.isSyncing.first()

        assertTrue(syncing, "isSyncing must reflect the observer's isRunning signal")
        assertEquals(
            listOf(DATA_SYNC_WORK_NAME),
            observer.observedNames,
            "isSyncing must observe the unique DATA_SYNC_WORK_NAME, not some other work",
        )
    }

    @Test
    fun requestSync_enqueues_exactly_one_data_sync() = runTest {
        val scheduler = FakeWorkScheduler()
        val manager = DefaultSyncManager(scheduler, FakeUniqueWorkObserver(running = false), this)

        manager.requestSync()
        advanceUntilIdle()

        assertEquals(1, scheduler.dataSyncEnqueues, "requestSync must enqueue one data sync via WorkScheduler")
    }
}
