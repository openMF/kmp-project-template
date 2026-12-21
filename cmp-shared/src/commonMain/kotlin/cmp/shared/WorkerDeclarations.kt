/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package cmp.shared

import io.github.mobilebytelabs.worker.app.WorkerKmpWorker
import kpt.core.base.sync.SYNC_TAG
import kpt.core.base.sync.WorkerTags
import kpt.core.base.sync.infra.NotificationWorker
import kpt.core.sync.infra.DataSyncWorker
import kpt.core.sync.infra.DraftDrainWorker

/**
 * Worker registry declaration site for the template's BASE workers (owner: template — do not fork-edit).
 * A fork declares ITS OWN workers in ForkWorkerDeclarations.kt (owner: fork); the KSP processor scans
 * cmp-shared/commonMain for every registration site and aggregates both. This keeps the module
 * white-label: a template sync full-copies this file while the fork's workers survive in the seam file.
 *
 * Uses worker-kmp's `@WorkerKmpWorker(worker, tags)` (4.0.14, `@Repeatable`): placed HERE — the module that
 * depends on every worker-owning module — the KSP resolves each worker KClass CROSS-module (so the workers
 * can live in `core/sync` / `core-base/sync`) AND attaches its `tags` into the single `WorkerRegistry`. The
 * `"sync"` tag is what makes `DataSyncWorker` join the tag-group that `SyncManager` drives
 * (`isAnyWorkActiveByTag("sync")` / `enqueueAllByTag("sync", registry)`). `NotificationWorker` is registered
 * WITHOUT the `"sync"` tag — it is a notification worker, not a data sync, and must NOT be swept by a
 * "refresh all syncs".
 *
 * KSP processor (`cmp-worker-app-ksp`) reads these annotations and generates per-platform
 * `installWorkerKmp{Platform}()` files under `cmp-shared/build/generated/worker-kmp-app/...`.
 * The commonMain `initKoin()` (cmp-shared/utils/KoinExt.kt) calls `WorkerKmpAuto.install()`
 * (the codegen-emitted commonMain shim) ONCE — every platform (Android / iOS / Desktop / Web)
 * funnels through `initKoin()`, so one call wires them all.
 *
 * `DraftDrainWorker` is the template's default OFFLINE-DRAFT drain, registered with
 * `tags = [DRAFT_TAG, "every:15m", "net:connected"]`: the `DRAFT_TAG` joins the `DraftSyncManager` group,
 * and the `every:`/`net:` convention tags make `WorkerBootstrap` auto-schedule it at app start — so pending
 * drafts drain in the background (even with the app killed) on top of the instant reconnect-edge
 * `OfflineSubmitSyncer`. It drains EVERY registered syncer, so a fork never edits it.
 *
 * To add a sync worker: add one `@WorkerKmpWorker(MyWorker::class, tags = ["sync"])` line below (or, if the
 * worker lives in a fork module, annotate the class itself with `@WorkerKmp(tags = ["sync"])` — both carry
 * the tag). Every listed class's primary-constructor params must be `public`, `WorkerContext` first;
 * default-valued params are skipped from Koin autowiring.
 *
 * See https://github.com/MobileByteLabs/worker-kmp/wiki/single-api-guide for full reference.
 */
@WorkerKmpWorker(DataSyncWorker::class, tags = [SYNC_TAG])
@WorkerKmpWorker(NotificationWorker::class)
@WorkerKmpWorker(
    DraftDrainWorker::class,
    tags = [WorkerTags.DRAFT_TAG, "every:15m", "net:connected"],
)
public fun workerDeclarations(): Unit = Unit
