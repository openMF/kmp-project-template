# `core/sync`

> **Layer:** core — project/fork seam; generators MAY write here
> **Corpus surface:** `CORE_SYNC.md`

## Purpose

The **fork seam for data sync** — the project-owned half of the two-tier sync split. It holds the
demo `DataSyncWorker` and the one binding that tells the demo-agnostic `core-base/sync` scheduler WHICH
worker is the data-sync worker. This is where a fork customizes sync: swap the demo worker for its own,
register that worker's class-name, and `WorkScheduler.enqueueDataSync()` / `SyncManager.requestSync()`
drive it unchanged. Mirrors the `core-base/store` → `core/store` (`ForkScreenStateDefaults`) seam pattern.

## Contract

- **`DataSyncWorker`** — the template's demo data-sync worker. Implements `Synchronizer` (from
  `core-base/data`) so its two `Syncable` collaborators (`CurrencyRepository`, `MacroIndicatorsRepository`
  from `core/data`) read/write `ChangeListVersions` through it; persists via `SyncStatePersister`
  (`core-base/datastore`). `awaitAll` shape = partial failure is full failure → `WorkResult.retry()`.
  Registered for instantiation by the `@WorkerKmpWorkers` declaration in `cmp-shared` (not bound here).
- **`ForkSyncModule`** (Koin `Module`) — binds `DataSyncWorkerClass("DataSyncWorker")`, registering the
  worker's class-name with the template-owned `core-base/sync` scheduler. **This is the fork-customization
  point** (named like `core/store`'s `ForkStoreModule`): a fork replaces the worker class + this registered
  name with its own data-sync worker. Aggregated into the app graph via `KoinModules.allModules`.

A fork adds its own data-sync worker by (1) writing the worker here (or in a feature module), (2) adding it
to `cmp-shared`'s `@WorkerKmpWorkers`, and (3) binding its class-name via `DataSyncWorkerClass`. No change
to `core-base/sync` is needed — that is the point of the two-tier split.
