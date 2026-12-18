# `core/sync`

> **Layer:** core — project/fork seam; generators MAY write here
> **Corpus surface:** `CORE_SYNC.md`

## Purpose

The **fork-consumer tier for sync** and the single sync entry point. It holds the demo `DataSyncWorker`
and **re-exports the template-owned `core-base/sync`** (`api`), so forks + feature modules depend on
`core/sync` only and never on `core-base/sync` directly (encapsulation; mirrors `core/data` over
`core-base/data`). This is where a fork customizes data sync — write a worker here (or in a feature
module) and it joins the sync group by its tag, with no change to `core-base/sync`.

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

**How a fork adds a sync worker** (any number): write the `CoroutineWorker`, then either annotate the class
`@WorkerKmp(tags = ["sync"])` in its own module, OR add one `@WorkerKmpWorker(MyWorker::class, tags = ["sync"])`
line at the `cmp-shared` site. Either carries the `sync` tag, so `SyncManager.isSyncing` / `requestSync()`
pick it up automatically — and there is no template binding to edit.
