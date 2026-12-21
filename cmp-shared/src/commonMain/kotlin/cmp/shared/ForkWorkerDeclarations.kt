/*
 * Copyright 2025 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package cmp.shared

/**
 * ForkWorkerDeclarations — the FORK-OWNED white-label seam for a fork's own background workers.
 *
 * The worker-kmp KSP processor scans cmp-shared/commonMain for EVERY registration site and aggregates
 * them with the template's base workers (see [workerDeclarations] in WorkerDeclarations.kt). So declare
 * YOUR fork's workers HERE — never edit the template WorkerDeclarations.kt. This file is `owner: fork`
 * in customization-surface.yaml, so a `sync-dirs` / `white-label-doctor` template sync NEVER overwrites
 * it while it full-copies the template infra.
 *
 * Register fork workers with `@WorkerKmpWorker` (repeatable — one per worker). The KSP resolves the class
 * CROSS-module, so the worker can live in any module `cmp-shared` depends on (a feature module, `core/sync`, …):
 * ```
 * @io.github.mobilebytelabs.worker.app.WorkerKmpWorker(MyFeatureSyncWorker::class, tags = [SYNC_TAG])
 * @io.github.mobilebytelabs.worker.app.WorkerKmpWorker(MyOneOffWorker::class)
 * public fun forkWorkerDeclarations(): Unit = Unit
 * ```
 * The `tags = [SYNC_TAG]` (import `kpt.core.base.sync.SYNC_TAG`) is what makes a worker join the global
 * sync group — `SyncManager.isSyncing` / `requestSync()` then cover it automatically, with no DI binding.
 * Omit the tag for a worker that is not a data sync (e.g. a one-off notification). Equivalently, a worker
 * in a module that runs the worker-app KSP can self-register with `@WorkerKmp(tags = ["sync"])` on the class.
 *
 * Other tag groups + conventions (all in `WorkerTags`): `WorkerTags.DRAFT_TAG` joins the write-side
 * draft-drain group (`DraftSyncManager.isDraining` / `drainNow()`); and a worker becomes PERIODIC — scheduled
 * automatically at app start by `WorkerBootstrap`, no scheduling code — by adding `every:<dur>` (plus optional
 * `net:connected`/`charge`). So a scheduled offline-draft drain is just a tagged class:
 * ```
 * @io.github.mobilebytelabs.worker.app.WorkerKmp(tags = [DRAFT_TAG, "every:15m", "net:connected"])
 * public class ReceiptDraftDrainWorker(ctx: WorkerContext, outbox: ReceiptOutbox) : CoroutineWorker(ctx) { … }
 * ```
 * For a one-off from anywhere, skip the registry entirely: `enqueueWorkerNow<MyWorker>()` (`WorkerUtils.kt`).
 *
 * Leave it un-annotated (as shipped) when the fork has no extra workers — the KSP finds nothing to add and
 * uses the template's base worker set. The declaration itself is a no-op anchor keeping this a valid seam file.
 */
public fun forkWorkerDeclarations(): Unit = Unit
