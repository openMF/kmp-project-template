# `core/data`

> **Layer:** core — fork-owned; a codegen target
> **Corpus surface:** `CORE_DATA.md`
> **Measured:** 102 Kotlin files, 25 test files

## Codegen contracts owned here

| annotation | processor | generates |
|---|---|---|
| `@RepositoryBinding` | `data-ksp` | di/GeneratedRepositoryBindings |
| `@DataProvider` | `data-ksp` | di/GeneratedRepositoryBindings, config/AppOutboxQualifiers |
| `@FromStore` | `data-ksp` |  |
| `@FromQualifier` | `data-ksp` |  |

Declared in [`../../CONTRACT.yaml`](../../CONTRACT.yaml); that file is the machine-verified SoT and this table is its human projection.

## Principal types

`AccountRepository`, `AccountRepositoryImpl`, `AlertsRepository`, `AlertsRepositoryImpl`, `AmortizationCalcRepository`, `AmortizationCalcRepositoryImpl`, `AppLockController`, `AppLockGate`, `BillReminderRepository`, `BillReminderRepositoryImpl`, `BillReminderSubmitSyncer`, `BiometricHooks`, `BiometricOutcome`, `BudgetRepository`  …and 60 more

<!-- scaffold:end -->

## Notes

_Authored prose below this marker is preserved by the scaffolder._

**What this module is for.** The repository is the ONLY seam a ViewModel talks to. Each repository
owns one or more `Store`s from `core/store` and turns them into `ScreenDataStream<T>`s
(`store.asScreenStream(key, cacheKey = AppCacheKeys.X.LIST, scope, fetchPolicy)`, or
`asPagingScreenStream` for infinite lists); writes go THROUGH the store (`MutationGateway` /
`store.write`, the offline `MutableStore`'s write) — never a DAO write, never a DAO read beside a
stream (`vm-stream-idiom.sh` VS-4). The `Impl` is annotated `@RepositoryBinding` and `data-ksp`
generates its Koin binding; `RepositoryModule` carries zero domain imports so a template sync can
replace it. Bookkeepers for two-way stores are `@DataProvider` functions here, not in `core/store`.

**The shape of a repository, by read:** whole-list → `fun xsStream(scope): ScreenDataStream<List<X>>`
(`LoanRepository.loansStream`) · single key → `fun xDetailStream(id, scope)` (`loanDetailStream`) ·
dynamic key → `fun xStream(keyFlow: Flow<K>, scope)` (`CurrencyRepository.rateHistoryStream`) ·
paged → `PagingScreenStream<X>` (`CryptoRepository.coinMarketsStream`) · policy switch →
`spotRateStream(online = …)` (`FetchPolicy.NETWORK_ONLY` vs `CACHE_ONLY`). A derived figure (a total,
a count) is NOT a repository function — the ViewModel derives it with `mapContent` on the stream so it
can never disagree with the list rendered beside it.

**What happens above it.** The ViewModel EXPOSES the stream (deriving with `mapContent` /
`combineContent` / `combineScreenStreams` / `switchScreenStream`) and the screen hands it to
`ScreenContent(stream = …)`; nothing is re-wrapped in a `StateFlow` (`vm-stream-idiom.sh` VS-1..3).
Walkthrough: [`core/store-implementation.md`](store-implementation.md) · contract: [`core/data/CONSUMPTION.md`](../../../../core/data/CONSUMPTION.md).

<!-- api-docs:begin module=core/data sha=49b19f308c338e29499206d5cb3efe3f586ae7aa -->
## API reference

_Generated from `core/data` at tree `49b19f308c33` by `scripts/docs/api-docs-gen.sh`._
_Do not hand-edit inside this block — re-run the generator. Authored prose belongs outside it._

### `core/data/src/commonMain/kotlin/kpt/core/data/alerts/AlertsDataProviders.kt`

```kotlin
fun providePriceAlertOutbox(dao: DraftDao): SubmitOutbox<PriceAlert> =
```
Outbox for PriceAlert payloads — RoomSubmitOutbox writes to `framework_submit_drafts`.

```kotlin
fun providePriceAlertSubmitSyncer(
```
Eager: starts watching online events at Koin start and retries pending alerts on reconnect.

### `core/data/src/commonMain/kotlin/kpt/core/data/alerts/AlertsRepository.kt`

```kotlin
interface AlertsRepository
```
Repository for the Price Alerts feature. Read side: observable list of committed alerts (from the Store-backed `AlertsRepository.alertsStream`).

<details><summary>Used in the template — <code>feature/alerts/src/commonMain/kotlin/kpt/feature/alerts/ui/AlertCreateViewModel.kt:42</code></summary>

```kotlin
 */
class AlertCreateViewModel(
    private val repository: AlertsRepository,
    outbox: SubmitOutbox<PriceAlert>,
    private val clock: Clock = Clock.System,
) : BaseMutationViewModel<PriceAlert, PriceAlert>(
    MutationMode.Draft(
```

</details>

- `fun alertsStream(scope: CoroutineScope): ScreenDataStream<List<PriceAlert>>` — Reactive list of committed alerts as a Store5-backed `ScreenDataStream` (offline-local).
- `suspend fun submitAlert(alert: PriceAlert): PriceAlert` — Direct API submit — used by `DraftSubmitHandler`'s block parameter and by `OfflineSubmitSyncer` for reconnect retries. Throws on failure; the handler / syncer route the error to the outbox.
- `suspend fun deleteAlert(id: String)` — Delete by id.

### `core/data/src/commonMain/kotlin/kpt/core/data/applock/AppLockController.kt`

```kotlin
sealed interface PasscodeCheck
```
The outcome of a passcode entered on the lock screen or in Change passcode.

<details><summary>Used in the template — <code>feature/applock/src/commonMain/kotlin/kpt/feature/applock/ui/AppLockViewModel.kt:162</code></summary>

```kotlin
        viewModelScope.launch {
            when (val result = controller.check(entry)) {
                PasscodeCheck.Correct -> {
                    mutableStateFlow.value = state.copy(entered = 0, message = null)
                    onCorrect()
                }
                is PasscodeCheck.Wrong ->
```

</details>

```kotlin
sealed interface BiometricOutcome
```
The outcome of a biometric unlock attempt.

<details><summary>Used in the template — <code>feature/applock/src/commonMain/kotlin/kpt/feature/applock/ui/AppLockViewModel.kt:217</code></summary>

```kotlin
    private fun unlockWithBiometric(reason: String) = viewModelScope.launch {
        when (controller.unlockBiometric(reason)) {
            BiometricOutcome.Success -> unlocked()
            // u_bio_fail: a refused biometric is an attempt, and the pad takes over.
            BiometricOutcome.Rejected -> mutableStateFlow.value = state.copy(step = LockStep.Passcode)
            // The enrollment changed: the passcode first, then biometric is re-offered on the next unlock.
            BiometricOutcome.EnrollmentChanged ->
```

</details>

```kotlin
class BiometricHooks(
```
The platform's biometric facts the controller needs, resolved by the app shell (core/platform + the `core-base/security` authenticator) so neither the controller nor the feature touches a platform API.

<details><summary>Used in the template — <code>core/data/src/commonTest/kotlin/kpt/core/data/applock/AppLockControllerTest.kt:76</code></summary>

```kotlin
            store = prefs,
            policy = policy,
            biometric = BiometricHooks(BiometricMethod.FINGERPRINT, { false }, { false }, {}),
        )
    }

    private fun passcode(value: String) = SensitiveString.fromString(value)
```

</details>

```kotlin
class AppLockController(
```
The app lock's single seam over the TEMPLATE-MANAGED `core-base/security` primitives (feature appLock, business_logic `crud`): the `SecureVault` holds the passcode-wrapped data key, the `FailedAttemptTracker` keeps the persisted wrong-attempt ledger and runs the lockout ladder / wipe threshold, the `SecureAuthManager` is the one success entry (it resets the ledger and starts the security session), and the `SecureWiper` scrubs every credential buffer once the vault has seen it. This adapter translates their results into the UI's vocabulary and holds only the two non-secret prefs (`AppLockStore`: auto-lock timer + passcode length). Passcodes arrive as `SensitiveString`s and are closed here: nothing above this class keeps a credential after the check, and nothing in this class keeps one at all. `feature/applock` depends on THIS (a `core/` seam) for every vault operation; it reaches `core-base/security` directly only for the `SensitiveString` buffer type.

<details><summary>Used in the template — <code>feature/applock/src/commonMain/kotlin/kpt/feature/applock/ui/AppLockViewModel.kt:48</code></summary>

```kotlin
class AppLockViewModel(
    mode: LockMode,
    private val controller: AppLockController,
    private val gate: AppLockGate,
    account: AppLockAccount? = null,
) : BaseViewModel<AppLockState, AppLockEvent, AppLockAction>(
    initialState(mode, controller),
```

</details>

### `core/data/src/commonMain/kotlin/kpt/core/data/applock/AppLockGate.kt`

```kotlin
interface AppLockGate
```
How the app lock leaves — implemented by the app shell (`cmp-navigation`), which owns the root navigation and the security session (core-base/security `SessionManager` / `SecurityGate`). The feature only declares the intent.

<details><summary>Used in the template — <code>feature/applock/src/commonMain/kotlin/kpt/feature/applock/ui/AppLockViewModel.kt:49</code></summary>

```kotlin
    mode: LockMode,
    private val controller: AppLockController,
    private val gate: AppLockGate,
    account: AppLockAccount? = null,
) : BaseViewModel<AppLockState, AppLockEvent, AppLockAction>(
    initialState(mode, controller),
) {
```

</details>

- `fun setupDone()` — Setup finished (a passcode was created, biometric offered): go to Home and start the session.
- `fun unlocked()` — The vault was unlocked: resume the screen the user left and start the session.
- `fun restartSetup()` — The passcode was forgotten or too many attempts failed. The template vault was already reset (`AppLockController.reset`); start setup again. A fork with an account signs out here instead.

### `core/data/src/commonMain/kotlin/kpt/core/data/banking/BankingDataProviders.kt`

```kotlin
fun provideLoanOutbox(dao: DraftDao): SubmitOutbox<Loan> =
```
Banking's submit-path wiring, declared where the feature lives.

```kotlin
fun provideBillReminderOutbox(dao: DraftDao): SubmitOutbox<BillReminder> =
```
Offline outbox for bill-reminder submissions — a Room-backed queue of drafts awaiting the network.

```kotlin
fun provideLoanCalcScenarioOutbox(dao: DraftDao): SubmitOutbox<LoanCalcScenario> =
```
Offline outbox for saved loan-comparison scenarios.

```kotlin
class LoanSubmitSyncer internal constructor(
```
Marker wrapper around the Loan syncer. Exists so Koin resolves this binding by a unique type — a bare `OfflineSubmitSyncer<*, *>` erases to one runtime class across every payload and would collide with the other syncers.

```kotlin
class BillReminderSubmitSyncer internal constructor(
```
Marker wrapper around the BillReminder syncer — same erasure reason as `LoanSubmitSyncer`.

```kotlin
fun provideLoanSubmitSyncer(
```
Eager: a syncer built only on first injection never starts watching for reconnects, so the backlog it exists to drain is never drained.

```kotlin
fun provideBillReminderSubmitSyncer(
```
Drains the bill-reminder outbox whenever connectivity returns.

### `core/data/src/commonMain/kotlin/kpt/core/data/banking/BillReminderRepository.kt`

```kotlin
interface BillReminderRepository
```
User's bill reminders — purely local persistence, no remote sync. Backs the B4 Bill Reminders feature. Reads are reactive `Flow`s; writes are `suspend`.

<details><summary>Used in the template — <code>feature/bills/src/commonMain/kotlin/kpt/feature/bills/ui/BillRemindersListViewModel.kt:50</code></summary>

```kotlin
 */
class BillRemindersListViewModel(
    private val repository: BillReminderRepository,
    private val scheduler: BillNotificationGateway,
    private val clock: Clock = Clock.System,
) : BaseViewModel<BillRemindersListUiState, BillRemindersEvent, BillRemindersAction>(BillRemindersListUiState()) {
```

</details>

- `fun billRemindersStream(scope: CoroutineScope): ScreenDataStream<List<BillReminder>>` — Observe all reminders as a Store5-backed `ScreenDataStream` (offline-local) for read screens.
- `fun billReminderDetailStream(id: String, scope: CoroutineScope): ScreenDataStream<BillReminder>` — Store-backed detail read for ONE reminder — the read path an edit form hydrates from. Mirrors `kpt.core.data.banking.LoanRepository.loanDetailStream`; absent id → Empty.
- `fun observeUpcoming(maxDays: Int): Flow<List<BillReminder>>`
- `suspend fun upsert(bill: BillReminder)` — Insert-or-replace. Idempotent.
- `suspend fun delete(id: String)` — Delete by id. No-op if absent.
- `fun observeTotalUpcomingAmount(maxDays: Int): Flow<Double>`

### `core/data/src/commonMain/kotlin/kpt/core/data/banking/LoanRepository.kt`

```kotlin
interface LoanRepository
```
User's personal loan portfolio — purely local persistence, no remote sync. Backs the B1 Loan Tracker feature. Reads are reactive `Flow`s; writes are `suspend` and go through `upsert` / `delete`.

<details><summary>Used in the template — <code>feature/amortization/src/commonMain/kotlin/kpt/feature/amortization/ui/AmortizationScheduleViewModel.kt:41</code></summary>

```kotlin
 */
class AmortizationScheduleViewModel(
    repository: LoanRepository,
    loanId: String,
) : BaseViewModel<Unit, Nothing, Nothing>(Unit) {

    override fun handleAction(action: Nothing): Unit = Unit
```

</details>

- `fun loansStream(scope: CoroutineScope): ScreenDataStream<List<Loan>>` — Observe all loans as a Store5-backed `ScreenDataStream` (offline-local) for read screens.
- `fun loanDetailStream(id: String, scope: CoroutineScope): ScreenDataStream<Loan>` — Observe a single loan as a `ScreenDataStream` (absent id → Empty) for detail/projection screens.
- `suspend fun upsert(loan: Loan)` — Insert-or-replace by `Loan.id`. Idempotent.
- `suspend fun delete(id: String)` — Delete by id. No-op if absent.

### `core/data/src/commonMain/kotlin/kpt/core/data/calc/AmortizationCalcRepository.kt`

```kotlin
interface AmortizationCalcRepository
```
Read surface for the amortization calculator (`calculator_multi`, MEMORY_ONLY).

<details><summary>Used in the template — <code>feature/calculators/src/commonMain/kotlin/kpt/feature/calculators/amortizationcalc/AmortizationViewModel.kt:43</code></summary>

```kotlin
class AmortizationViewModel(
    private val repository: LoanRepository,
    private val calcRepository: AmortizationCalcRepository,
    private val loanId: String? = null,
) : BaseViewModel<AmortizationState, Nothing, AmortizationAction>(AmortizationState()) {

    /**
```

</details>

- `fun breakdownStream(` — A `ScreenDataStream` over the breakdown computed for `params`.

### `core/data/src/commonMain/kotlin/kpt/core/data/cloudtodo/CloudTodoDataProviders.kt`

```kotlin
fun provideCloudTodoBookkeeper(dao: BookkeeperDao): Bookkeeper<CloudTodoKey> =
```
MUTABLE (offline-write) archetype wiring. The bookkeeper records failed writes for retry-on-reconnect and is injected into the core/store MutableStore via Koin.

```kotlin
fun provideCloudTodoDeleteBookkeeper(dao: BookkeeperDao): Bookkeeper<CloudTodoKey> =
```
A SECOND bookkeeper, for pending DELETE tombstones, under its own prefix and qualifier.

```kotlin
fun provideCloudTodoDeleteSync(
```
The local-first delete (the `delete-sync` showcase): clears the row THROUGH the read store (its source-of-truth `delete`, so every reader over `cloud_todos` drops it at once — never a DAO call from the data layer), then syncs `DELETE /todos/{id}`; offline or on failure the key is tombstoned in the delete bookkeeper and replayed by `provideCloudTodoSyncOrchestrator` on reconnect. Built once and shared by the repository (which calls `delete`) and the orchestrator (which calls `retry`), so both act on the same tombstones.

```kotlin
fun provideCloudTodoSyncOrchestrator(
```
Eager: drains the cloud-todo write backlog on the offline -> online edge.

### `core/data/src/commonMain/kotlin/kpt/core/data/cloudtodo/CloudTodoRepository.kt`

```kotlin
interface CloudTodoRepository
```
Read + offline-write surface over the cloud-todo `org.mobilenativefoundation.store.store5.MutableStore`.

<details><summary>Used in the template — <code>feature/cloudtodo/src/commonMain/kotlin/kpt/feature/cloudtodo/ui/CloudTodoViewModel.kt:40</code></summary>

```kotlin
 */
class CloudTodoViewModel(
    private val repository: CloudTodoRepository,
) : BaseViewModel<Unit, Nothing, CloudTodoAction>(Unit) {

    /** Read side — CACHE_FIRST_SWR stream over the read Store (shares `cloud_todos` with the write store). */
    val todo: ScreenDataStream<CloudTodo> = repository.todoStream(DEMO_TODO_ID, viewModelScope)
```

</details>

- `fun todoStream(id: Int, scope: CoroutineScope): ScreenDataStream<CloudTodo>` — Offline-first stream for one todo.
- `fun myTodosStream(scope: CoroutineScope): ScreenDataStream<List<CloudTodo>>` — The signed-in owner's todos — an OWNER-SCOPED read (`owner-scoped-store`): the store is keyed by the app's `CurrentOwner` behind the scenes, so this stream re-emits for the new owner when the demo account changes and never carries another owner's rows.
- `suspend fun toggleCompleted(todo: CloudTodo)` — Flips `completed` and writes back through the MutableStore (Updater → server; Bookkeeper on failure).
- `suspend fun completeOnline(todo: CloudTodo): kpt.core.base.store.mutation.MutationResult<CloudTodo>` — Mark `todo` complete with the `OnlineRequired` policy — the network PUT is awaited first and the server record ingested; when offline the mutation is `kpt.core.base.store.mutation.MutationResult.Blocked` and nothing is written locally (unlike the optimistic `toggleCompleted`). The demo reference for network-first mutations that must not show an unconfirmed local state (payments, approvals).
- `suspend fun delete(todo: CloudTodo): Boolean` — Local-first delete through `kpt.core.base.store.mutation.delete.DeleteSync`: the row is cleared from the Store (so every read over `cloud_todos` drops it at once), then the network `DELETE` is synced.

### `core/data/src/commonMain/kotlin/kpt/core/data/cloudtodo/impl/CloudTodoRepositoryImpl.kt`

```kotlin
class CloudTodoRepositoryImpl(
```
The MUTABLE (offline-write) Store5 archetype, wired end to end: reads stream from Room, a toggle writes through the Updater, and a write that fails offline is left to the Bookkeeper to retry.

<details><summary>Used in the template — <code>core/data/src/commonTest/kotlin/kpt/core/data/cloudtodo/CloudTodoRepositoryTest.kt:87</code></summary>

```kotlin
    fun stopKoinAfterTest() = stopKoin()

    private fun repo(online: Boolean, ownerId: Long = 1L): CloudTodoRepositoryImpl {
        val readStore = provideCloudTodoReadStore(api, dao)
        return CloudTodoRepositoryImpl(
            readStore = readStore,
            writeStore = provideCloudTodoStore(api, dao, bookkeeper),
```

</details>

### `core/data/src/commonMain/kotlin/kpt/core/data/crypto/CryptoRepository.kt`

```kotlin
interface CryptoRepository
```
Read surface for CoinGecko-backed crypto data. Returns `ScreenDataStream` / `PagingScreenStream`, never raw values: loading, empty, error and no-network are decided in the Store, so no screen re-derives them.

<details><summary>Used in the template — <code>feature/crypto/src/commonMain/kotlin/kpt/feature/crypto/ui/CoinDetailViewModel.kt:36</code></summary>

```kotlin
internal class CoinDetailViewModel(
    coinId: String,
    repository: CryptoRepository,
) : BaseViewModel<Unit, Nothing, CoinDetailAction>(Unit) {

    /** The repository-built stream — the screen renders it directly via `ScreenContent(stream)`. */
    val detail: ScreenDataStream<CoinDetail> = repository.coinDetailStream(
```

</details>

- `fun coinMarketsStream(scope: CoroutineScope, pageSize: Int = 20): PagingScreenStream<CoinMarket>` — Streams the CoinGecko coin-markets list as a paged screen stream.
- `fun coinDetailStream(coinId: String, scope: CoroutineScope): ScreenDataStream<CoinDetail>` — Offline-first stream for one coin's detail.

### `core/data/src/commonMain/kotlin/kpt/core/data/crypto/impl/CryptoRepositoryImpl.kt`

```kotlin
class CryptoRepositoryImpl(
```
Default `CryptoRepository`, wrapping the coin-market and coin-detail Stores.

### `core/data/src/commonMain/kotlin/kpt/core/data/currency/CurrencyRepository.kt`

```kotlin
interface CurrencyRepository : Syncable
```
Repository surface for exchange rates + historical rate data.

<details><summary>Used in the template — <code>feature/currency-rates/src/commonMain/kotlin/kpt/feature/currencyrates/ui/CurrencyRatesViewModel.kt:41</code></summary>

```kotlin
 */
class CurrencyRatesViewModel(
    private val currencyRepository: CurrencyRepository,
    private val networkMonitor: NetworkMonitor,
) : BaseViewModel<RatesLocalState, Nothing, RatesAction>(RatesLocalState()) {

    private val stream = currencyRepository.exchangeRatesStream(
```

</details>

- `fun exchangeRatesStream(` — Stream of exchange rates for `baseCurrency`.
- `fun rateHistoryStream(keyFlow: Flow<RateHistoryKey>, scope: CoroutineScope): ScreenDataStream<RateHistory>` — Offline-first stream for a historical series, re-keying whenever `keyFlow` emits. The key arrives as a Flow rather than a value so a pair or window change re-fetches without the screen rebuilding the stream.
- `fun spotRateStream(baseCurrency: String, online: Boolean, scope: CoroutineScope): ScreenDataStream<ExchangeRates>` — Spot conversion-rate stream with a connectivity-driven `FetchPolicy`: `online` `true` → `FetchPolicy.NETWORK_ONLY` (always fresh), `false` → `FetchPolicy.CACHE_ONLY` (no error flicker offline).

### `core/data/src/commonMain/kotlin/kpt/core/data/currency/impl/CurrencyRepositoryImpl.kt`

```kotlin
class CurrencyRepositoryImpl(
```
Default `CurrencyRepository` over the Frankfurter-backed exchange-rate and history Stores.

<details><summary>Used in the template — <code>core/data/src/commonTest/kotlin/kpt/core/data/currency/CurrencyRepositorySyncWithTest.kt:58</code></summary>

```kotlin
            .build()

        val repo = CurrencyRepositoryImpl(
            exchangeRatesStore = exchangeRatesStore,
            rateHistoryStore = rateHistoryStore,
            spotRateStore = spotRateStore,
        )
```

</details>

### `core/data/src/commonMain/kotlin/kpt/core/data/debts/DebtRepository.kt`

```kotlin
interface DebtRepository
```
Local-only debts & payoff (F4). Read side is offline-local Store5 (`ScreenDataStream`); payoff is folded from each debt's balance vs original. Writes are per-item mutations through the store.

<details><summary>Used in the template — <code>feature/debts/src/commonMain/kotlin/kpt/feature/debts/ui/AddPaymentViewModel.kt:39</code></summary>

```kotlin
 */
class AddPaymentViewModel(
    private val debtRepository: DebtRepository,
    accountRepository: AccountRepository,
    private val debtId: String,
) : BaseViewModel<Unit, Nothing, Nothing>(Unit) {
```

</details>

- `fun debts(scope: CoroutineScope): ScreenDataStream<List<Debt>>` — Reactive stream of all debts (the list screen reorders by payoff strategy in-domain).
- `fun debtDetail(id: String, scope: CoroutineScope): ScreenDataStream<Debt>` — Reactive stream of a single debt (the detail screen); Empty when the id is absent/deleted.
- `fun totalOwed(): Flow<Double>` — Total owed across every debt (the list hero).
- `fun payments(debtId: String): Flow<List<DebtPayment>>` — Payment history for one debt, newest first (the detail list).
- `suspend fun upsert(debt: Debt)` — Insert or update a debt.
- `suspend fun delete(debtId: String)` — Delete a debt and all its payments.
- `suspend fun recordPayment(payment: DebtPayment)` — Record a payment toward a debt: inserts the `DebtPayment`, reduces the debt's balance by the amount (floored at 0), and — when `DebtPayment.accountId` is set — debits the linked F1 account by the amount (the cross-feature seam).

### `core/data/src/commonMain/kotlin/kpt/core/data/devtools/DatabaseMaintenance.kt`

```kotlin
data class DatabaseHealth(
```
What a maintenance pass over the local database found — the raw-SQL showcase (KMPPT-128): every number here comes from a `PRAGMA`, which no DAO can declare.

<details><summary>Used in the template — <code>feature/settings/src/commonMain/kotlin/kpt/feature/settings/DeveloperToolsScreen.kt:110</code></summary>

```kotlin

@Composable
private fun DatabaseCard(health: DatabaseHealth?, busy: Boolean, onAction: (DeveloperToolsAction) -> Unit) {
    val sp = MaterialTheme.spacing
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(sp.md), verticalArrangement = Arrangement.spacedBy(sp.sm)) {
            Text(
```

</details>

```kotlin
interface DatabaseMaintenance
```
Maintenance a DAO cannot express, run on the open Room connection from common code. The developer tools screen in Settings is its home; a fork's backup or diagnostics flow is the real consumer.

<details><summary>Used in the template — <code>feature/settings/src/commonMain/kotlin/kpt/feature/settings/DeveloperToolsViewModel.kt:28</code></summary>

```kotlin
 */
class DeveloperToolsViewModel(
    private val maintenance: DatabaseMaintenance,
    private val sandbox: FineractSandbox,
    private val serverSwitcher: ServerSwitcher,
) : BaseViewModel<DeveloperToolsUiState, Nothing, DeveloperToolsAction>(DeveloperToolsUiState()) {
```

</details>

- `suspend fun inspect(): DatabaseHealth` — Reads the health pragmas without changing anything.
- `suspend fun optimize(): DatabaseHealth` — Runs `PRAGMA optimize` and checkpoints the write-ahead log, then re-reads the health pragmas so the caller sees the effect.

### `core/data/src/commonMain/kotlin/kpt/core/data/devtools/FineractSandbox.kt`

```kotlin
sealed interface FineractSignIn
```
What signing in to the Fineract sandbox produced.

<details><summary>Used in the template — <code>feature/settings/src/commonMain/kotlin/kpt/feature/settings/DeveloperToolsScreen.kt:251</code></summary>

```kotlin
            )
            when (val outcome = state.sandbox) {
                is FineractSignIn.SignedIn -> SignedInBlock(outcome, state.sandboxBusy, onAction)
                is FineractSignIn.Rejected -> SignInForm(state, onAction, rejection = outcome.message)
                null -> SignInForm(state, onAction)
            }
        }
```

</details>

```kotlin
interface FineractSandbox
```
The auth-header showcase (KMPPT-128): sign in to the public Fineract sandbox, store the credential where the network layer's `AuthTokenSource` reads it, and prove the runtime `Authorization` header reached the server with the smallest authenticated call. The developer tools screen in Settings is its home.

<details><summary>Used in the template — <code>feature/settings/src/commonMain/kotlin/kpt/feature/settings/DeveloperToolsViewModel.kt:29</code></summary>

```kotlin
class DeveloperToolsViewModel(
    private val maintenance: DatabaseMaintenance,
    private val sandbox: FineractSandbox,
    private val serverSwitcher: ServerSwitcher,
) : BaseViewModel<DeveloperToolsUiState, Nothing, DeveloperToolsAction>(DeveloperToolsUiState()) {

    init {
```

</details>

- `suspend fun signIn(username: String, password: String): FineractSignIn` — Authenticates, stores the returned key as the app's auth token, then reads the offices.
- `suspend fun signOut()` — Clears the stored token; the next authenticated call goes out without a header again.

### `core/data/src/commonMain/kotlin/kpt/core/data/devtools/ServerSwitcher.kt`

```kotlin
data class ServerOption(val id: String, val baseUrl: String, val active: Boolean)
```
One backend the main access point can be pointed at (the runtime-network-config showcase).

<details><summary>Used in the template — <code>feature/settings/src/commonMain/kotlin/kpt/feature/settings/DeveloperToolsScreen.kt:208</code></summary>

```kotlin

@Composable
private fun ServerRow(server: ServerOption, onSelect: () -> Unit) {
    val sp = MaterialTheme.spacing
    Row(
        modifier = Modifier.fillMaxWidth().testTag(TestTags.DeveloperTools.serverRow(server.id)),
        horizontalArrangement = Arrangement.spacedBy(sp.sm),
```

</details>

```kotlin
interface ServerSwitcher
```
The feature-facing port over `core-base/network`'s `NetworkConfigRepository`: list the servers the main access point can switch between, make one of them main, or clear the override. Settings → Developer tools is its home.

<details><summary>Used in the template — <code>feature/settings/src/commonMain/kotlin/kpt/feature/settings/DeveloperToolsViewModel.kt:30</code></summary>

```kotlin
    private val maintenance: DatabaseMaintenance,
    private val sandbox: FineractSandbox,
    private val serverSwitcher: ServerSwitcher,
) : BaseViewModel<DeveloperToolsUiState, Nothing, DeveloperToolsAction>(DeveloperToolsUiState()) {

    init {
        trySendAction(DeveloperToolsAction.InspectDatabase)
```

</details>

- `fun servers(): List<ServerOption>` — The configs the main slot can switch between (same kind as the declared main), the active one marked.
- `fun select(id: String)` — Point the main access point at the config `id`; a later `servers` reflects it.
- `fun reset()` — Clear every runtime network override — back to the app-profile declared main.
- `val changed: Boolean` — Whether a non-declared main is in effect (the declared main is the first server listed).

### `core/data/src/commonMain/kotlin/kpt/core/data/devtools/impl/NetworkConfigServerSwitcher.kt`

```kotlin
class NetworkConfigServerSwitcher(
```
`ServerSwitcher` over `core-base/network`'s `NetworkConfigRepository` — the runtime-network-config showcase.

### `core/data/src/commonMain/kotlin/kpt/core/data/devtools/impl/RoomDatabaseMaintenance.kt`

```kotlin
class RoomDatabaseMaintenance(
```
`DatabaseMaintenance` over the Room database through `core-base/database`'s `RawSqlConnection`: the raw-SQL showcase (KMPPT-128).

### `core/data/src/commonMain/kotlin/kpt/core/data/devtools/impl/SandboxFineractSession.kt`

```kotlin
class SandboxFineractSession(
```
`FineractSandbox` over the generated `FineractApi` binding (`@ApiBinding("fineract")`, `auth: basic` in app-profile).

<details><summary>Used in the template — <code>core/data/src/commonTest/kotlin/kpt/core/data/devtools/SandboxFineractSessionTest.kt:86</code></summary>

```kotlin
        override suspend fun clearUserData() = unused()

        private fun unused(): Nothing = throw AssertionError("SandboxFineractSession must not touch this member")
    }

    private val accepted = FineractAuthResponseDto(
        username = "mifos",
```

</details>

### `core/data/src/commonMain/kotlin/kpt/core/data/di/ForkRepositoryModule.kt`

```kotlin
val ForkRepositoryModule = module
```
THE FORK'S repository DI seam. Empty on the neutral template — this is yours to fill.

<details><summary>Example</summary>

```kotlin
single<MyRepository> { MyRepositoryImpl(get(), get()) }
```

</details>

### `core/data/src/commonMain/kotlin/kpt/core/data/di/OutboxQualifiers.kt`

```kotlin
object OutboxQualifiers
```
Named qualifiers for the app's `SubmitOutbox<*>` bindings. Why qualifiers? Koin indexes `single<T>` definitions by `T::class` (the raw type), not by the full `KType`.

<details><summary>Example</summary>

```kotlin
val MyThing = named("outbox.myThing")
```

</details>

<details><summary>Used in the template — <code>core/data/src/commonTest/kotlin/kpt/core/data/banking/OutboxBindingVerifyTest.kt:88</code></summary>

```kotlin
            match,
            "GeneratedRepositoryBindings must register a SubmitOutbox<*> single<> under qualifier $expected — " +
                "missing or mis-qualified binding. See OutboxQualifiers KDoc.",
        )
        // Sanity — the qualifier value matches what callers use (e.g. `get(qualifier = X)`).
        assertTrue(
            match.beanDefinition.qualifier == expected,
```

</details>

### `core/data/src/commonMain/kotlin/kpt/core/data/di/RepositoryModule.kt`

```kotlin
val DataModule = module
```
DataModule — the INFRA-ONLY (framework) data aggregator, `owner: template` (E1 / C1).

```kotlin
expect val platformModule: Module
```
Per-target repository bindings supplied by each `actual` — the pieces that cannot be expressed in common code.

### `core/data/src/commonMain/kotlin/kpt/core/data/draft/FormDraftDataProviders.kt`

```kotlin
fun provideFormDraftRepository(dao: DraftDao): FormDraftRepository =
```
The one `FormDraftRepository` every form's `FormDraftSlot` is built over — resume-only ("Save & exit") and server-refused drafts, kept in the same `framework_submit_drafts` table the offline outboxes use, so Sync & Drafts lists them unchanged. `forms` is empty on purpose: `observeAll()` is the per-form lister a dedicated drafts screen would use, and the template's Sync & Drafts screen reads `DraftInventory` instead. A fork that wants a "My drafts" surface passes its form keys here.

### `core/data/src/commonMain/kotlin/kpt/core/data/economic/EconomicRatesRepository.kt`

```kotlin
interface EconomicRatesRepository
```
Repository surface for FRED-sourced interest-rate time series.

<details><summary>Used in the template — <code>feature/home/src/commonMain/kotlin/kpt/feature/home/demo/ui/HomeViewModel.kt:53</code></summary>

```kotlin
    loanRepository: LoanRepository,
    billReminderRepository: BillReminderRepository,
    economicRatesRepository: EconomicRatesRepository,
    currencyRepository: CurrencyRepository,
    accountRepository: AccountRepository,
) : BaseViewModel<Unit, Nothing, HomeAction>(Unit) {
```

</details>

- `fun interestRateSeriesStream(` — Stream observations for a single static series.
- `fun interestRateSeriesStream(` — Stream observations for a parameter-flow whose value can change at runtime (e.g. user switches series in the UI). Each new emission on `keyFlow` triggers a fresh load (cache-first).

### `core/data/src/commonMain/kotlin/kpt/core/data/economic/MacroIndicatorsRepository.kt`

```kotlin
interface MacroIndicatorsRepository : Syncable
```
Repository surface for World Bank macro-indicator series.

<details><summary>Used in the template — <code>feature/macro/src/commonMain/kotlin/kpt/feature/macro/ui/CountryMacroViewModel.kt:42</code></summary>

```kotlin
class CountryMacroViewModel(
    initialCountryCode: String,
    private val repository: MacroIndicatorsRepository,
) : BaseViewModel<MacroLocalState, Nothing, MacroAction>(
    MacroLocalState(countryCode = initialCountryCode),
) {
```

</details>

- `fun macroIndicatorStream(` — Stream observations for a single static (country, indicator) pair.
- `fun macroIndicatorStream(keyFlow: Flow<MacroIndicatorKey>, scope: CoroutineScope): ScreenDataStream<MacroIndicator>` — Stream observations for a parameter-flow — typically driven by a UI picker that lets the user switch countries / indicators.

### `core/data/src/commonMain/kotlin/kpt/core/data/economic/SupportedCountries.kt`

```kotlin
object SupportedCountries
```
Curated list of countries the Banking Utility Toolkit's macro-snapshot screen ships with out of the box. Selection criteria: - The G20 plus a handful of other large economies the template's adopters are most likely to demo against.

<details><summary>Used in the template — <code>feature/macro/src/commonMain/kotlin/kpt/feature/macro/ui/CountryMacroScreen.kt:140</code></summary>

```kotlin
    modifier: Modifier = Modifier,
) {
    val country = SupportedCountries.findByCode(uiState.countryCode)

    val sp = MaterialTheme.spacing
    Scaffold(
        modifier = modifier.testTag(TestTags.CountryMacro.SCREEN),
```

</details>

- `val list: List<Country> = listOf(` — Curated G20-plus list — alphabetised by display name for stable UX.
- `fun findByCode(code: String): Country? = byCode[code.trim().uppercase()]` — Lookup a country by ISO code. Case-insensitive — the picker, intent deeplinks, or saved navigation args may all carry mixed case.
- `fun search(query: String): List<Country>` — Filter the list by a free-text query. Matches a country's ISO code as a prefix OR its localised name as a substring, both case-insensitively.
- `val trimmed = query.trim()`
- `val upper = trimmed.uppercase()`

### `core/data/src/commonMain/kotlin/kpt/core/data/economic/impl/EconomicRatesRepositoryImpl.kt`

```kotlin
class EconomicRatesRepositoryImpl(
```
Default `EconomicRatesRepository` over the FRED-backed interest-rate series Store.

### `core/data/src/commonMain/kotlin/kpt/core/data/economic/impl/MacroIndicatorsRepositoryImpl.kt`

```kotlin
class MacroIndicatorsRepositoryImpl(
```
Default `MacroIndicatorsRepository` over the World Bank macro-indicator Store.

<details><summary>Used in the template — <code>core/data/src/commonTest/kotlin/kpt/core/data/economic/MacroIndicatorsRepositorySyncWithTest.kt:54</code></summary>

```kotlin
            .build()

        val repo = MacroIndicatorsRepositoryImpl(
            macroIndicatorStore = macroIndicatorStore,
        )
        val synchronizer = RecordingSynchronizer()
```

</details>

### `core/data/src/commonMain/kotlin/kpt/core/data/emi/EmiCalculatorRepository.kt`

```kotlin
interface EmiCalculatorRepository
```
Read surface for the EMI calculator (`calculator_pure`, MEMORY_ONLY). The repository owns the Store and exposes exactly one function, matching the read-path contract every other feature follows — the ViewModel never touches a `Store`.

<details><summary>Used in the template — <code>feature/emi-calculator/src/commonMain/kotlin/kpt/feature/emicalculator/ui/EmiCalculatorViewModel.kt:30</code></summary>

```kotlin
 */
class EmiCalculatorViewModel(
    private val repository: EmiCalculatorRepository,
) : BaseViewModel<EmiState, Nothing, EmiAction>(EmiState()) {

    /** The computed EMI, derived from [stateFlow] so it cannot disagree with the inputs on screen. */
    val emi: ScreenDataStream<EmiResult> = stateFlow
```

</details>

- `fun emiStream(params: EmiParams, scope: CoroutineScope): ScreenDataStream<EmiResult>` — A `ScreenDataStream` over the EMI computed for `params`.

### `core/data/src/commonMain/kotlin/kpt/core/data/goals/GoalRepository.kt`

```kotlin
interface GoalRepository
```
Local-only savings goals (F3). Read side is offline-local Store5 (`ScreenDataStream`); progress is folded from the summed contributions. Writes are per-item mutations through the store.

<details><summary>Used in the template — <code>feature/goals/src/commonMain/kotlin/kpt/feature/goals/ui/AddContributionViewModel.kt:42</code></summary>

```kotlin
 */
class AddContributionViewModel(
    private val goalRepository: GoalRepository,
    accountRepository: AccountRepository,
    private val goalId: String,
) : BaseViewModel<Unit, Nothing, Nothing>(Unit) {
```

</details>

- `fun goals(scope: CoroutineScope): ScreenDataStream<List<Goal>>` — Reactive stream of all goals, newest first (the list screen).
- `fun goalDetail(id: String, scope: CoroutineScope): ScreenDataStream<Goal>` — Reactive stream of a single goal (the detail screen); Empty when the id is absent/deleted.
- `fun savedByGoal(): Flow<Map<String, Double>>` — Saved-so-far per goal id (goalId → summed contributions), for the list progress bars.
- `fun savedForGoal(goalId: String): Flow<Double>` — Saved-so-far for one goal (the detail hero).
- `fun totalSaved(): Flow<Double>` — Total saved across every goal (the list hero).
- `fun contributions(goalId: String): Flow<List<GoalContribution>>` — Contribution history for one goal, newest first (the detail list).
- `suspend fun upsert(goal: Goal)` — Insert or update a goal.
- `suspend fun delete(goalId: String)` — Delete a goal and all its contributions.
- `suspend fun addContribution(contribution: GoalContribution)` — Log a contribution. When `GoalContribution.accountId` is set, the linked F1 account's balance is debited by the amount (the cross-feature seam); otherwise it is a plain local record.

### `core/data/src/commonMain/kotlin/kpt/core/data/household/HouseholdDataProviders.kt`

```kotlin
fun provideHouseholdSyncRemote(): HouseholdSyncRemote = HouseholdSyncRemote()
```
The household cloud-sync demo remote (F8), provided as a singleton so its in-memory "server" state survives for the session — a replayed write must reach the same remote, not a fresh one.

### `core/data/src/commonMain/kotlin/kpt/core/data/household/HouseholdRepository.kt`

```kotlin
interface HouseholdRepository
```
A shared household, local-first with optional cloud sync (F8 — the MUTABLE write-sync archetype).

<details><summary>Used in the template — <code>feature/household/src/commonMain/kotlin/kpt/feature/household/ui/AddSharedExpenseViewModel.kt:32</code></summary>

```kotlin
 */
class AddSharedExpenseViewModel(
    private val householdRepository: HouseholdRepository,
) : BaseViewModel<Unit, Nothing, Nothing>(Unit) {

    /** Members of the current household (the paid-by options). */
    val members: StateFlow<List<HouseholdMember>> =
```

</details>

- `fun home(scope: CoroutineScope): ScreenDataStream<HouseholdHome>` — The composed home read-model (household + members + balances + activity + sync status).
- `fun members(scope: CoroutineScope): Flow<List<HouseholdMember>>` — Plain members flow of the current household — the paid-by picker options behind `home`, for a FORM that needs the values rather than a screen's load/empty/error states.
- `fun conflicts(scope: CoroutineScope): ScreenDataStream<List<SharedExpenseConflict>>` — The current unresolved conflicts — the sync-settings list.
- `suspend fun createHousehold(name: String)` — Create the local household (with the current user as its OWNER member).
- `suspend fun addMember(name: String)` — Add a member to the current household.
- `suspend fun addSharedExpense(description: String, amount: Double, paidByMemberId: String, split: SplitKind)` — Log a shared expense via the MutableStore; mirrors to the remote when cloud sync is on.
- `suspend fun setCloudSync(enabled: Boolean)` — Turn cloud sync on (queues the local backlog + syncs) or off (back to local-only).
- `suspend fun syncNow()` — Mirror every pending expense to the remote now.
- `suspend fun resolveConflict(expenseId: String, keepMine: Boolean)` — Resolve one conflict: keep the local ("mine") value, or adopt the remote ("theirs") one.
- `suspend fun currentExpenses(): List<SharedExpense>` — Current shared expenses of the household, one-shot (test + drain helper).

### `core/data/src/commonMain/kotlin/kpt/core/data/insights/InsightsRepository.kt`

```kotlin
interface InsightsRepository
```
Read-only analytics over the F1–F6 money data (F7).

<details><summary>Used in the template — <code>feature/insights/src/commonMain/kotlin/kpt/feature/insights/ui/CashflowTrendViewModel.kt:25</code></summary>

```kotlin
 */
class CashflowTrendViewModel(
    insightsRepository: InsightsRepository,
    period: InsightsPeriod,
) : BaseViewModel<Unit, Nothing, Nothing>(Unit) {

    /** Per-month income / expense / net across the fixed period, oldest-first. */
```

</details>

- `fun overview(period: Flow<InsightsPeriod>, scope: CoroutineScope): ScreenDataStream<InsightsOverview>` — The overview read-model (summary + spending trend + top categories + net-worth points).
- `fun overviewFlow(period: Flow<InsightsPeriod>, scope: CoroutineScope): Flow<InsightsOverview>` — Plain `InsightsOverview` flow for the selected period — the values behind `overview`, for a caller (e.g.
- `fun cashflowFlow(period: Flow<InsightsPeriod>, scope: CoroutineScope): Flow<CashflowSeries>` — Plain `CashflowSeries` flow for the selected period — the values behind `cashflow`.
- `fun categoryBreakdown(period: Flow<InsightsPeriod>, scope: CoroutineScope): ScreenDataStream<CategoryBreakdown>` — Period spending split by category, highest-first — the spending-by-category screen.
- `fun cashflow(period: Flow<InsightsPeriod>, scope: CoroutineScope): ScreenDataStream<CashflowSeries>` — Income vs expense per month across the period, oldest-first — the cash-flow screen.

### `core/data/src/commonMain/kotlin/kpt/core/data/investments/HoldingRepository.kt`

```kotlin
interface HoldingRepository
```
Investments & watchlist (F6). Holdings + the watchlist are local (OFFLINE_LOCAL_ONLY Room); live prices come from a NETWORK_WITH_CACHE feed (`quotes`) that caches to Room so the portfolio values offline from last-known prices.

<details><summary>Used in the template — <code>feature/investments/src/commonMain/kotlin/kpt/feature/investments/ui/AddWatchSymbolViewModel.kt:34</code></summary>

```kotlin
 */
class AddWatchSymbolViewModel(
    private val holdingRepository: HoldingRepository,
) : BaseViewModel<Unit, Nothing, Nothing>(Unit) {

    /** Symbol (price-feed id) as typed. */
    var symbolText by mutableStateOf("")
```

</details>

- `fun holdings(scope: CoroutineScope): ScreenDataStream<List<Holding>>` — Reactive stream of all holdings (local).
- `fun holdingDetail(id: String, scope: CoroutineScope): ScreenDataStream<Holding>` — Reactive stream of a single holding (the detail screen); Empty when absent/deleted.
- `fun watchlist(): Flow<List<WatchSymbol>>` — The watchlist, newest first (local).
- `fun quotes(symbols: List<String>, scope: CoroutineScope): ScreenDataStream<List<Quote>>` — Networked live quotes for `symbols` (NETWORK_WITH_CACHE). Empty list key → no fetch. Offline yields last-cached quotes with a stale `Quote.asOfMs`.
- `suspend fun upsert(holding: Holding)` — Insert or update a holding.
- `suspend fun delete(holdingId: String)` — Delete a holding.
- `suspend fun addToWatchlist(watch: WatchSymbol)` — Add a symbol to the watchlist.
- `suspend fun removeFromWatchlist(id: String)` — Remove a watchlist symbol by id.

### `core/data/src/commonMain/kotlin/kpt/core/data/ledger/BudgetRepository.kt`

```kotlin
interface BudgetRepository
```
Monthly per-category budgets and the computed spent-vs-limit read (F2). Purely local, no sync. `budgetsForMonth` is the store-backed `ScreenDataStream` that drives the budgets screen's state (empty = no budgets set this month).

<details><summary>Used in the template — <code>feature/transactions/src/commonMain/kotlin/kpt/feature/transactions/ui/BudgetsViewModel.kt:34</code></summary>

```kotlin
 */
class BudgetsViewModel(
    private val budgetRepository: BudgetRepository,
) : BaseViewModel<Unit, Nothing, Nothing>(Unit) {

    /** The month this screen shows (the device's current `YYYY-MM`). */
    val yearMonth: String = currentYearMonth()
```

</details>

- `fun budgetsForMonth(yearMonth: String, scope: CoroutineScope): ScreenDataStream<List<Budget>>` — Reactive stream of a month's budgets (store-backed) — drives the budgets screen state.
- `fun categorySpend(yearMonth: String): Flow<List<CategorySpend>>` — Reactive budget-vs-actual rows for the month: one `CategorySpend` per category that has a budget OR any spend, newest-spend first. A category with spend but no budget has `limit = null`.
- `fun budgetSummary(yearMonth: String): Flow<BudgetSummary>` — Reactive total-budgeted vs total-spent for the month (the budgets header).
- `suspend fun upsertBudget(category: TransactionCategory, yearMonth: String, amountLimit: Double)` — Set (or overwrite) the monthly limit for a category. Reuses the existing row's id when a budget for `category` + `yearMonth` already exists, so the unique index is never violated.
- `suspend fun deleteBudget(id: String)` — Delete a budget by id. No-op if absent.

### `core/data/src/commonMain/kotlin/kpt/core/data/ledger/TransactionRepository.kt`

```kotlin
interface TransactionRepository
```
Local-only ledger of income/expense transactions (F2). Read side is offline-local Store5 (`ScreenDataStream`); writes are per-item mutations. Every read is scoped to a `YYYY-MM` month.

<details><summary>Used in the template — <code>feature/transactions/src/commonMain/kotlin/kpt/feature/transactions/ui/EditTransactionViewModel.kt:49</code></summary>

```kotlin
 */
class EditTransactionViewModel(
    private val transactionRepository: TransactionRepository,
    accountRepository: AccountRepository,
    private val transactionId: String?,
) : BaseViewModel<Unit, Nothing, Nothing>(Unit) {
```

</details>

- `fun transactionsForMonth(yearMonth: String, scope: CoroutineScope): ScreenDataStream<List<Transaction>>` — Reactive stream of a month's transactions, newest first (the list screen).
- `fun transactionDetail(id: String, scope: CoroutineScope): ScreenDataStream<Transaction>` — Reactive stream of a single transaction (the detail screen); Empty when the id is absent.
- `fun monthSummary(yearMonth: String): Flow<MonthSummary>` — Reactive income/expense/net totals for the month (the list header).
- `suspend fun upsert(transaction: Transaction, adjustLinkedAccount: Boolean = true)` — Insert or update a transaction.
- `suspend fun delete(id: String, adjustLinkedAccount: Boolean = true)` — Delete a transaction by id. When `adjustLinkedAccount` is true and it was linked to an account, that account's balance is reverted by the transaction's signed amount.

### `core/data/src/commonMain/kotlin/kpt/core/data/money/AccountRepository.kt`

```kotlin
interface AccountRepository
```
User's manual accounts and their balance history — purely local persistence, no remote sync. Backs the F1 Accounts & net worth feature (Money Toolkit).

<details><summary>Used in the template — <code>feature/accounts/src/commonMain/kotlin/kpt/feature/accounts/ui/AccountDetailViewModel.kt:42</code></summary>

```kotlin
 */
class AccountDetailViewModel(
    private val repository: AccountRepository,
    private val accountId: String,
) : BaseViewModel<Unit, Nothing, AccountDetailAction>(Unit) {

    /** Continuous reactive stream of the account — the screen's read side (`ScreenContent`). */
```

</details>

- `fun accountsStream(scope: CoroutineScope): ScreenDataStream<List<Account>>` — Observe all accounts as a Store5-backed `ScreenDataStream` (offline-local) for the list screen.
- `fun accountDetailStream(id: String, scope: CoroutineScope): ScreenDataStream<Account>` — Observe a single account as a `ScreenDataStream` (absent id → Empty) for the detail screen.
- `fun accounts(): Flow<List<Account>>` — Plain list flow of all accounts — for a FORM's account picker, where the caller needs the values (not a screen's loading/empty/error states).
- `fun netWorth(): Flow<Double>` — Net worth: assets add their balance, liabilities subtract it. Reactive, computed in SQL.
- `fun totalAssets(): Flow<Double>` — Sum of asset balances (every kind that is not a liability).
- `fun totalLiabilities(): Flow<Double>` — Sum of liability balances.
- `fun accountCount(): Flow<Int>` — Reactive account count.
- `fun accountSnapshots(accountId: String): Flow<List<BalanceSnapshot>>` — Observe one account's balance snapshots, newest first — the detail trend + history.
- `fun netWorthTrend(): Flow<List<Double>>` — The net-worth trend as a chronological series of points, oldest first — folded from every account's balance snapshots (liabilities subtract). Drives the Home net-worth sparkline.
- `suspend fun upsert(account: Account)` — Insert-or-replace an account by `Account.id`. Idempotent.
- `suspend fun delete(id: String)` — Delete an account by id and remove its balance snapshots. No-op if absent.
- `suspend fun recordBalance(accountId: String, amount: Double, recordedAtMs: Long)` — Record a new balance for an account: append a `BalanceSnapshot` and update the account's current balance. `recordedAtMs` defaults to now at the call site.
- `suspend fun adjustBalance(accountId: String, delta: Double, atMs: Long)` — Move an account's current balance by `delta` (signed: positive raises it, negative lowers it) without recording a history snapshot. The cross-feature seam the F2 ledger uses when a linked transaction is added, edited or removed.

### `core/data/src/commonMain/kotlin/kpt/core/data/owner/DemoAccountRepository.kt`

```kotlin
interface DemoAccountRepository
```
The demo "signed-in" account — the feature-facing port over `core/datastore`'s `DemoAccountStore`.

<details><summary>Used in the template — <code>feature/profile/src/commonMain/kotlin/kpt/feature/profile/demo/ui/ProfileViewModel.kt:45</code></summary>

```kotlin
class ProfileViewModel(
    repository: ProfileRepository,
    private val demoAccounts: DemoAccountRepository,
) : ViewModel() {

    /** The repository-built stream — the screen renders it directly. */
    val profile: ScreenDataStream<ProfileInfo> = repository.profileStream(viewModelScope)
```

</details>

- `val accountIds: IntRange` — The selectable demo accounts (jsonplaceholder users).
- `val accountId: StateFlow<Int>` — The selected demo account id, re-emitted on every change.
- `fun select(id: Int)` — Switch the demo account; owner-scoped stores re-stream for it.

### `core/data/src/commonMain/kotlin/kpt/core/data/owner/DemoCurrentOwnerProviders.kt`

```kotlin
fun provideCurrentOwner(demoAccounts: DemoAccountStore): CurrentOwner = CurrentOwner
```
The template's `CurrentOwner` — the `owner-scoped-store` showcase's identity half.

### `core/data/src/commonMain/kotlin/kpt/core/data/owner/impl/DemoAccountRepositoryImpl.kt`

```kotlin
class DemoAccountRepositoryImpl(
```
Thin adapter over the `Settings`-backed `DemoAccountStore`; the one place a feature reaches it.

### `core/data/src/commonMain/kotlin/kpt/core/data/profile/ProfileRepository.kt`

```kotlin
interface ProfileRepository
```
Read surface for the profile screen (`static_content`, MEMORY_ONLY).

<details><summary>Used in the template — <code>feature/profile/src/commonMain/kotlin/kpt/feature/profile/demo/ui/ProfileViewModel.kt:44</code></summary>

```kotlin
 */
class ProfileViewModel(
    repository: ProfileRepository,
    private val demoAccounts: DemoAccountRepository,
) : ViewModel() {

    /** The repository-built stream — the screen renders it directly. */
```

</details>

- `fun profileStream(scope: CoroutineScope): ScreenDataStream<ProfileInfo>` — A `ScreenDataStream` over the profile info.

### `core/data/src/commonMain/kotlin/kpt/core/data/sample/ShowcaseSampleSeeder.kt`

```kotlin
class ShowcaseSampleSeeder internal constructor()
```
The template's showcase sample data — one coherent dataset laid across EVERY data-bearing Money Toolkit feature so each demonstrates its UI populated, consistently, rather than one feature carrying hand-added rows and the rest blank.

```kotlin
fun provideShowcaseSampleSeeder(
```
Eager (`createdAtStart`): the seed runs on app start with nothing injecting it, exactly as the submit syncers do. `data-ksp` aggregates this `@DataProvider` with no central edit.

### `core/data/src/commonMain/kotlin/kpt/core/data/security/DeviceIntegrity.kt`

```kotlin
data class DeviceIntegritySnapshot(
```
What the platform's tamper detection found, read once per screen: the integrity facts a feature may show the user.

<details><summary>Used in the template — <code>feature/settings/src/commonMain/kotlin/kpt/feature/settings/PrivacySheet.kt:114</code></summary>

```kotlin
    onChangeCrashReportingConsent: (granted: Boolean) -> Unit,
    modifier: Modifier = Modifier,
    integrity: DeviceIntegritySnapshot = DeviceIntegritySnapshot.Clean,
    onOpenPrivacyPolicy: (() -> Unit)? = null,
    onOpenSystemSettings: (() -> Unit)? = null,
) {
    val sp = MaterialTheme.spacing
```

</details>

```kotlin
fun interface DeviceIntegrity
```
The feature-facing port over the template-managed `core-base/security` tamper detection. Features ask for a `snapshot` and render it; they never reach the detector itself.

### `core/data/src/commonMain/kotlin/kpt/core/data/security/VaultRepository.kt`

```kotlin
interface VaultRepository
```
The local document vault + net-new privacy settings (F9) — purely local (OFFLINE_LOCAL_ONLY). App lock / biometric / auto-lock are NOT here; they live in the app-lock feature, which this feature links to rather than duplicating.

<details><summary>Used in the template — <code>feature/security/src/commonMain/kotlin/kpt/feature/security/ui/AddDocumentViewModel.kt:28</code></summary>

```kotlin
 */
class AddDocumentViewModel(
    private val vaultRepository: VaultRepository,
) : BaseViewModel<Unit, Nothing, Nothing>(Unit) {

    /** Title as typed. */
    var title by mutableStateOf("")
```

</details>

- `fun documents(scope: CoroutineScope): ScreenDataStream<List<VaultDocument>>` — The document list (the vault screen).
- `fun summary(): Flow<VaultSummary>` — The vault roll-up (count + total size) for the security-home entry card.
- `fun analyticsConsent(): Flow<Boolean>` — The analytics-consent flag.
- `suspend fun addDocument(title: String, type: DocumentType, sizeBytes: Long, note: String?)` — Add a document (metadata) via the MutableStore.
- `suspend fun deleteDocument(id: String)` — Delete one document.
- `suspend fun setAnalyticsConsent(enabled: Boolean)` — Set the analytics-consent flag.
- `suspend fun wipeAllData()` — Wipe all local vault data + settings (the destructive data-wipe action).
- `suspend fun exportData(): String` — A plain-text export of the vault contents, for the platform share sheet.

### `core/data/src/commonMain/kotlin/kpt/core/data/security/impl/TamperDeviceIntegrity.kt`

```kotlin
class TamperDeviceIntegrity(
```
`DeviceIntegrity` over the `core-base/security` `TamperDetector`: root / jailbreak indicators and an attached debugger, per platform `actual`.

### `core/data/src/commonMain/kotlin/kpt/core/data/subscriptions/SubscriptionRepository.kt`

```kotlin
interface SubscriptionRepository
```
Local-only bills & subscriptions (F5). Read side is offline-local Store5 (`ScreenDataStream`); the monthly-cost roll-up normalizes each item's cadence. Writes are per-item mutations through the store.

<details><summary>Used in the template — <code>feature/subscriptions/src/commonMain/kotlin/kpt/feature/subscriptions/ui/EditSubscriptionViewModel.kt:40</code></summary>

```kotlin
 */
class EditSubscriptionViewModel(
    private val subscriptionRepository: SubscriptionRepository,
    private val subscriptionId: String?,
) : BaseViewModel<Unit, Nothing, Nothing>(Unit) {

    /** True when editing an existing item. */
```

</details>

- `fun subscriptions(scope: CoroutineScope): ScreenDataStream<List<Subscription>>` — Reactive stream of all items (the list screen buckets by due date in-domain).
- `fun subscriptionDetail(id: String, scope: CoroutineScope): ScreenDataStream<Subscription>` — Reactive stream of a single item (the detail screen); Empty when the id is absent/deleted.
- `fun totalMonthlyCost(): Flow<Double>` — Total normalized monthly cost across every item (the list hero).
- `fun payments(subscriptionId: String): Flow<List<SubscriptionPayment>>` — Payment history for one item, newest first (the detail list).
- `suspend fun upsert(subscription: Subscription)` — Insert or update an item.
- `suspend fun delete(subscriptionId: String)` — Delete an item and all its payments.
- `suspend fun markPaid(payment: SubscriptionPayment)` — Mark an item paid: inserts the `SubscriptionPayment`, advances the item's next-due date by its cadence, and — when `SubscriptionPayment.accountId` is set — debits the linked F1 account by the amount (the cross-feature seam).

### `core/data/src/commonMain/kotlin/kpt/core/data/user/AuthTokenBridge.kt`

```kotlin
fun provideAuthTokenSource(preferences: UserPreferencesRepository): AuthTokenSource =
```
Binds the network's `AuthTokenSource` port to where the credential actually lives.

```kotlin
fun provideAuthHeaderBridge(
```
Eager: starts collecting the credential at graph construction. `createdAtStart` is load-bearing. Built lazily, this would construct on first injection — and nothing injects it, because its whole job is a side effect.

### `core/data/src/commonMain/kotlin/kpt/core/data/user/LogoutEvent.kt`

```kotlin
data class LogoutEvent(
```
Result class to share the `loggedOutUserId` of a user that was successfully logged out.

<details><summary>Used in the template — <code>core/data/src/commonMain/kotlin/kpt/core/data/user/UserLogoutManager.kt:24</code></summary>

```kotlin
     * Observable flow of [LogoutEvent]s
     */
    val logoutEventFlow: SharedFlow<LogoutEvent>

    /**
     * Completely logs out the given [userId], removing all data. The [reason] indicates why the
     * user is being logged out.
```

</details>

### `core/data/src/commonMain/kotlin/kpt/core/data/user/LogoutReason.kt`

```kotlin
sealed class LogoutReason
```
Indicates the reason that the user is being logged out.

<details><summary>Used in the template — <code>core/data/src/commonMain/kotlin/kpt/core/data/user/UserLogoutManager.kt:30</code></summary>

```kotlin
     * user is being logged out.
     */
    fun logout(userId: Long, reason: LogoutReason)

    /**
     * Partially logs out the given [userId]. All data for the given [userId] will be removed with
     * the exception of basic account data. The [reason] indicates why the user is being logged out.
```

</details>

### `core/data/src/commonMain/kotlin/kpt/core/data/user/UserDataRepository.kt`

```kotlin
interface UserDataRepository
```
Repository interface for managing user preferences with reactive capabilities. This interface provides reactive access to user preferences including theme settings, dark mode configuration, and dynamic color preferences.

<details><summary>Used in the template — <code>feature/onboarding/src/commonMain/kotlin/kpt/feature/onboarding/ui/OnboardingViewModel.kt:33</code></summary>

```kotlin
 */
class OnboardingViewModel(
    private val userDataRepository: UserDataRepository,
) : BaseViewModel<OnboardingState, Nothing, OnboardingAction>(OnboardingState()) {

    override fun handleAction(action: OnboardingAction) {
        when (action) {
```

</details>

- `val userData: StateFlow<UserData>` — The whole preference aggregate as hot state, so a screen has a value at first composition.
- `fun userDataStream(scope: CoroutineScope): ScreenDataStream<UserData>` — Store5-backed read of the same preferences, as a `ScreenDataStream`. `userData` stays for the many call sites that just want the current value (auth, theme bootstrap).
- `val authToken: String?` — The stored credential, or null when signed out. Synchronous read; prefer a stream when the value can change under you.
- `val hasPasscode: Boolean` — Whether an app-lock passcode is set. The passcode itself is never readable — see `verifyPasscode`.
- `suspend fun verifyPasscode(candidate: String): Boolean` — True when `candidate` is the app-lock passcode. Slow on purpose; runs off the main thread.
- `val observeLanguage: Flow<LanguageConfig>` — Selected language, re-emitting on change.
- `val observeDarkThemeConfig: Flow<DarkThemeConfig>` — Dark-mode preference as a stream.
- `val observeDynamicColorPreference: Flow<Boolean>` — Whether to derive the palette from platform dynamic colour.
- `val observeScreenCapturePreference: Flow<Boolean>` — Whether screenshots and screen recording are permitted.
- `val observeAnalyticsConsent: Flow<Boolean>` — The user's consent to share usage analytics.
- `val observeCrashReportingConsent: Flow<Boolean>` — The user's consent to send crash reports.
- `suspend fun setAnalyticsConsent(granted: Boolean)` — Records the user's analytics consent — given or withdrawn.
- `suspend fun setCrashReportingConsent(granted: Boolean)` — Records the user's crash-reporting consent — given or withdrawn.
- `suspend fun setLanguage(language: LanguageConfig)` — Persists the app language.
  _…more members; read the file._

### `core/data/src/commonMain/kotlin/kpt/core/data/user/UserLogoutManager.kt`

```kotlin
interface UserLogoutManager
```
Coordinates logout across the app: wipes local state and notifies observers. Centralised so "what must be cleared on logout" is answered once. A feature clearing its own slice is how one gets missed.

<details><summary>Used in the template — <code>core/data/src/commonMain/kotlin/kpt/core/data/di/RepositoryModule.kt:62</code></summary>

```kotlin
    single<CoroutineScope> { CoroutineScope(SupervisorJob() + Dispatchers.Default) }

    single<UserLogoutManager> { UserLogoutManagerImpl(get(), get(), get()) }

    // KMPPT-107 F1: turn on at-rest encryption for the Room database by keying its SQLCipher driver
    // off the SecureVault data key. The template-owned platformDatabaseModule<T> resolves this with
    // getOrNull(), so BINDING it here is the whole opt-in — no platform builder changes. In the
```

</details>

- `val logoutEventFlow: SharedFlow<LogoutEvent>` — Observable flow of `LogoutEvent`s
- `fun logout(userId: Long, reason: LogoutReason)` — Completely logs out the given `userId`, removing all data. The `reason` indicates why the user is being logged out.
- `fun softLogout(userId: Long, reason: LogoutReason)` — Partially logs out the given `userId`. All data for the given `userId` will be removed with the exception of basic account data. The `reason` indicates why the user is being logged out.

### `core/data/src/commonMain/kotlin/kpt/core/data/user/impl/UserDataRepositoryImpl.kt`

```kotlin
class UserDataRepositoryImpl(
```
Default `UserDataRepository`.

### `core/data/src/commonMain/kotlin/kpt/core/data/user/impl/UserLogoutManagerImpl.kt`

```kotlin
class UserLogoutManagerImpl(
```
Default `UserLogoutManager`: clears every Store cache and draft row, then emits the logout event. Cache-clearing is the load-bearing half — a Store that survives logout would serve the previous user's data to the next one.

<details><summary>Used in the template — <code>core/data/src/commonMain/kotlin/kpt/core/data/di/RepositoryModule.kt:62</code></summary>

```kotlin
    single<CoroutineScope> { CoroutineScope(SupervisorJob() + Dispatchers.Default) }

    single<UserLogoutManager> { UserLogoutManagerImpl(get(), get(), get()) }

    // KMPPT-107 F1: turn on at-rest encryption for the Room database by keying its SQLCipher driver
    // off the SecureVault data key. The template-owned platformDatabaseModule<T> resolves this with
    // getOrNull(), so BINDING it here is the whole opt-in — no platform builder changes. In the
```

</details>

### `core/data/src/commonMain/kotlin/kpt/core/data/util/SharedFlowExtensions.kt`

```kotlin
fun <T> bufferedMutableSharedFlow(replay: Int = 0): MutableSharedFlow<T> = MutableSharedFlow(
```
Creates a `MutableSharedFlow` with a buffer of `Int.MAX_VALUE` and the given `replay` count.

### `core/data/src/commonMain/kotlin/kpt/core/data/watchlist/WatchlistRepository.kt`

```kotlin
interface WatchlistRepository
```
User's personal watchlist of coins — purely local persistence, no remote sync.

<details><summary>Used in the template — <code>feature/add-to-watchlist/src/commonMain/kotlin/kpt/feature/addtowatchlist/ui/AddToWatchlistViewModel.kt:41</code></summary>

```kotlin
 */
class AddToWatchlistViewModel(
    private val repository: WatchlistRepository,
    private val coinId: String,
) : BaseViewModel<Unit, Nothing, AddToWatchlistAction>(Unit) {

    private val toggleSubmitHandler = viewModelScope.submitHandler<Unit>()
```

</details>

- `fun watchlistStream(scope: CoroutineScope): ScreenDataStream<List<WatchlistItem>>` — Observe the watchlist as a Store5-backed `ScreenDataStream` (offline-local, newest-added first).
- `fun contains(coinId: String): Flow<Boolean>`
- `suspend fun add(coinId: String)` — Add a coin. Idempotent — re-adds touch the addedAtMs timestamp to "now".
- `suspend fun remove(coinId: String)` — Remove a coin. Idempotent — no-op if not present.

---

_56 type(s), 169 function(s)/property(ies); 220 carry KDoc at source; 2 authored example(s); 46 live call site(s)._
<!-- api-docs:end -->
