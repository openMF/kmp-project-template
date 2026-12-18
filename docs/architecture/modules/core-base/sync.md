# `core-base/sync`

> **Layer:** core-base — framework-shared; generators CONSUME, never write
> **Corpus surface:** `CORE_BASE_SYNC.md`

## Purpose

The **demo-agnostic scheduling layer**. A thin, white-label façade over the worker-kmp single-API
that every consumer module (`feature/loans`, `feature/bills`, …) uses to schedule background/foreground
data sync + local notifications — without ever importing `io.github.mobilebytelabs.worker.*` directly.
It knows nothing about any specific worker: it schedules "the data-sync worker" by its registered
class-NAME, which the fork supplies (see `core/sync`). Relocated here from the former top-level `sync/`
module so it follows the `core-base/X → core/X` convention (framework primitive vs. fork seam).

## Contract

- **`WorkScheduler`** (interface) + **`DefaultWorkScheduler`** — the single scheduling API surface.
  `enqueueDataSync()` schedules the data-sync worker by name (`dataSyncWorkerClassName`, injected via
  `DataSyncWorkerClass`), so **no demo/fork worker type is referenced from core-base**. `scheduleNotification`
  / `schedulePeriodicNotification` enqueue the framework `NotificationWorker`. `enqueueUniqueData` /
  `schedulePeriodicData` schedule any worker by class-name. `observeWork` / `cancelWork` / `cancelWorkByTag`
  round out the surface. Reified `enqueueUniqueData<T>` / `schedulePeriodicData<T>` are commonMain helpers.
- **`SyncManager`** (interface) + **`DefaultSyncManager`** — the global sync-status façade. `isSyncing`
  delegates to worker-kmp's `UniqueWorkObserver.isRunning(DATA_SYNC_WORK_NAME)` (bound by the included
  `SyncObserverKoinModule` — one commonMain impl for Android / iOS / Desktop / Web, real wasmJs observation
  as of worker-kmp ≥ the web-parity release); `requestSync()` enqueues one `enqueueDataSync()` on
  `DispatcherManager.appScope`.
- **`NotificationWorker`** — one-shot local notification worker (renders via KMPNotifier `localNotifier`);
  **`SyncNotifier`** — `initSyncNotifier()` + per-platform `syncNotifierConfiguration()` actuals
  (android/desktop/ios/js/wasmJs).
- **`SyncTypes`** — the sync-owned value types so consumers never import worker-kmp types: `WorkMode`,
  `WorkHandle`, `WorkStatus`, `WorkConstraints`/`WorkNetwork`, `NotificationContent`, `UniqueWorkPolicy`,
  the `DATA_SYNC_WORK_NAME` / `NOTIFICATION_WORK_NAME_PREFIX` constants, and **`DataSyncWorkerClass`** (the
  fork-supplied data-sync worker class-name holder).
- **`SyncModule`** (Koin `Module`) — binds `WorkScheduler` (reading the optional `DataSyncWorkerClass`),
  `SyncManager`, and includes `SyncObserverKoinModule`. Requires the host to have wired `WorkManager` via
  `WorkerKmpAuto.install()` and `DispatcherManager` from `core-base/common`'s `CommonModule`.

Framework-shared and **READ-ONLY to generators** (D9) — re-declaring any of this in `core/**` is the
duplicate-the-framework defect. A change here is a TEMPLATE change and flows upstream as a draft PR
(RULE-TEMPLATE-MODULE-FIX-UPSTREAM-001), never a local fix. The sync *contracts* (`Synchronizer` /
`Syncable` / `NetworkChange`) deliberately stay in `core-base/data` — they are the data-sync contract that
`core/data` repositories implement, not a scheduling concern.
