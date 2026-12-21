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
- **`DraftSyncManager`** (interface) + **`DefaultDraftSyncManager`** — the write-side twin of `SyncManager`,
  the global PLURAL affordance over the `WorkerTags.DRAFT_TAG` worker group: `isDraining` =
  `WorkManager.isAnyWorkActiveByTag("draft")`, `drainNow()` = `WorkManager.enqueueAllByTag("draft", registry)`.
  Covers any number of `@WorkerKmp(tags = [DRAFT_TAG, …])` draft-drain workers (which also get declarative
  periodic scheduling + constraint-gating via the `every:`/`net:` tags) — the template ships one by default,
  `DraftDrainWorker` (`core/sync`, self-registered via `@WorkerKmp(tags = [WorkerTags.DRAFT_TAG, "every:15m",
  "net:connected"])` on the class — worker-kmp 4.0.15 cross-module aggregation; worker-kmp 4.0.16 synthesizes
  the registration-only codegen model from the scan so cmp-shared needs no anchor at all), which
  drains every Koin-bound `OfflineSubmitSyncer` so a fork's new form drafts
  background-sync with no new worker. It does NOT drive the connectivity-edge
  `OfflineSubmitSyncer` (`core-base/store/submit`) — that coroutine-based outbox path is unchanged and observed
  via `DraftInventory`. Two mechanisms, each for its job: worker drain for scheduled/bulk/constraint-bound
  replay; `OfflineSubmitSyncer` for instant reconnect-edge per-form retry.
- **`NotificationWorker`** (`CoroutineWorker`) + **`SyncNotifier`** — local notifications via KMPNotifier
  `localNotifier`; `initSyncNotifier()` + per-platform `syncNotifierConfiguration()` actuals.
- **`Notifier`** (interface) + **`DefaultNotifier`** — the discoverable local-notification façade over
  `WorkScheduler`, the notification-side twin of `SyncManager`: `notifyNow` (immediate, foreground),
  `scheduleAfter` (one-shot after a delay), `schedulePeriodic` (repeating, UPDATE-in-place by `uniqueName`),
  `cancel` (by that name). A consumer hands it title + body and picks when; it builds `NotificationContent`
  and drives the framework `NotificationWorker`, so a feature never names worker classes or imports
  worker-kmp. The inject-nothing `WorkerUtils.notifyNow(title, body)` top-level fires one from anywhere.
  (The Android channel is configured once at init in `syncNotifierConfiguration()`; `channelId` is advisory
  on the current KMPNotifier backend — see `NotificationContent.channelId`.)
- **`SyncTypes`** — the sync-owned value types (so consumers avoid worker-kmp types): `WorkMode`,
  `WorkHandle`, `WorkStatus`, `WorkConstraints`/`WorkNetwork`, `NotificationContent`, `UniqueWorkPolicy`,
  the `NOTIFICATION_WORK_NAME_PREFIX` constant, and **`SYNC_TAG`** (`"sync"`) — the single source of truth
  for the tag that marks a data-sync worker.
- **`WorkerTags`** + **`PeriodicSpec`** (`WorkerTags.kt`) — the worker tag TAXONOMY and the declarative
  periodic-schedule convention. Three group tags: `SYNC_TAG` (`"sync"`, read sync — `SyncManager`),
  `WorkerTags.DRAFT_TAG` (`"draft"`, write-side offline-draft drain), `WorkerTags.NOTIFY_TAG` (`"notify"`,
  notifications). A worker declares a repeating schedule by ADDING convention tags, not by writing scheduling
  code: `every:<dur>` (`15m`/`6h`/`1d`/`30s` — the sole marker that makes a worker periodic), `net:<kind>`
  (`any`/`connected`/`unmetered`, default `connected`), `charge` (hold until charging). `PeriodicSpec.fromTags`
  parses them; a missing/malformed `every:` tag yields `null` (never silently scheduled).
- **`WorkerBootstrap`** (`infra/WorkerBootstrap.kt`) — at app start, walks the `WorkerRegistry` and
  auto-schedules every worker whose tags parse to a `PeriodicSpec` (i.e. carries an `every:` tag) via
  `WorkScheduler.schedulePeriodicData`. Bound as a `single` in `SyncModule`, `start()`ed from `cmp-shared`'s
  `initKoin()` right after `WorkerKmpAuto.install()`. Idempotent (UPDATE policy) → safe on every launch; a
  worker with no `every:` tag is untouched. **This is the "periodic is auto-injected, you write no scheduling
  code" half** — the counterpart to the one-time utilities below.
- **`WorkerUtils.kt`** — inject-nothing, call-from-anywhere helpers: `enqueueWorkerNow<W>()` (fire a one-shot
  worker, de-duped by class name) and `requestSync()` (kick the whole `SYNC_TAG` group). They resolve their
  collaborators from the started global Koin, so a ViewModel / use-case / click handler fires a worker with no
  constructor param and no `koinInject()`. Fire-and-forget only — use the injected `WorkScheduler` to observe
  or cancel.
- **`SyncModule`** (Koin) — binds `WorkScheduler` + `SyncManager` + `WorkerBootstrap`. Requires `WorkManager` +
  `WorkerRegistry` (wired by `WorkerKmpAuto.install()`, which the worker-app plugin on `cmp-shared` generates
  by aggregating every `@WorkerKmp` worker cross-module — worker-kmp 4.0.15) and
  `DispatcherManager` (`core-base/common`'s `CommonModule`) — all already in `KoinModules.allModules`.

Framework-shared and **READ-ONLY to generators** (D9). A change here is a TEMPLATE change and flows upstream
as a draft PR (RULE-TEMPLATE-MODULE-FIX-UPSTREAM-001). The sync *contracts* (`Synchronizer` / `Syncable` /
`NetworkChange`) deliberately stay in `core-base/data` — they are the data-sync contract `core/data`
repositories implement, not a scheduling concern.
