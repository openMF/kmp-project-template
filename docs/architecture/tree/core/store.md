# `core/store`

> **Layer:** core — fork-owned; a codegen target
> **Corpus surface:** `CORE_STORE.md`
> **Measured:** 38 Kotlin files, 7 test files

## Codegen contracts owned here

| annotation | processor | generates |
|---|---|---|
| `@StoreProvider` | `store-ksp` | config/AppStoreRegistry, config/AppStoreIds, di/GeneratedStoreBindings |
| `@CacheKey` | `store-ksp` | config/AppCacheKeys |

Declared in [`../../CONTRACT.yaml`](../../CONTRACT.yaml); that file is the machine-verified SoT and this table is its human projection.

## Principal types

`AmortizationCalcParams`, `AmortizationCompute`, `CloudTodoConflictResolver`, `CloudTodoIdempotency`, `CloudTodoKey`, `CloudTodoSyncOrchestrator`, `EmiCompute`, `EmiParams`, `ErrorHeadline`, `ErrorMessageOverrides`, `ForkErrorMapper`, `ForkScreenStateDefaults`, `InterestRateSeriesKey`, `MacroIndicatorKey`  …and 3 more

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

<!-- api-docs:begin module=core/store sha=a482f9f7c9ae3daa4030caca12c2b8f40fca876b -->
## API reference

_Generated from `core/store` at tree `a482f9f7c9ae` by `scripts/docs/api-docs-gen.sh`._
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

<details><summary>Used in the template — <code>feature/home/src/commonMain/kotlin/kpt/feature/home/demo/ui/HomeViewModel.kt:126</code></summary>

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

_12 type(s), 45 function(s)/property(ies); 57 carry KDoc at source; 4 authored example(s); 12 live call site(s)._
<!-- api-docs:end -->
