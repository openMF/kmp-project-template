# `core/store`

> **Layer:** core — fork-owned; a codegen target
> **Corpus surface:** `CORE_STORE.md`
> **Measured:** 60 Kotlin files, 8 test files

## Codegen contracts owned here

| annotation | processor | generates |
|---|---|---|
| `@StoreProvider` | `store-ksp` | config/AppStoreRegistry, config/AppStoreIds, di/GeneratedStoreBindings |
| `@CacheKey` | `store-ksp` | config/AppCacheKeys |

Declared in [`../../CONTRACT.yaml`](../../CONTRACT.yaml); that file is the machine-verified SoT and this table is its human projection.

## Principal types

`AmortizationCalcParams`, `AmortizationCompute`, `CloudTodoConflictResolver`, `CloudTodoIdempotency`, `CloudTodoKey`, `CloudTodoSyncOrchestrator`, `EmiCompute`, `EmiParams`, `ErrorHeadline`, `ErrorMessageOverrides`, `ForkErrorMapper`, `ForkScreenStateDefaults`, `HouseholdSyncRemote`, `InterestRateSeriesKey`  …and 5 more

<!-- scaffold:end -->

## Notes

_Authored prose below this marker is preserved by the scaffolder._

**What this module is for.** One `provide<Name>Store` function per read surface, keyed by its
`store_archetype`, returning `Store<Key, Domain>` from `core-base/store`'s `StoreFactory`. The function
IS the declaration: `@StoreProvider(id, ttl, logout)` + `@CacheKey` and `tools/store-ksp` generates the
qualifier, `AppStoreRegistry.Ttl`, `AppCacheKeys`, the Koin binding and the logout purge — nothing is
registered by hand, and a hand-built cache-key string at a call site is the defect
`cache-key-call-sites.sh` fails on. The entity→domain map lives INSIDE `SourceOfTruth.reader`, so the
store emits the DOMAIN model and no consumer ever sees a Room entity.

**Pick the archetype first** (`STORE_ARCHETYPES.yaml`, guarded by `store-archetype-coverage.sh`):
`createStore` (network + Room cache — `CoinMarketsStore`, `ExchangeRatesStore`) ·
`createOfflineMutableStore` (local-only, read + write over one table — `LoansStore`, `AlertsStore`) ·
`createMutableStore` + `Bookkeeper` + `ConflictResolver` (two-way sync — `CloudTodoStore`) ·
`createMemoryStore` (no SoT; cheap public data — `MacroIndicatorStore`) · `NETWORK_ONLY` via
`fresh(fallBackToSourceOfTruth = true)` where stale data misleads (`SpotRateLookupStore`).

**What a store is NOT.** It is not something a ViewModel or a screen touches: `core/data` wraps it in a
`ScreenDataStream` (`asScreenStream` / `asPagingScreenStream`) and that stream is the only read seam
above this module. Nor is it one read path among several — a DAO `Flow` read over rows a store already
serves is the S5-2 split-read defect (`vm-stream-idiom.sh` VS-4). The seams a fork edits are here too:
`ForkScreenStateDefaults` (brand visuals/copy for Loading/Empty/Error/NoNetwork) and `ForkErrorMapper`
(domain error → user copy). End-to-end: [`cross-cutting/store-architecture.md`](../../cross-cutting/store-architecture.md);
the ViewModel/screen half: [`core/store-implementation.md`](store-implementation.md).

<!-- api-docs:begin module=core/store sha=4aceedecf9d8a038caee6292af98301f488ac6cb -->
## API reference

_Generated from `core/store` at tree `4aceedecf9d8` by `scripts/docs/api-docs-gen.sh`._
_Do not hand-edit inside this block — re-run the generator. Authored prose belongs outside it._

### `core/store/src/commonMain/kotlin/kpt/core/store/alerts/impl/AlertMappers.kt`

```kotlin
fun AlertEntity.toPriceAlert(): PriceAlert = PriceAlert(
```
Entity ⇄ domain mappers for the price-alerts feature.

```kotlin
fun PriceAlert.toAlertEntity(): AlertEntity = AlertEntity(
```
@see toPriceAlert — the persistable inverse used by the repository's write path.

### `core/store/src/commonMain/kotlin/kpt/core/store/alerts/impl/AlertsStore.kt`

```kotlin
fun provideAlertsStore(dao: AlertDao): Store<Unit, List<PriceAlert>> = StoreFactory.createOfflineStore(
```
Build an offline-only `Store` for price alerts. Backed exclusively by `AlertDao` — there is no remote fetcher.

```kotlin
fun provideAlertsWriteStore(dao: AlertDao): MutableStore<String, PriceAlert> =
```
Per-item WRITE store for price alerts (keyed by alert id).

### `core/store/src/commonMain/kotlin/kpt/core/store/banking/impl/BillReminderMappers.kt`

```kotlin
fun BillReminderEntity.toDomain(): BillReminder = BillReminder(
```
Entity ⇄ domain mappers for the bill-reminders feature.

```kotlin
fun BillReminder.toEntity(): BillReminderEntity = BillReminderEntity(
```
@see toDomain — the persistable inverse used by the repository's write path.

### `core/store/src/commonMain/kotlin/kpt/core/store/banking/impl/BillRemindersStore.kt`

```kotlin
fun provideBillRemindersStore(dao: BillReminderDao): Store<Unit, List<BillReminder>> =
```
Build an offline-only `Store` for recurring bill reminders. Backed exclusively by `BillReminderDao` (OFFLINE_LOCAL_ONLY archetype) — bill reminders are user-created local records with no remote source.

```kotlin
fun provideBillReminderDetailStore(dao: BillReminderDao): Store<String, BillReminder> =
```
Single bill reminder by id — `OFFLINE_LOCAL_ONLY`, Room is the authority. Keyed by id rather than reusing the list store so a detail screen re-reads only its own row.

```kotlin
fun provideBillRemindersWriteStore(dao: BillReminderDao): MutableStore<String, BillReminder> =
```
Per-item WRITE store for bill reminders (keyed by bill id). Every mutation flows through `store.write` / `store.clear`, so the repository never touches the DAO for writes — the SoT writer/delete are the single DAO callers.

### `core/store/src/commonMain/kotlin/kpt/core/store/banking/impl/LoanMappers.kt`

```kotlin
fun LoanEntity.toDomain(): Loan = Loan(
```
Entity ⇄ domain mappers for the loans feature.

```kotlin
fun Loan.toEntity(): LoanEntity = LoanEntity(
```
@see toDomain — the persistable inverse used by the repository's write path.

### `core/store/src/commonMain/kotlin/kpt/core/store/banking/impl/LoansStore.kt`

```kotlin
fun provideLoansStore(dao: LoanDao): Store<Unit, List<Loan>> = StoreFactory.createOfflineStore(
```
Build an offline-only `Store` for tracked personal loans. Backed exclusively by `LoanDao` (OFFLINE_LOCAL_ONLY archetype) — loans are user-managed local records with no remote sync.

```kotlin
fun provideLoanDetailStore(dao: LoanDao): Store<String, Loan> = StoreFactory.createOfflineStore(
```
Single loan by id — `OFFLINE_LOCAL_ONLY`, Room is the authority.

```kotlin
fun provideLoansWriteStore(dao: LoanDao): MutableStore<String, Loan> =
```
Per-item WRITE store for loans (keyed by loan id). Every mutation flows through `store.write` / `store.clear`, so the repository never touches the DAO — the SoT writer/delete are the single DAO callers.

### `core/store/src/commonMain/kotlin/kpt/core/store/calc/impl/AmortizationCalcStore.kt`

```kotlin
data class AmortizationCalcParams(
```
Store key for one amortization calculation — the calculator's inputs. An amortization schedule for a 240-month loan is a 240-row list rebuilt on every keystroke when it is derived straight off a form `StateFlow`.

<details><summary>Used in the template — <code>feature/calculators/src/commonMain/kotlin/kpt/feature/calculators/amortizationcalc/AmortizationViewModel.kt:59</code></summary>

```kotlin
     */
    val breakdown: ScreenDataStream<AmortizationBreakdown> = stateFlow
        .map { AmortizationCalcParams(it.principal, it.ratePercent, it.tenureMonths) }
        .switchScreenStream { params ->
            // Incomplete inputs are Empty (a null build), not Error — the user hasn't finished typing.
            if (params.isComputable) calcRepository.breakdownStream(params, viewModelScope) else null
        }
```

</details>

```kotlin
fun interface AmortizationCompute
```
The compute PORT for the amortization store.

```kotlin
fun provideAmortizationCalcStore(
```
Amortization schedule for a loan — `MEMORY_ONLY`, computed rather than fetched.

### `core/store/src/commonMain/kotlin/kpt/core/store/cloudtodo/impl/CloudTodoConflictResolver.kt`

```kotlin
class CloudTodoConflictResolver(
```
The named conflict surface for the cloud-todo MUTABLE archetype (S5-CONFLICT).

<details><summary>Used in the template — <code>core/store/src/commonMain/kotlin/kpt/core/store/cloudtodo/impl/CloudTodoStore.kt:101</code></summary>

```kotlin
    bookkeeper: Bookkeeper<CloudTodoKey>,
): MutableStore<CloudTodoKey, CloudTodo> {
    val conflictResolver = CloudTodoConflictResolver()
    val idempotency = CloudTodoIdempotency()

    val converter = Converter.Builder<CloudTodoDto, CloudTodoEntity, CloudTodo>()
        // fetch -> SoT: network DTO mapped through domain to the Room entity.
```

</details>

### `core/store/src/commonMain/kotlin/kpt/core/store/cloudtodo/impl/CloudTodoIdempotency.kt`

```kotlin
class CloudTodoIdempotency
```
One idempotency key per in-flight cloud-todo write — the `idempotent-submit` showcase. The contract `IdempotencyKey` documents: generate ONE key per user intent and send the SAME key on every retry of that intent.

<details><summary>Used in the template — <code>core/store/src/commonMain/kotlin/kpt/core/store/cloudtodo/impl/CloudTodoStore.kt:102</code></summary>

```kotlin
): MutableStore<CloudTodoKey, CloudTodo> {
    val conflictResolver = CloudTodoConflictResolver()
    val idempotency = CloudTodoIdempotency()

    val converter = Converter.Builder<CloudTodoDto, CloudTodoEntity, CloudTodo>()
        // fetch -> SoT: network DTO mapped through domain to the Room entity.
        .fromNetworkToLocal { network: CloudTodoDto -> network.toDomain().toEntity() }
```

</details>

### `core/store/src/commonMain/kotlin/kpt/core/store/cloudtodo/impl/CloudTodoKey.kt`

```kotlin
data class CloudTodoKey(val id: Int)
```
Single-todo Store5 key (jsonplaceholder addresses todos by numeric id).

<details><summary>Used in the template — <code>core/data/src/commonMain/kotlin/kpt/core/data/cloudtodo/CloudTodoDataProviders.kt:44</code></summary>

```kotlin
 */
@DataProvider
fun provideCloudTodoBookkeeper(dao: BookkeeperDao): Bookkeeper<CloudTodoKey> =
    RoomBookkeeper(dao = dao, keySerializer = { "$CLOUD_TODO_KEY_PREFIX${it.id}" })

/**
 * A SECOND bookkeeper, for pending DELETE tombstones, under its own prefix and qualifier.
```

</details>

### `core/store/src/commonMain/kotlin/kpt/core/store/cloudtodo/impl/CloudTodoStore.kt`

```kotlin
fun provideCloudTodoReadStore(
```
cloud-todo READ store (`createStore`) — the offline-first read half of the MUTABLE archetype.

```kotlin
fun provideCloudTodoListStore(api: JsonPlaceholderApi): Store<OwnerScope, List<CloudTodo>> =
```
cloud-todo OWNER-SCOPED list — the `owner-scoped-store` showcase.

```kotlin
fun provideCloudTodoStore(
```
cloud-todo — the toolkit's **MUTABLE (offline-write) Store5 archetype** showcase, and the only demo that writes back to a server (jsonplaceholder `/todos` accepts PUT).

### `core/store/src/commonMain/kotlin/kpt/core/store/cloudtodo/impl/CloudTodoSyncOrchestrator.kt`

```kotlin
class CloudTodoSyncOrchestrator(
```
Drains the cloud-todo write backlog when connectivity returns (S5-SYNC). The MUTABLE archetype records a failed write through its `Bookkeeper` — but recording is only half of offline-first.

<details><summary>Used in the template — <code>core/data/src/commonMain/kotlin/kpt/core/data/cloudtodo/CloudTodoDataProviders.kt:93</code></summary>

```kotlin
 */
@DataProvider(createdAtStart = true)
fun provideCloudTodoSyncOrchestrator(
    scope: CoroutineScope,
    networkMonitor: NetworkMonitor,
    bookkeeperDao: BookkeeperDao,
    bookkeeper: Bookkeeper<CloudTodoKey>,
```

</details>

```kotlin
fun String.toCloudTodoKeyOrNull(): CloudTodoKey? =
```
Parse a bookkeeper key back into a `CloudTodoKey`, or `null` when it belongs to a different store.

```kotlin
fun String.toCloudTodoDeleteKeyOrNull(): CloudTodoKey? =
```
Parse a DELETE-tombstone bookkeeper key back into a `CloudTodoKey`, or `null` for any other row. Must stay in step with the `keySerializer` in `provideCloudTodoDeleteBookkeeper` (core/data).

### `core/store/src/commonMain/kotlin/kpt/core/store/config/ForkErrorMapper.kt`

```kotlin
object ForkErrorMapper : ErrorMessageOverrides
```
THE FORK'S domain-error copy. Neutral on the template — this is yours to fill.

<details><summary>Example</summary>

```kotlin
object ForkErrorMapper : ErrorMessageOverrides {
    override fun message(error: Throwable): String? = when (error) {
        is InsufficientFundsException -> "Not enough balance for this transfer."
        is CardDeclinedException -> "That card was declined. Try another payment method."
        else -> null
    }
}
```

</details>

<details><summary>Used in the template — <code>core/store/src/commonMain/kotlin/kpt/core/store/config/KptErrorMapper.kt:118</code></summary>

```kotlin
    val forbiddenCopy = stringResource(Res.string.error_category_forbidden)
    val genericCopy = stringResource(Res.string.error_category_generic)
    val projectCopy = ForkErrorMapper::message
    return remember(
        networkCopy,
        connectTimeoutCopy,
        readTimeoutCopy,
```

</details>

### `core/store/src/commonMain/kotlin/kpt/core/store/config/ForkScreenStateDefaults.kt`

```kotlin
object ForkScreenStateDefaults : ScreenStateOverrides
```
THE FORK'S branding for the shared empty / error / no-network / loading visuals. Neutral on the template — this is yours to fill. Implements the TEMPLATE-owned `ScreenStateOverrides`.

<details><summary>Example</summary>

```kotlin
object ForkScreenStateDefaults : ScreenStateOverrides {
    override fun customize(defaults: ScreenStateDefaults): ScreenStateDefaults = defaults.copy(
        empty = defaults.empty.copy(visual = ScreenStateVisual.Lottie(spec = MyBrandAnimations.empty)),
        error = defaults.error.copy(onShown = { e -> AppTelemetry.recordError("screen_state_error", e) }),
    )
}
```

</details>

<details><summary>Used in the template — <code>core/store/src/commonMain/kotlin/kpt/core/store/config/KptScreenStateDefaults.kt:111</code></summary>

```kotlin
                retryText = nonetRetry,
            ),
        ).let(ForkScreenStateDefaults::customize).keepForkErrorOverrides(errorConfig)
    }
}

/**
```

</details>

### `core/store/src/commonMain/kotlin/kpt/core/store/config/KptErrorMapper.kt`

```kotlin
fun errorCategoryToken(error: Throwable): String = when (val cat = categorize(error))
```
Application-level error → user-facing message mapper. ONE source of user-facing copy: `rememberAppErrorMessageFor`, which resolves every `ErrorCategory` through `stringResource(...)`.

```kotlin
interface ErrorMessageOverrides
```
The fork's error-copy extension point, declared HERE so it is TEMPLATE-owned and full-copied by every sync. `ForkErrorMapper` implements it and is the only fork-owned half.

<details><summary>Used in the template — <code>core/store/src/commonMain/kotlin/kpt/core/store/config/ForkErrorMapper.kt:50</code></summary>

```kotlin
 * stop refetching. Declare the key on its store instead.
 */
object ForkErrorMapper : ErrorMessageOverrides
```

</details>

- `fun message(error: Throwable): String? = null` — Fork copy for `error`, or null to fall through to the framework's categorised message.
- `fun title(error: Throwable): String? = null` — Fork headline for `error`, or null to fall through to the framework's per-category headline (and, for categories without one, the configured error title).

```kotlin
fun rememberAppErrorMessageFor(): (Throwable) -> String
```
Composable factory that resolves per-category copy via `stringResource(...)`, returning a pure-Kotlin `(Throwable) -> String` lambda safe to pass through to `kpt.core.base.ui.screen.ScreenStateError.messageFor` (which is invoked from inside composition where these strings are already memoised). Reuses `categorize` to bucket the error, then picks the localized string.

```kotlin
fun rememberAppErrorTitleFor(): (Throwable) -> String?
```
Composable factory for `kpt.core.base.ui.screen.ScreenStateError.titleFor`: a localized headline per `ErrorCategory`, so a 404 does not read "Something went wrong" above a not-found message.

### `core/store/src/commonMain/kotlin/kpt/core/store/config/KptScreenStateDefaults.kt`

```kotlin
fun appScreenStateDefaults(): ScreenStateDefaults
```
TEMPLATE-OWNED framework defaults. Brand your app in `ForkScreenStateDefaults` instead — do NOT edit this file. It used to say "!!

```kotlin
interface ScreenStateOverrides
```
The fork's screen-state branding extension point, declared HERE so it is TEMPLATE-owned and full-copied by every sync. `ForkScreenStateDefaults` implements it and is the only fork-owned half.

<details><summary>Used in the template — <code>core/store/src/commonMain/kotlin/kpt/core/store/config/ForkScreenStateDefaults.kt:39</code></summary>

```kotlin
 * that introduces it.
 */
object ForkScreenStateDefaults : ScreenStateOverrides
```

</details>

- `fun customize(defaults: ScreenStateDefaults): ScreenStateDefaults = defaults` — Return `defaults` with the fork's branding applied, or `defaults` unchanged.

### `core/store/src/commonMain/kotlin/kpt/core/store/crypto/impl/CoinDetailStore.kt`

```kotlin
fun provideCoinDetailStore(
```
Single coin's detail from CoinGecko — `NETWORK_WITH_CACHE`, Room as the offline fallback.

### `core/store/src/commonMain/kotlin/kpt/core/store/crypto/impl/CoinMarketsStore.kt`

```kotlin
fun provideCoinMarketsStore(
```
Paged coin-market list — `NETWORK_WITH_CACHE`, keyed by `PageKey` and read via `asPagingScreenStream`. The write path replaces a page atomically, so a scrolling reader never observes a half-empty page.

### `core/store/src/commonMain/kotlin/kpt/core/store/currency/impl/ExchangeRatesStore.kt`

```kotlin
fun provideExchangeRatesStore(
```
FX rates by base currency — `NETWORK_WITH_CACHE`; the TTL is what keeps call volume inside the provider's free quota.

### `core/store/src/commonMain/kotlin/kpt/core/store/currency/impl/RateHistoryStore.kt`

```kotlin
fun provideRateHistoryStore(
```
Historical FX series for a (from, to, window) key — `NETWORK_WITH_CACHE`. Widening the window is a NEW key and therefore a full re-fetch, not a page append: the series is windowed, never paged.

### `core/store/src/commonMain/kotlin/kpt/core/store/debts/impl/DebtMappers.kt`

```kotlin
fun DebtEntity.toDomain(): Debt = Debt(
```
Entity → domain for a debt.

```kotlin
fun Debt.toEntity(): DebtEntity = DebtEntity(
```
Domain → entity for a debt.

```kotlin
fun DebtPaymentEntity.toDomain(): DebtPayment = DebtPayment(
```
Entity → domain for a payment.

```kotlin
fun DebtPayment.toEntity(): DebtPaymentEntity = DebtPaymentEntity(
```
Domain → entity for a payment.

### `core/store/src/commonMain/kotlin/kpt/core/store/debts/impl/DebtsStore.kt`

```kotlin
fun provideDebtsStore(dao: DebtDao): Store<Unit, List<Debt>> = StoreFactory.createOfflineStore(
```
Build an offline-only `Store` for all debts (F4). Backed exclusively by `DebtDao` (OFFLINE_LOCAL_ONLY archetype). Key `Unit` returns every debt; the repository folds each into a DebtPayoff and the ViewModel reorders by payoff strategy.

```kotlin
fun provideDebtDetailStore(dao: DebtDao): Store<String, Debt> = StoreFactory.createOfflineStore(
```
_No KDoc at source._

```kotlin
fun provideDebtsWriteStore(dao: DebtDao): MutableStore<String, Debt> =
```
Per-item WRITE store for debts (keyed by debt id). Every debt mutation flows through `store.write` / `store.clear`, so the repository never touches the DAO for upsert/delete.

```kotlin
fun provideDebtPaymentsWriteStore(dao: DebtPaymentDao): MutableStore<String, DebtPayment> =
```
Per-item WRITE store for debt payments (keyed by payment id). Payments are append-only; the repository writes each via `store.write`, keeping mutations on the store path. Local-only.

```kotlin
fun provideDebtPaymentsReadStore(dao: DebtPaymentDao): Store<Unit, List<DebtPayment>> =
```
Paired read `Store` for debt payments — its only job is to carry the logout purge for the payments table.

### `core/store/src/commonMain/kotlin/kpt/core/store/di/ForkStoreModule.kt`

```kotlin
val ForkStoreModule = module
```
THE FORK'S store-layer DI seam. Empty on the neutral template — this is yours to fill.

<details><summary>Example</summary>

```kotlin
@StoreProvider(id = "myThing", ttl = "5m")
@CacheKey(name = "LIST", key = "myThing")
fun provideMyThingStore(api: MyApi, dao: MyDao): Store<Unit, List<MyThing>> = …
val ForkStoreModule = module {
    single<DraftInventory> { MyForkDraftInventory(draftDao = get(), audit = get()) }
}
```

</details>

### `core/store/src/commonMain/kotlin/kpt/core/store/di/KptStoreModule.kt`

```kotlin
val appStoreModule: Module = module
```
App-level Store wiring — FRAMEWORK ONLY.

<details><summary>Example</summary>

```kotlin
@StoreProvider(id = "myThing", ttl = "5m")
@CacheKey(name = "LIST", key = "myThing")
fun provideMyThingStore(api: MyApi, dao: MyDao): Store<Unit, List<MyThing>> = …
startKoin { modules(appStoreModule, /* … */) }
```

</details>

### `core/store/src/commonMain/kotlin/kpt/core/store/economic/impl/InterestRateSeriesKey.kt`

```kotlin
data class InterestRateSeriesKey(
```
Composite key identifying a single FRED series request.

<details><summary>Used in the template — <code>feature/home/src/commonMain/kotlin/kpt/feature/home/demo/ui/HomeViewModel.kt:160</code></summary>

```kotlin

        /** Effective Federal Funds Rate — the overnight bank-to-bank lending rate. */
        val FedFundsKey: InterestRateSeriesKey = InterestRateSeriesKey(
            seriesId = "DFF",
            name = "Federal Funds Rate",
            unit = "%",
            days = 30,
```

</details>

### `core/store/src/commonMain/kotlin/kpt/core/store/economic/impl/InterestRateSeriesStore.kt`

```kotlin
fun provideInterestRateSeriesStore(
```
Build a `Store` for FRED interest-rate series with `InterestRateSeriesDao`-backed offline cache (NETWORK_WITH_CACHE archetype). Previously in-memory only.

### `core/store/src/commonMain/kotlin/kpt/core/store/economic/impl/MacroIndicatorKey.kt`

```kotlin
data class MacroIndicatorKey(
```
Composite key identifying a single World Bank macro-indicator request.

<details><summary>Used in the template — <code>feature/macro/src/commonMain/kotlin/kpt/feature/macro/ui/CountryMacroViewModel.kt:52</code></summary>

```kotlin
        countryCode.switchScreenStream { code ->
            repository.macroIndicatorStream(
                key = MacroIndicatorKey(countryCode = code, indicator = kind),
                scope = viewModelScope,
            )
        }
```

</details>

### `core/store/src/commonMain/kotlin/kpt/core/store/economic/impl/MacroIndicatorStore.kt`

```kotlin
fun provideMacroIndicatorStore(
```
World Bank macro indicator for a (country, indicator) key — `NETWORK_WITH_CACHE` with a long TTL, since the underlying series updates at most quarterly. Build an in-memory `Store` for World Bank macro indicators.

### `core/store/src/commonMain/kotlin/kpt/core/store/emi/impl/EmiStore.kt`

```kotlin
data class EmiParams(
```
The Store key for a single EMI computation — the calculator's inputs. A calculator has no remote resource to key on, so the INPUTS are the key: two identical parameter sets are the same cache entry, and changing any field is a new entry.

<details><summary>Used in the template — <code>feature/emi-calculator/src/commonMain/kotlin/kpt/feature/emicalculator/ui/EmiCalculatorViewModel.kt:35</code></summary>

```kotlin
    /** The computed EMI, derived from [stateFlow] so it cannot disagree with the inputs on screen. */
    val emi: ScreenDataStream<EmiResult> = stateFlow
        .map { EmiParams(it.principal, it.ratePercent, it.tenureMonths) }
        .switchScreenStream { params ->
            // Incomplete inputs are Empty (a null build), not Error — the user simply hasn't finished
            // typing. Emitting Error here would render a failure for a valid in-progress form.
            if (params.isComputable) repository.emiStream(params, viewModelScope) else null
```

</details>

```kotlin
fun interface EmiCompute
```
The compute PORT for the EMI store.

```kotlin
fun provideEmiStore(compute: EmiCompute): Store<EmiParams, EmiResult> =
```
EMI calculation — `MEMORY_ONLY` over a pure `core/domain` use-case. The parameter set IS the cache key, so a repeated calculation is served from cache and the result reaches the screen as a `ScreenState` like every other read surface.

### `core/store/src/commonMain/kotlin/kpt/core/store/exchange/impl/SpotRateLookupStore.kt`

```kotlin
fun provideSpotRateLookupStore(
```
Build a network-backed `Store` for spot (current) exchange-rate lookups.

### `core/store/src/commonMain/kotlin/kpt/core/store/goals/impl/GoalMappers.kt`

```kotlin
fun GoalEntity.toDomain(): Goal = Goal(
```
Entity → domain for a goal.

```kotlin
fun Goal.toEntity(): GoalEntity = GoalEntity(
```
Domain → entity for a goal.

```kotlin
fun GoalContributionEntity.toDomain(): GoalContribution = GoalContribution(
```
Entity → domain for a contribution.

```kotlin
fun GoalContribution.toEntity(): GoalContributionEntity = GoalContributionEntity(
```
Domain → entity for a contribution.

### `core/store/src/commonMain/kotlin/kpt/core/store/goals/impl/GoalsStore.kt`

```kotlin
fun provideGoalsStore(dao: GoalDao): Store<Unit, List<Goal>> = StoreFactory.createOfflineStore(
```
Build an offline-only `Store` for all savings goals (F3). Backed exclusively by `GoalDao` (OFFLINE_LOCAL_ONLY archetype) — goals are user-managed local records with no remote sync.

```kotlin
fun provideGoalDetailStore(dao: GoalDao): Store<String, Goal> = StoreFactory.createOfflineStore(
```
_No KDoc at source._

```kotlin
fun provideGoalsWriteStore(dao: GoalDao): MutableStore<String, Goal> =
```
Per-item WRITE store for goals (keyed by goal id). Every goal mutation flows through `store.write` / `store.clear`, so the repository never touches the DAO for upsert/delete.

```kotlin
fun provideGoalContributionsWriteStore(dao: GoalContributionDao): MutableStore<String, GoalContribution> =
```
Per-item WRITE store for goal contributions (keyed by contribution id). Contributions are append-only; the repository writes each via `store.write`, keeping mutations on the store path (never a raw DAO insert). Local-only.

```kotlin
fun provideGoalContributionsReadStore(dao: GoalContributionDao): Store<Unit, List<GoalContribution>> =
```
Paired read `Store` for goal contributions — carries the logout purge for the contributions table.

### `core/store/src/commonMain/kotlin/kpt/core/store/household/impl/HouseholdMappers.kt`

```kotlin
fun HouseholdEntity.toDomain(): Household = Household(
```
Entity → domain for a household (F8).

```kotlin
fun Household.toEntity(): HouseholdEntity = HouseholdEntity(
```
Domain → entity for a household (F8).

```kotlin
fun HouseholdMemberEntity.toDomain(): HouseholdMember = HouseholdMember(
```
Entity → domain for a household member (F8).

```kotlin
fun HouseholdMember.toEntity(): HouseholdMemberEntity = HouseholdMemberEntity(
```
Domain → entity for a household member (F8).

```kotlin
fun SharedExpenseEntity.toDomain(): SharedExpense = SharedExpense(
```
Entity → domain for a shared expense (F8).

```kotlin
fun SharedExpense.toEntity(): SharedExpenseEntity = SharedExpenseEntity(
```
Domain → entity for a shared expense (F8).

### `core/store/src/commonMain/kotlin/kpt/core/store/household/impl/HouseholdStore.kt`

```kotlin
fun provideHouseholdsStore(dao: HouseholdDao): Store<Unit, List<Household>> =
```
Offline-only read `Store` for the current household (F8). The demo keeps at most one; key `Unit` returns it as a (possibly empty) list so the Empty state is a simple `isEmpty()` at the repository.

```kotlin
fun provideHouseholdMembersStore(dao: HouseholdMemberDao): Store<String, List<HouseholdMember>> =
```
Offline-only read `Store` for a household's members, keyed by household id (F8).

```kotlin
fun provideSharedExpensesStore(dao: SharedExpenseDao): Store<String, List<SharedExpense>> =
```
Offline-only read `Store` for a household's shared expenses, keyed by household id (F8).

```kotlin
fun provideHouseholdWriteStore(dao: HouseholdDao): MutableStore<String, Household> =
```
Per-item WRITE store for the household record (F8) — household creation + the cloud-sync toggle flow through `store.write`, so the repository never calls the DAO for the write.

```kotlin
fun provideHouseholdMemberWriteStore(dao: HouseholdMemberDao): MutableStore<String, HouseholdMember> =
```
Per-item WRITE store for household members (F8) — invite-accept + seed adds go through `store.write`.

```kotlin
fun provideSharedExpenseWriteStore(dao: SharedExpenseDao): MutableStore<String, SharedExpense> =
```
Per-item WRITE store for shared expenses (F8) — the MUTABLE archetype's write path. Every expense mutation (add + sync-state transition) flows through `store.write`, keeping the repository off the DAO.

### `core/store/src/commonMain/kotlin/kpt/core/store/household/impl/HouseholdSyncRemote.kt`

```kotlin
class HouseholdSyncRemote
```
The household cloud-sync DEMO remote (F8).

<details><summary>Used in the template — <code>core/data/src/commonMain/kotlin/kpt/core/data/household/HouseholdDataProviders.kt:21</code></summary>

```kotlin
 */
@DataProvider
fun provideHouseholdSyncRemote(): HouseholdSyncRemote = HouseholdSyncRemote()
```

</details>

### `core/store/src/commonMain/kotlin/kpt/core/store/household/impl/SharedExpenseConflictResolver.kt`

```kotlin
class SharedExpenseConflictResolver(
```
The named conflict surface for the household cloud-sync showcase (S5-CONFLICT), mirroring `CloudTodoConflictResolver`.

<details><summary>Used in the template — <code>core/data/src/commonMain/kotlin/kpt/core/data/household/impl/HouseholdRepositoryImpl.kt:81</code></summary>

```kotlin
) : HouseholdRepository {

    private val conflictResolver = SharedExpenseConflictResolver()

    @Volatile
    private var lastSyncedMs: Long? = null
```

</details>

### `core/store/src/commonMain/kotlin/kpt/core/store/investments/impl/InvestmentMappers.kt`

```kotlin
fun HoldingEntity.toDomain(): Holding = Holding(
```
Entity → domain for a holding.

```kotlin
fun Holding.toEntity(): HoldingEntity = HoldingEntity(
```
Domain → entity for a holding.

```kotlin
fun WatchSymbolEntity.toDomain(): WatchSymbol = WatchSymbol(
```
Entity → domain for a watched symbol.

```kotlin
fun WatchSymbol.toEntity(): WatchSymbolEntity = WatchSymbolEntity(
```
Domain → entity for a watched symbol.

```kotlin
fun QuoteEntity.toDomain(): Quote = Quote(
```
Entity → domain for a cached quote.

```kotlin
fun Quote.toEntity(): QuoteEntity = QuoteEntity(
```
Domain → entity for a cached quote.

### `core/store/src/commonMain/kotlin/kpt/core/store/investments/impl/InvestmentsStore.kt`

```kotlin
fun provideHoldingsStore(dao: HoldingDao): Store<Unit, List<Holding>> = StoreFactory.createOfflineStore(
```
Offline-only `Store` for all holdings (F6). OFFLINE_LOCAL_ONLY — the live price is layered on in-domain from the networked `providePricesStore`. Key `Unit` returns every holding.

```kotlin
fun provideHoldingDetailStore(dao: HoldingDao): Store<String, Holding> = StoreFactory.createOfflineStore(
```
_No KDoc at source._

```kotlin
fun provideHoldingsWriteStore(dao: HoldingDao): MutableStore<String, Holding> =
```
Per-item WRITE store for holdings (keyed by id). Every mutation flows through `store.write` / `store.clear`, so the repository never touches the DAO for upsert/delete.

```kotlin
fun provideWatchSymbolsStore(dao: WatchSymbolDao): Store<Unit, List<WatchSymbol>> =
```
Offline-only `Store` for the watchlist (F6). Key `Unit` returns every watched symbol.

```kotlin
fun provideWatchSymbolsWriteStore(dao: WatchSymbolDao): MutableStore<String, WatchSymbol> =
```
Per-item WRITE store for watchlist symbols (keyed by id). Adds/removes flow through the store.

### `core/store/src/commonMain/kotlin/kpt/core/store/investments/impl/PricesStore.kt`

```kotlin
fun providePricesStore(
```
Live price feed for the F6 Investments portfolio — `NETWORK_WITH_CACHE`, keyed by a comma-joined sorted set of symbols (CoinGecko coin ids). Reuses the CoinGecko client lineage via `CoinGeckoApi`.

### `core/store/src/commonMain/kotlin/kpt/core/store/ledger/impl/BudgetsStore.kt`

```kotlin
fun provideBudgetsStore(dao: BudgetDao): Store<String, List<Budget>> =
```
Build an offline-only `Store` for one month's per-category budgets (F2). Backed exclusively by `BudgetDao` (OFFLINE_LOCAL_ONLY archetype).

```kotlin
fun provideBudgetsWriteStore(dao: BudgetDao): MutableStore<String, Budget> =
```
Per-item WRITE store for budgets (keyed by budget id). Every mutation flows through `store.write` / `store.clear`. Local-only (`StoreFactory.createOfflineMutableStore`).

### `core/store/src/commonMain/kotlin/kpt/core/store/ledger/impl/TransactionMappers.kt`

```kotlin
fun TransactionEntity.toDomain(): Transaction = Transaction(
```
Entity ⇄ domain mappers for the ledger feature (F2).

```kotlin
fun Transaction.toEntity(): TransactionEntity = TransactionEntity(
```
@see toDomain — the persistable inverse; recomputes the `yearMonth` bucket from `occurredAtMs`.

```kotlin
fun BudgetEntity.toDomain(): Budget = Budget(
```
Entity → domain for a budget.

```kotlin
fun Budget.toEntity(): BudgetEntity = BudgetEntity(
```
Domain → entity for a budget's write path.

### `core/store/src/commonMain/kotlin/kpt/core/store/ledger/impl/TransactionsStore.kt`

```kotlin
fun provideTransactionsStore(dao: TransactionDao): Store<String, List<Transaction>> =
```
Build an offline-only `Store` for one month's ledger transactions (F2). Backed exclusively by `TransactionDao` (OFFLINE_LOCAL_ONLY archetype) — transactions are user-managed local records with no remote sync.

```kotlin
fun provideTransactionDetailStore(dao: TransactionDao): Store<String, Transaction> =
```
_No KDoc at source._

```kotlin
fun provideTransactionsWriteStore(dao: TransactionDao): MutableStore<String, Transaction> =
```
Per-item WRITE store for transactions (keyed by transaction id). Every mutation flows through `store.write` / `store.clear`, so the repository never touches the DAO for upsert/delete directly.

### `core/store/src/commonMain/kotlin/kpt/core/store/money/impl/AccountMappers.kt`

```kotlin
fun AccountEntity.toDomain(): Account = Account(
```
Entity ⇄ domain mappers for the accounts feature.

```kotlin
fun Account.toEntity(): AccountEntity = AccountEntity(
```
@see toDomain — the persistable inverse used by the repository's write path.

### `core/store/src/commonMain/kotlin/kpt/core/store/money/impl/AccountsStore.kt`

```kotlin
fun provideAccountsStore(dao: AccountDao): Store<Unit, List<Account>> = StoreFactory.createOfflineStore(
```
Build an offline-only `Store` for the user's manual accounts. Backed exclusively by `AccountDao` (OFFLINE_LOCAL_ONLY archetype) — accounts are user-managed local records with no remote sync.

```kotlin
fun provideAccountDetailStore(dao: AccountDao): Store<String, Account> = StoreFactory.createOfflineStore(
```
_No KDoc at source._

```kotlin
fun provideAccountsWriteStore(dao: AccountDao): MutableStore<String, Account> =
```
Per-item WRITE store for accounts (keyed by account id). Every account mutation flows through `store.write` / `store.clear`, so the repository never touches the DAO for upsert/delete — the SoT writer/delete are the single DAO callers.

### `core/store/src/commonMain/kotlin/kpt/core/store/money/impl/BalanceSnapshotMappers.kt`

```kotlin
fun BalanceSnapshotEntity.toDomain(): BalanceSnapshot = BalanceSnapshot(
```
Entity ⇄ domain mappers for balance snapshots — the account's balance history.

```kotlin
fun BalanceSnapshot.toEntity(): BalanceSnapshotEntity = BalanceSnapshotEntity(
```
@see toDomain — the persistable inverse used when recording a new balance.

### `core/store/src/commonMain/kotlin/kpt/core/store/prefs/impl/UserDataStore.kt`

```kotlin
fun interface UserDataSource
```
The read PORT for the user-preferences store. The preferences themselves live in `core/datastore`, which `core/store` does not depend on (and must not — `core/datastore` sits beside it in the layer order, not below).

```kotlin
fun provideUserDataStore(source: UserDataSource): Store<Unit, UserData> =
```
OFFLINE_LOCAL_ONLY Store5 store over user preferences (`feature_profile.combo_id: local_only_prefs`).

### `core/store/src/commonMain/kotlin/kpt/core/store/profile/impl/ProfileStore.kt`

```kotlin
fun interface ProfileInfoSource
```
The read PORT for the profile store. The template's profile data is the app display name, which comes from `AppInfo` in `core-base/ui` — a Compose-side module `core/store` does not depend on.

```kotlin
fun provideProfileStore(source: ProfileInfoSource): Store<Unit, ProfileInfo> =
```
MEMORY_ONLY Store5 store for the profile screen (`feature_profile.combo_id: static_content`). The template's profile is a static local placeholder, so this store is deliberately thin — its value is the SEAM, not the caching.

### `core/store/src/commonMain/kotlin/kpt/core/store/security/impl/VaultMappers.kt`

```kotlin
fun VaultDocumentEntity.toDomain(): VaultDocument = VaultDocument(
```
Entity → domain for a vault document (F9).

```kotlin
fun VaultDocument.toEntity(): VaultDocumentEntity = VaultDocumentEntity(
```
Domain → entity for a vault document (F9).

```kotlin
fun SecuritySettingsEntity.toDomain(): SecuritySettings = SecuritySettings(analyticsConsent = analyticsConsent)
```
Entity → domain for the security settings (F9).

```kotlin
fun SecuritySettings.toEntity(id: String): SecuritySettingsEntity =
```
Domain → entity for the security settings (F9), under the fixed single-row id.

### `core/store/src/commonMain/kotlin/kpt/core/store/security/impl/VaultStore.kt`

```kotlin
fun provideVaultDocumentsStore(dao: VaultDocumentDao): Store<Unit, List<VaultDocument>> =
```
Offline-only read `Store` for the whole document vault (F9). OFFLINE_LOCAL_ONLY.

```kotlin
fun provideVaultDocumentWriteStore(dao: VaultDocumentDao): MutableStore<String, VaultDocument> =
```
Per-item WRITE store for vault documents (F9) — add / delete flow through `store.write` / `store.clear`.

```kotlin
fun provideSecuritySettingsWriteStore(dao: SecuritySettingsDao): MutableStore<String, SecuritySettings> =
```
Per-item WRITE store for the single-row security settings (F9). The analytics-consent toggle flows through `store.write`, keyed by the fixed `SECURITY_SETTINGS_ID`.

```kotlin
fun provideSecuritySettingsReadStore(dao: SecuritySettingsDao): Store<String, SecuritySettings> =
```
Paired read `Store` for the security settings — carries the logout purge for the settings row.

### `core/store/src/commonMain/kotlin/kpt/core/store/subscriptions/impl/SubscriptionMappers.kt`

```kotlin
fun SubscriptionEntity.toDomain(): Subscription = Subscription(
```
Entity → domain for a subscription.

```kotlin
fun Subscription.toEntity(): SubscriptionEntity = SubscriptionEntity(
```
Domain → entity for a subscription.

```kotlin
fun SubscriptionPaymentEntity.toDomain(): SubscriptionPayment = SubscriptionPayment(
```
Entity → domain for a payment.

```kotlin
fun SubscriptionPayment.toEntity(): SubscriptionPaymentEntity = SubscriptionPaymentEntity(
```
Domain → entity for a payment.

### `core/store/src/commonMain/kotlin/kpt/core/store/subscriptions/impl/SubscriptionsStore.kt`

```kotlin
fun provideSubscriptionsStore(dao: SubscriptionDao): Store<Unit, List<Subscription>> =
```
Build an offline-only `Store` for all subscriptions (F5). Backed exclusively by `SubscriptionDao` (OFFLINE_LOCAL_ONLY archetype).

```kotlin
fun provideSubscriptionDetailStore(dao: SubscriptionDao): Store<String, Subscription> =
```
_No KDoc at source._

```kotlin
fun provideSubscriptionsWriteStore(dao: SubscriptionDao): MutableStore<String, Subscription> =
```
Per-item WRITE store for subscriptions (keyed by id). Every mutation flows through `store.write` / `store.clear`, so the repository never touches the DAO for upsert/delete.

```kotlin
fun provideSubscriptionPaymentsWriteStore(
```
Per-item WRITE store for subscription payments (keyed by payment id). Payments are append-only; the repository writes each via `store.write`, keeping mutations on the store path. Local-only.

```kotlin
fun provideSubscriptionPaymentsReadStore(dao: SubscriptionPaymentDao): Store<Unit, List<SubscriptionPayment>> =
```
Paired read `Store` for subscription payments — carries the logout purge for the payments table.

### `core/store/src/commonMain/kotlin/kpt/core/store/watchlist/impl/WatchlistStore.kt`

```kotlin
fun provideWatchlistStore(dao: WatchlistDao): Store<Unit, List<WatchlistItem>> = StoreFactory.createOfflineStore(
```
Offline-only `Store` for the personal watchlist (`read_local_list` demo). Backed exclusively by `WatchlistDao` — no remote fetcher.

```kotlin
fun provideWatchlistWriteStore(dao: WatchlistDao): MutableStore<String, WatchlistItem> =
```
Per-item WRITE store for the watchlist (keyed by coin id).

---

_14 type(s), 120 function(s)/property(ies); 128 carry KDoc at source; 4 authored example(s); 14 live call site(s)._
<!-- api-docs:end -->
