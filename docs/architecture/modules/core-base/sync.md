# `core-base/sync`

> **Layer:** core-base — framework-shared; generators CONSUME, never write
> **Corpus surface:** `CORE_BASE_SYNC.md`

## Purpose

The **demo-agnostic, plural scheduling layer** — a thin, white-label façade over the worker-kmp
single-API that consumer modules use to schedule background/foreground work + local notifications, and
to drive a global sync affordance over ANY NUMBER of sync workers. It references no concrete worker.
Relocated here from the former top-level `sync/` module so it follows the `core-base/X → core/X`
convention. **Consumers never depend on this module directly** — `core/sync` re-exports it (`api`), and
forks + feature modules depend on `core/sync` only (encapsulation; same as `core/data` over `core-base/data`).

## Contract

- **`WorkScheduler`** (interface) + **`DefaultWorkScheduler`** — the generic scheduling surface, a façade
  over worker-kmp's `WorkManager` so consumers never import `io.github.mobilebytelabs.worker.*`:
  `scheduleNotification` / `schedulePeriodicNotification` (the framework `NotificationWorker`),
  `enqueueUniqueData<T>` / `schedulePeriodicData<T>` (schedule ANY worker by type + unique name — this is
  how a fork schedules a specific sync worker), `observeWork` / `cancelWork` / `cancelWorkByTag`. It
  references no concrete worker — there is no singular "data sync" method.
- **`SyncManager`** (interface) + **`DefaultSyncManager`** — the global, PLURAL sync affordance over the
  `SYNC_TAG` worker group: `isSyncing` = `WorkManager.isAnyWorkActiveByTag("sync")` (true while ANY
  `sync`-tagged worker is active), `requestSync()` = `WorkManager.enqueueAllByTag("sync", registry)`
  (enqueues EVERY `sync`-tagged worker). Takes the single `WorkerRegistry` worker-kmp loads into Koin +
  `DispatcherManager.appScope`. Any number of sync workers participate; none is named.
- **`NotificationWorker`** (`CoroutineWorker`) + **`SyncNotifier`** — local notifications via KMPNotifier
  `localNotifier`; `initSyncNotifier()` + per-platform `syncNotifierConfiguration()` actuals.
- **`SyncTypes`** — the sync-owned value types (so consumers avoid worker-kmp types): `WorkMode`,
  `WorkHandle`, `WorkStatus`, `WorkConstraints`/`WorkNetwork`, `NotificationContent`, `UniqueWorkPolicy`,
  the `NOTIFICATION_WORK_NAME_PREFIX` constant, and **`SYNC_TAG`** (`"sync"`) — the single source of truth
  for the tag that marks a data-sync worker.
- **`SyncModule`** (Koin) — binds `WorkScheduler` + `SyncManager`. Requires `WorkManager` + `WorkerRegistry`
  (wired by `WorkerKmpAuto.install()` from the `@WorkerKmpWorker` sites in `cmp-shared`) and
  `DispatcherManager` (`core-base/common`'s `CommonModule`) — all already in `KoinModules.allModules`.

Framework-shared and **READ-ONLY to generators** (D9). A change here is a TEMPLATE change and flows upstream
as a draft PR (RULE-TEMPLATE-MODULE-FIX-UPSTREAM-001). The sync *contracts* (`Synchronizer` / `Syncable` /
`NetworkChange`) deliberately stay in `core-base/data` — they are the data-sync contract `core/data`
repositories implement, not a scheduling concern.
