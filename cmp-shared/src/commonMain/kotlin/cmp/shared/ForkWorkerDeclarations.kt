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
 * **Preferred (worker-kmp 4.0.15+): self-annotate in the worker's OWN module.** The worker-app Gradle
 * plugin applied on `cmp-shared` aggregates every `@WorkerKmp`-annotated worker CROSS-module from the
 * dependency closure into the single `WorkerRegistry` — the same "annotate-and-done" symmetry
 * `@FeatureDestination` already gives. So a fork's worker needs NO entry here at all: just annotate the
 * class in the module where it lives (a feature module, `core/sync`, …):
 * ```
 * @io.github.mobilebytelabs.worker.app.WorkerKmp(tags = [SYNC_TAG])
 * public class MyFeatureSyncWorker(ctx: WorkerContext, repo: MyRepo) : CoroutineWorker(ctx) { … }
 * ```
 * The template's own base workers register exactly this way (DataSyncWorker + DraftDrainWorker in
 * `core/sync`, NotificationWorker in `core-base/sync`). `cmp-shared` carries NO worker-app annotation of its
 * own: worker-kmp 4.0.16 synthesizes the registration-only codegen model from the cross-module scan when KSP
 * emits none, so `WorkerKmpAuto` generates from the scanned `@WorkerKmp` workers alone — no central anchor,
 * nothing a fork edits.
 *
 * **This seam** stays for the explicit path: if a fork prefers to list a worker centrally (e.g. a worker in
 * a module that cannot take the annotations dep), register it HERE with `@WorkerKmpWorker` (repeatable — one
 * per worker); the plugin resolves the class cross-module and merges it alongside the self-annotated set:
 * ```
 * @io.github.mobilebytelabs.worker.app.WorkerKmpWorker(MyWorker::class, tags = [SYNC_TAG])
 * public fun forkWorkerDeclarations(): Unit = Unit
 * ```
 * This file is `owner: fork` in customization-surface.yaml, so a `sync-dirs` / `white-label-doctor`
 * template sync NEVER overwrites it while it full-copies the template infra.
 *
 * Tags either way (all in `WorkerTags`): `SYNC_TAG` (`kpt.core.base.sync.SYNC_TAG`) joins the global sync
 * group (`SyncManager.isSyncing` / `requestSync()`); `WorkerTags.DRAFT_TAG` joins the write-side draft-drain
 * group (`DraftSyncManager.isDraining` / `drainNow()`); omit the tag for a non-sync worker (e.g. a one-off
 * notification). A worker becomes PERIODIC — auto-scheduled at app start by `WorkerBootstrap`, no scheduling
 * code — by adding `every:<dur>` (plus optional `net:connected`/`charge`). So a scheduled offline-draft
 * drain is just a tagged class:
 * ```
 * @io.github.mobilebytelabs.worker.app.WorkerKmp(tags = [DRAFT_TAG, "every:15m", "net:connected"])
 * public class ReceiptDraftDrainWorker(ctx: WorkerContext, outbox: ReceiptOutbox) : CoroutineWorker(ctx) { … }
 * ```
 * For a one-off from anywhere, skip the registry entirely: `enqueueWorkerNow<MyWorker>()` (`WorkerUtils.kt`).
 *
 * Leave it un-annotated (as shipped) when the fork adds its workers via `@WorkerKmp` in their own modules (or
 * has none) — the plugin finds nothing extra here and uses the aggregated set. The declaration itself is a
 * no-op anchor keeping this a valid seam file.
 */
public fun forkWorkerDeclarations(): Unit = Unit
