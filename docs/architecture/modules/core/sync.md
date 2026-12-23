# `core/sync`

> **Layer:** core — project/fork seam; generators MAY write here
> **Corpus surface:** `CORE_SYNC.md`

## Purpose

The **fork-consumer tier for sync** and the single sync entry point. It holds the demo `DataSyncWorker`,
the template's default `DraftDrainWorker`, and **re-exports the template-owned `core-base/sync`** (`api`),
so forks + feature modules depend on `core/sync` only and never on `core-base/sync` directly
(encapsulation; mirrors `core/data` over `core-base/data`). This is where a fork customizes data sync —
write a worker here (or in a feature module) and it joins the sync group by its tag, with no change to
`core-base/sync`.

## Contract

- **`api(core-base/sync)`** — re-exports the whole scheduling surface (`WorkScheduler`, `SyncManager`,
  `SyncTypes`, `SYNC_TAG`, `NotificationWorker`). Consumers reach it through `core/sync`.
- **`DataSyncWorker`** — the template's single data-sync worker, **empty of any concrete repository**.
  Implements `Synchronizer` (`core-base/data`) and resolves EVERY `Syncable` bound in Koin at runtime —
  `KoinPlatform.getKoin().getAll<Syncable>()` — running each against `this` (the same runtime-discovery
  shape `DraftDrainWorker` uses for `OfflineSubmitSyncer`). Its only ctor param is `SyncStatePersister`
  (`core-base/datastore`); there are **no demo markers and no repo params** to strip. `awaitAll` shape =
  partial failure is full failure → `WorkResult.retry()`; with no `Syncable` bound (the stripped demo) the
  run is a no-op `WorkResult.success()`. It **self-registers** via `@WorkerKmp(tags = [SYNC_TAG])` on the
  class in THIS module (worker-kmp 4.0.15 cross-module aggregation), so it joins `SyncManager`'s `sync`
  group with no edit at the app shell. The demo's `CurrencyRepository` + `MacroIndicatorsRepository` join
  the group by binding themselves as `Syncable` — `@RepositoryBinding(binds = X::class, alsoBinds =
  [Syncable::class])` (the `data-ksp` generator emits the Koin `.binds(Syncable::class)`).

- **`DraftDrainWorker`** — the template's default, always-registered OFFLINE-DRAFT drain worker: the
  SCHEDULED counterpart to the connectivity-edge `OfflineSubmitSyncer` coroutine (`core-base/store`).
  Self-registers via `@WorkerKmp(tags = [WorkerTags.DRAFT_TAG, "every:15m", "net:connected"])` on the class
  in THIS module (cross-module aggregation — the worker-app plugin resolves the qualified `WorkerTags.DRAFT_TAG`
  const over the scanned closure, the `every:`/`net:` literals pass through verbatim), so
  `WorkerBootstrap` auto-schedules it at app start and the OS drains pending drafts in the background
  **even when the app process is dead** — the gap the live `OfflineSubmitSyncer.start` loop (app-alive
  only) cannot cover. It holds no per-form logic: it resolves EVERY `OfflineSubmitSyncer` bound in Koin
  (one per feature's `@DataProvider(createdAtStart = true)` syncer) and calls `drainOnce()` on each, so a
  fork makes a new form's drafts background-syncable just by adding that `@DataProvider` syncer beside its
  repository — no new worker, no edit here. Returns `WorkResult.retry()` when any outbox could not be
  fully drained (`DrainResult.Incomplete`), `WorkResult.success()` once all are drained; with no syncers
  bound (the stripped demo) it is a no-op success. This is why `core/sync` takes an
  `implementation(core-base/store)` dependency (the only consumer of `OfflineSubmitSyncer` + `DrainResult`
  — `implementation`, not `api`, as the worker's public constructor exposes only `WorkerContext`).

**How a fork adds data to the sync (the common path — no new worker):** make the repository a `Syncable`
(implement `syncWith(synchronizer)`) and bind it as one — `@RepositoryBinding(binds = MyRepository::class,
alsoBinds = [Syncable::class])` on the impl. `DataSyncWorker` discovers it through `getAll<Syncable>()` and
runs it the next time the `sync` group fires. No new worker, no app-shell edit, no central list.

**How a fork adds a dedicated sync worker** (a distinct `CoroutineWorker` with its own schedule): write the
worker, then annotate the class `@WorkerKmp(tags = [SYNC_TAG])` in its OWN module (worker-kmp 4.0.15
cross-module aggregation — the worker-app plugin on `cmp-shared` scans the dependency closure and picks it up
with ZERO app-shell edit; the module just needs `implementation(libs.worker.app.annotations)` to carry the
annotation). The `sync` tag makes `SyncManager.isSyncing` / `requestSync()` cover it automatically — no
template binding, no per-worker central list, and no anchor in `cmp-shared` at all (worker-kmp 4.0.16
synthesizes the registration-only codegen model from the cross-module scan when KSP emits none, so
`WorkerKmpAuto` generates from the self-annotated workers alone). A fork that prefers to list a worker
centrally may add one `@WorkerKmpWorker(MyWorker::class, tags = [SYNC_TAG])` line in the fork seam
`ForkWorkerDeclarations.kt` (never the template's files); both paths are aggregated and deduped.
