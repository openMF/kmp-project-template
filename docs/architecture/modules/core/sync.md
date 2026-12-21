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
- **`DataSyncWorker`** — the template's demo data-sync worker. Implements `Synchronizer` (`core-base/data`)
  so its `Syncable` collaborators (`CurrencyRepository`, `MacroIndicatorsRepository` from `core/data`)
  read/write `ChangeListVersions` through it; persists via `SyncStatePersister` (`core-base/datastore`).
  `awaitAll` shape = partial failure is full failure → `WorkResult.retry()`. It is registered + tagged at
  the `cmp-shared` aggregation site via `@WorkerKmpWorker(DataSyncWorker::class, tags = [SYNC_TAG])`, so it
  joins `SyncManager`'s `sync` group. No per-worker Koin binding exists — worker-kmp's registry + factory
  handle registration.

- **`DraftDrainWorker`** — the template's default, always-registered OFFLINE-DRAFT drain worker: the
  SCHEDULED counterpart to the connectivity-edge `OfflineSubmitSyncer` coroutine (`core-base/store`).
  Registered at the `cmp-shared` site with `tags = [DRAFT_TAG, "every:15m", "net:connected"]`, so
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

**How a fork adds a sync worker** (any number): write the `CoroutineWorker`, then either annotate the class
`@WorkerKmp(tags = ["sync"])` in its own module, OR add one `@WorkerKmpWorker(MyWorker::class, tags = ["sync"])`
line at the `cmp-shared` site. Either carries the `sync` tag, so `SyncManager.isSyncing` / `requestSync()`
pick it up automatically — and there is no template binding to edit.
