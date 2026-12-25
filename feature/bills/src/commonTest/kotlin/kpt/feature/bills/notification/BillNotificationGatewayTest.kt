/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.bills.notification

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.runTest
import kpt.core.base.sync.NotificationContent
import kpt.core.base.sync.UniqueWorkPolicy
import kpt.core.base.sync.WorkConstraints
import kpt.core.base.sync.WorkHandle
import kpt.core.base.sync.WorkMode
import kpt.core.base.sync.WorkScheduler
import kpt.core.base.sync.WorkStatus
import kpt.core.base.sync.infra.Notifier
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.fail
import kotlin.time.Duration
import kotlin.time.ExperimentalTime
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/**
 * The notifier showcase (KMPPT-128): per-bill scheduling and cancellation go through the [Notifier] façade,
 * while [BillNotificationGateway.cancelAll] clears the whole tag through the lower-level [WorkScheduler].
 */
@OptIn(ExperimentalTime::class, ExperimentalUuidApi::class)
class BillNotificationGatewayTest {

    private class RecordingNotifier : Notifier {
        val scheduled = mutableListOf<Pair<String?, Duration>>()
        val cancelled = mutableListOf<String>()
        override suspend fun notifyNow(
            title: String,
            body: String,
            channelId: String?,
            uniqueName: String?,
            tags: List<String>,
        ): WorkHandle = fail("bill reminders never post immediately")
        override suspend fun scheduleAfter(
            title: String,
            body: String,
            delay: Duration,
            uniqueName: String?,
            channelId: String?,
            tags: List<String>,
        ): WorkHandle {
            scheduled += uniqueName to delay
            return WorkHandle(Uuid.random(), uniqueName)
        }
        override suspend fun schedulePeriodic(
            title: String,
            body: String,
            interval: Duration,
            uniqueName: String,
            initialDelay: Duration,
            channelId: String?,
            tags: List<String>,
        ): WorkHandle = fail("bill reminders are one-shot, never periodic")
        override suspend fun cancel(uniqueName: String) {
            cancelled += uniqueName
        }
    }

    /** No-op scheduler that only records the tag [BillNotificationGateway.cancelAll] clears. */
    private class RecordingScheduler : WorkScheduler {
        val cancelledTags = mutableListOf<String>()
        override suspend fun scheduleNotification(
            content: NotificationContent,
            delay: Duration,
            mode: WorkMode,
            uniqueName: String?,
            tags: List<String>,
        ): WorkHandle = fail("the gateway schedules through the Notifier, not the scheduler")
        override fun observeWork(handle: WorkHandle): Flow<WorkStatus> = emptyFlow()
        override suspend fun cancelWork(handle: WorkHandle) = fail("the gateway cancels by name or tag")
        override suspend fun cancelWorkByTag(tag: String) {
            cancelledTags += tag
        }
        override suspend fun enqueueUniqueData(
            workerClassName: String,
            uniqueName: String,
            constraints: WorkConstraints,
            input: Map<String, Any?>,
            policy: UniqueWorkPolicy,
            tags: List<String>,
        ): WorkHandle = fail("not a data worker")
        override suspend fun schedulePeriodicData(
            workerClassName: String,
            uniqueName: String,
            interval: Duration,
            constraints: WorkConstraints,
            input: Map<String, Any?>,
            tags: List<String>,
        ): WorkHandle = fail("not a data worker")
    }

    @Test
    fun schedulingAFutureBillGoesThroughTheNotifier() = runTest {
        val notifier = RecordingNotifier()
        val gateway = BillNotificationGatewayImpl(notifier, RecordingScheduler())

        gateway.schedule(
            BillReminderSchedule(
                billId = "rent",
                title = "Rent due",
                body = "Your rent is due tomorrow",
                triggerAtMs = Long.MAX_VALUE,
            ),
        )

        assertEquals(1, notifier.scheduled.size)
        assertEquals("bill_reminder_rent", notifier.scheduled.single().first)
    }

    @Test
    fun aPastInstantSchedulesNothing() = runTest {
        val notifier = RecordingNotifier()
        val gateway = BillNotificationGatewayImpl(notifier, RecordingScheduler())

        gateway.schedule(BillReminderSchedule(billId = "x", title = "t", body = "b", triggerAtMs = 0L))

        assertEquals(0, notifier.scheduled.size)
    }

    @Test
    fun cancelOneGoesThroughTheNotifierByName() = runTest {
        val notifier = RecordingNotifier()
        val gateway = BillNotificationGatewayImpl(notifier, RecordingScheduler())

        gateway.cancel("rent")

        assertEquals(listOf("bill_reminder_rent"), notifier.cancelled)
    }

    @Test
    fun cancelAllClearsTheTagThroughTheScheduler() = runTest {
        val scheduler = RecordingScheduler()
        val gateway = BillNotificationGatewayImpl(RecordingNotifier(), scheduler)

        gateway.cancelAll()

        assertEquals(listOf("bill_reminder"), scheduler.cancelledTags)
    }
}
