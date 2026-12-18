/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
@file:OptIn(ExperimentalUuidApi::class)

package kpt.core.base.sync

import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/** Unique-work names for the two `sync/` workers. */
public const val DATA_SYNC_WORK_NAME: String = "kpt.sync.DataSyncWorker"

/**
 * Unique-work name PREFIX for scheduled notifications. A prefix, not a fixed name, because several notifications can
 * be in flight and each needs its own unique-work slot.
 */
public const val NOTIFICATION_WORK_NAME_PREFIX: String = "kpt.sync.NotificationWorker"

/**
 * Whether work runs as foreground (user-visible — notification + expedited
 * quota request) or background (silent). On platforms other than Android the
 * distinction collapses to a single execution mode — see [WorkScheduler] KDoc.
 */
public enum class WorkMode {
    /** User-visible: posts a notification and requests expedited quota. */
    Foreground,

    /** Silent. The only mode that exists off Android. */
    Background,
}

/**
 * Reified result handle of a [WorkScheduler] call. Returned by all enqueue +
 * schedule methods. The `uniqueName` is populated for unique-named enqueues
 * (e.g. data sync); null for one-off notification scheduling.
 */
public data class WorkHandle(
    /** The platform work id. */
    val id: Uuid,
    /** The unique-work name, or null for a one-off enqueue that claimed no slot. */
    val uniqueName: String?,
)

/**
 * Observable lifecycle state of an enqueued [WorkRequest]. Mirrors
 * `WorkInfo.State` in worker-kmp; collapsed to the user-meaningful slice
 * the [WorkScheduler.observeWork] caller cares about.
 */
public enum class WorkStatus {
    /** Enqueued, not yet started. */
    Pending,

    /** Executing now. */
    Running,

    /** Finished successfully — terminal. */
    Succeeded,

    /** Finished unsuccessfully after its retries — terminal. */
    Failed,

    /** Cancelled before finishing — terminal. */
    Cancelled,
}

/**
 * Content for a one-off notification scheduled via [WorkScheduler.scheduleNotification].
 *
 * @property title required headline.
 * @property body required body text.
 * @property channelId optional Android notification channel; defaults to a
 *   sync-related channel created by the host app's `App.onCreate`.
 */
public data class NotificationContent(
    val title: String,
    val body: String,
    val channelId: String? = null,
)

/**
 * The network precondition a scheduled data-work unit must meet before the platform runs it. A
 * sync/-owned enum so consumers never import worker-kmp's `NetworkType` — [kpt.core.base.sync.infra.DefaultWorkScheduler]
 * maps it across.
 */
public enum class WorkNetwork {
    /** Runs regardless of connectivity (worker-kmp `NOT_REQUIRED`). */
    ANY,

    /** Any connected network (worker-kmp `CONNECTED`). */
    CONNECTED,

    /** An unmetered network only — e.g. Wi-Fi (worker-kmp `UNMETERED`). */
    UNMETERED,
}

/**
 * Preconditions a scheduled data-work unit must meet before the platform runs it. A sync/-owned
 * value type so a consumer expresses constraints without importing worker-kmp's `Constraints`;
 * [kpt.core.base.sync.infra.DefaultWorkScheduler] maps it to the worker-kmp type.
 */
public data class WorkConstraints(
    /** The network the work needs before it may run. */
    val network: WorkNetwork = WorkNetwork.CONNECTED,
    /** True to hold the work until the device is charging. */
    val requiresCharging: Boolean = false,
)

/**
 * What to do when a one-shot UNIQUE data-work is enqueued while one under the same name is pending.
 */
public enum class UniqueWorkPolicy {
    /** Let the in-flight run finish — the running job drains the new work itself. */
    KEEP,

    /** Cancel the in-flight run and start fresh. */
    REPLACE,
}

/**
 * The simple class-NAME of the fork's data-sync worker — the key worker-kmp resolves a worker by.
 *
 * `core-base/sync` is demo-agnostic: [kpt.core.base.sync.infra.DefaultWorkScheduler] schedules "the
 * data-sync worker" by this name rather than by a compile-time type, so the framework scheduler never
 * references a demo/fork worker class (which would drag a `core` module into `core-base`). The fork
 * binds this in its own DI — the template's demo binds `DataSyncWorkerClass("DataSyncWorker")` in
 * `core/sync`'s `ForkSyncModule`. When unbound (a notifications-only fork), `enqueueDataSync` fails fast.
 */
public data class DataSyncWorkerClass(
    /** The data-sync worker's simple class-name, the key worker-kmp resolves a worker by (e.g. `"DataSyncWorker"`). */
    val value: String,
)
