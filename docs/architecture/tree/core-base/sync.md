# `core-base/sync`

> **Layer:** core-base — framework-shared; generators CONSUME, never write
> **Corpus surface:** `CORE_BASE_SYNC.md`
> **Measured:** 15 Kotlin files, 2 test files

## Principal types

`DataSyncWorkerClass`, `DefaultSyncManager`, `DefaultWorkScheduler`, `NotificationContent`, `NotificationWorker`, `SyncManager`, `UniqueWorkPolicy`, `WorkConstraints`, `WorkHandle`, `WorkMode`, `WorkNetwork`, `WorkScheduler`, `WorkStatus`

<!-- scaffold:end -->
## Contract

**No codegen contract.** Nothing in this module is declared by annotation, so
there is no aggregate to generate and no propagation target. The emission idiom
lives in the corpus surface `CORE_BASE_SYNC.md`, which is the authoritative instruction for
generators writing here.

## Instruction surface

`CORE_BASE_SYNC.md` in `training-layer/instructions/stream-first/latest/` is the generator-facing
instruction for this module. This guide is the architecture SoT; that surface is how
it reaches codegen. They are kept in step by `/kmp-project-template-retrain`
(STEP CONTRACT-SCAN).

<!-- api-docs:begin module=core-base/sync sha=fdd07b4129c7b2b41550537f992810dc77ba8988 -->
## API reference

_Generated from `core-base/sync` at tree `fdd07b4129c7` by `scripts/docs/api-docs-gen.sh`._
_Do not hand-edit inside this block — re-run the generator. Authored prose belongs outside it._

This module is **framework-shared and read-only to generators** (D9). Everything below is
something a feature CALLS; re-declaring one of these in `core/**` is the duplicate-the-
framework defect. A change here is a TEMPLATE change and flows upstream as a draft PR
(RULE-TEMPLATE-MODULE-FIX-UPSTREAM-001), never a local fix.

### `core-base/sync/src/commonMain/kotlin/kpt/core/base/sync/SyncTypes.kt`

```kotlin
public enum class WorkMode
```
Whether work runs as foreground (user-visible — notification + expedited quota request) or background (silent). On platforms other than Android the distinction collapses to a single execution mode — see `WorkScheduler` KDoc.

<details><summary>Used in the template — <code>feature/loans/src/commonMain/kotlin/kpt/feature/loans/LoanReminderUseCase.kt:64</code></summary>

```kotlin
            ),
            delay = delayFromNow,
            mode = WorkMode.Foreground,
        )
    }

    /** Pull-to-refresh handler. Returns the in-flight (or just-enqueued) data sync handle. */
```

</details>

```kotlin
public data class WorkHandle(
```
Reified result handle of a `WorkScheduler` call. Returned by all enqueue + schedule methods. The `uniqueName` is populated for unique-named enqueues (e.g. data sync); null for one-off notification scheduling.

<details><summary>Used in the template — <code>feature/loans/src/commonMain/kotlin/kpt/feature/loans/LoanReminderUseCase.kt:54</code></summary>

```kotlin
     *   past; otherwise the [WorkHandle] for the scheduled notification.
     */
    public suspend fun scheduleDueDateReminder(loan: Loan): WorkHandle? {
        val dueInstant = loan.nextDueDate.atStartOfDayIn(timeZone)
        val delayFromNow = dueInstant - now() - 1.days
        if (delayFromNow.isNegative()) return null
        return scheduler.scheduleNotification(
```

</details>

```kotlin
public enum class WorkStatus
```
Observable lifecycle state of an enqueued `WorkRequest`. Mirrors `WorkInfo.State` in worker-kmp; collapsed to the user-meaningful slice the `WorkScheduler.observeWork` caller cares about.

<details><summary>Used in the template — <code>feature/loans/src/commonTest/kotlin/kpt/feature/loans/LoanReminderUseCaseTest.kt:69</code></summary>

```kotlin
        }

        override fun observeWork(handle: WorkHandle): Flow<WorkStatus> = flowOf(WorkStatus.Pending)
        override suspend fun cancelWork(handle: WorkHandle) = Unit
        override suspend fun cancelWorkByTag(tag: String) = Unit

        override suspend fun enqueueUniqueData(
```

</details>

```kotlin
public data class NotificationContent(
```
Content for a one-off notification scheduled via `WorkScheduler.scheduleNotification`.

<details><summary>Used in the template — <code>feature/bills/src/commonMain/kotlin/kpt/feature/bills/notification/BillNotificationGateway.kt:57</code></summary>

```kotlin
        if (delayMs <= 0L) return
        workScheduler.scheduleNotification(
            content = NotificationContent(
                title = bill.title,
                body = bill.body,
                channelId = CHANNEL_ID,
            ),
```

</details>

```kotlin
public enum class WorkNetwork
```
The network precondition a scheduled data-work unit must meet before the platform runs it. A sync/-owned enum so consumers never import worker-kmp's `NetworkType` — `kpt.core.base.sync.infra.DefaultWorkScheduler` maps it across.

<details><summary>Used in the template — <code>core-base/sync/src/commonMain/kotlin/kpt/core/base/sync/infra/DefaultWorkScheduler.kt:217</code></summary>

```kotlin
    setRequiredNetworkType(
        when (network) {
            WorkNetwork.ANY -> NetworkType.NOT_REQUIRED
            WorkNetwork.CONNECTED -> NetworkType.CONNECTED
            WorkNetwork.UNMETERED -> NetworkType.UNMETERED
        },
    )
```

</details>

```kotlin
public data class WorkConstraints(
```
Preconditions a scheduled data-work unit must meet before the platform runs it.

<details><summary>Used in the template — <code>feature/loans/src/commonTest/kotlin/kpt/feature/loans/LoanReminderUseCaseTest.kt:76</code></summary>

```kotlin
            workerClassName: String,
            uniqueName: String,
            constraints: WorkConstraints,
            input: Map<String, Any?>,
            policy: UniqueWorkPolicy,
            tags: List<String>,
        ): WorkHandle = WorkHandle(id = fixedId, uniqueName = uniqueName)
```

</details>

```kotlin
public enum class UniqueWorkPolicy
```
What to do when a one-shot UNIQUE data-work is enqueued while one under the same name is pending.

<details><summary>Used in the template — <code>feature/loans/src/commonTest/kotlin/kpt/feature/loans/LoanReminderUseCaseTest.kt:78</code></summary>

```kotlin
            constraints: WorkConstraints,
            input: Map<String, Any?>,
            policy: UniqueWorkPolicy,
            tags: List<String>,
        ): WorkHandle = WorkHandle(id = fixedId, uniqueName = uniqueName)

        override suspend fun schedulePeriodicData(
```

</details>

```kotlin
public data class DataSyncWorkerClass(val value: String)
```
The simple class-NAME of the fork's data-sync worker — the key worker-kmp resolves a worker by.

<details><summary>Used in the template — <code>core/sync/src/commonMain/kotlin/kpt/core/sync/di/SyncDemoModule.kt:28</code></summary>

```kotlin
 */
public val SyncDemoModule = module {
    single { DataSyncWorkerClass(value = "DataSyncWorker") }
}
```

</details>

### `core-base/sync/src/commonMain/kotlin/kpt/core/base/sync/WorkScheduler.kt`

```kotlin
public interface WorkScheduler
```
Koin-injectable façade over worker-kmp's `WorkManager` — the **single API surface** every consumer module (feature/loans, feature/bills, …) uses to schedule data sync + notifications.

<details><summary>Example</summary>

```kotlin
class LoanReminderUseCase(private val scheduler: WorkScheduler) {
    fun scheduleDueDateReminder(loan: Loan) {
        scheduler.scheduleNotification(
            NotificationContent("Loan payment due", "Loan #${loan.id}"),
            delay = (loan.dueAt - now()) - 1.days,
            mode = WorkMode.Foreground,
        )
    }
    fun refreshLoans() = scheduler.enqueueDataSync(mode = WorkMode.Background)
}
```

</details>

<details><summary>Used in the template — <code>feature/bills/src/commonMain/kotlin/kpt/feature/bills/notification/BillNotificationGateway.kt:48</code></summary>

```kotlin
 */
class BillNotificationGatewayImpl(
    private val workScheduler: WorkScheduler,
) : BillNotificationGateway {

    @OptIn(ExperimentalTime::class)
    override suspend fun schedule(bill: BillReminderSchedule) {
```

</details>

- `public suspend fun enqueueDataSync(mode: WorkMode = WorkMode.Background): WorkHandle` — Enqueue a one-shot data sync (fans out the in-process `List<Syncable>` via the `DataSyncWorker`'s explicit awaitAll). Unique-named `DATA_SYNC_WORK_NAME` under KEEP policy so re-invocations don't pile up.
- `public suspend fun scheduleNotification(` — Schedule a one-shot notification. The `NotificationWorker` posts the notification via the multiplatform KMPNotifier `localNotifier` (see `SyncNotifier.kt`).
- `public suspend fun schedulePeriodicNotification(` — A notification that repeats every `interval` (a daily reminder, a weekly digest) until cancelled.
- `public fun observeWork(handle: WorkHandle): Flow<WorkStatus>` — Observe a previously-enqueued work unit. Emits a `WorkStatus` every time the underlying `WorkInfo` transitions.
- `public suspend fun cancelWork(handle: WorkHandle)` — Cancel a previously-enqueued work unit by handle.
- `public suspend fun cancelWorkByTag(tag: String)` — Cancel every enqueued work unit carrying `tag` (e.g. all bill-reminder notifications).
- `public suspend fun enqueueUniqueData(` — Enqueue a one-shot UNIQUE data-sync worker — `workerClassName` is a `CoroutineWorker` subclass's simple name, the identifier worker-kmp resolves a worker by. Prefer the reified `enqueueUniqueData` overload, which fills it from the type.
- `public suspend fun schedulePeriodicData(` — Schedule a UNIQUE PERIODIC data-sync worker `workerClassName` every `interval`, UPDATE-ing the existing schedule in place — so calling this on every app start neither resets the period nor stacks duplicates.

### `core-base/sync/src/commonMain/kotlin/kpt/core/base/sync/di/SyncModule.kt`

```kotlin
public val SyncModule = module
```
Framework Koin module for `core-base/sync` — the demo-agnostic scheduling layer. Worker-kmp single-API migration (v4.0.0): - The 4 per-platform `expect/actual provideSyncManager(...)` files are gone.

### `core-base/sync/src/commonMain/kotlin/kpt/core/base/sync/infra/DefaultSyncManager.kt`

```kotlin
public class DefaultSyncManager(
```
The one commonMain `SyncManager` — a thin template-owned façade over the worker-kmp single-API surface, bound once in `kpt.core.base.sync.di.SyncModule`. No per-platform actuals: the cross-platform behavior (incl.

<details><summary>Used in the template — <code>core-base/sync/src/commonMain/kotlin/kpt/core/base/sync/di/SyncModule.kt:51</code></summary>

```kotlin
    }
    single<SyncManager> {
        DefaultSyncManager(
            workScheduler = get(),
            uniqueWorkObserver = get(),
            scope = get<DispatcherManager>().appScope,
        )
```

</details>

### `core-base/sync/src/commonMain/kotlin/kpt/core/base/sync/infra/DefaultWorkScheduler.kt`

```kotlin
public class DefaultWorkScheduler(
```
Default `WorkScheduler` — thin façade over worker-kmp's `WorkManager`. Encodes the project's policies: - Data sync is unique-named under `DATA_SYNC_WORK_NAME` with KEEP — silent no-op if a sync is already in flight.

<details><summary>Used in the template — <code>core-base/sync/src/commonMain/kotlin/kpt/core/base/sync/di/SyncModule.kt:45</code></summary>

```kotlin
    includes(SyncObserverKoinModule)
    single<WorkScheduler> {
        DefaultWorkScheduler(
            workManager = get<WorkManager>(),
            dataSyncWorkerClassName = getOrNull<DataSyncWorkerClass>()?.value,
        )
    }
```

</details>

### `core-base/sync/src/commonMain/kotlin/kpt/core/base/sync/infra/NotificationWorker.kt`

```kotlin
public class NotificationWorker(
```
One-shot notification worker. Reads `NotificationContent` from `inputData` + posts a local notification via `renderNotification` — backed by the multiplatform KMPNotifier library. See `initSyncNotifier` for the one-time setup.

<details><summary>Used in the template — <code>core-base/sync/src/commonMain/kotlin/kpt/core/base/sync/SyncTypes.kt:24</code></summary>

```kotlin
 * be in flight and each needs its own unique-work slot.
 */
public const val NOTIFICATION_WORK_NAME_PREFIX: String = "kpt.sync.NotificationWorker"

/**
 * Whether work runs as foreground (user-visible — notification + expedited
 * quota request) or background (silent). On platforms other than Android the
```

</details>

### `core-base/sync/src/commonMain/kotlin/kpt/core/base/sync/infra/SyncManager.kt`

```kotlin
interface SyncManager
```
Observer surface for the in-flight sync state. NiA-port. Single binary signal — `isSyncing` — collected by composables that want to surface "Refreshing…" indicators globally (typically the top app bar, the home dashboard hero, etc.).

<details><summary>Used in the template — <code>core-base/sync/src/commonMain/kotlin/kpt/core/base/sync/di/SyncModule.kt:50</code></summary>

```kotlin
        )
    }
    single<SyncManager> {
        DefaultSyncManager(
            workScheduler = get(),
            uniqueWorkObserver = get(),
            scope = get<DispatcherManager>().appScope,
```

</details>

- `val isSyncing: Flow<Boolean>` — Whether a sync is in flight — drives the refreshing affordance without each screen tracking it.
- `fun requestSync()` — Requests a sync. Advisory: the manager may coalesce it with one already running.

### `core-base/sync/src/commonMain/kotlin/kpt/core/base/sync/infra/SyncNotifier.kt`

```kotlin
public fun initSyncNotifier()
```
Local-notification support for the `sync/` module, backed by `KMPNotifier`(https://github.com/mirzemehdi/KMPNotifier) — a Kotlin Multiplatform notification library covering Android, iOS, Desktop and Web from commonMain.

---

_13 type(s), 12 function(s)/property(ies); 25 carry KDoc at source; 1 authored example(s); 13 live call site(s)._
<!-- api-docs:end -->
