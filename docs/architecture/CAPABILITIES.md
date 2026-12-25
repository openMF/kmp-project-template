# Capabilities — look here FIRST

Before writing anything, find the need below. If it is here, the template already provides it:
read the **entry**, then the **showcase** (a demo that uses it end to end), then its module's
`CONSUMPTION.md`. Build on it. Do not re-implement it inside a feature module —
`scripts/product-health/checks/feature-layer-boundary.sh` fails the build when a feature imports
or constructs infrastructure the core layers already own.

The machine-readable source of truth is [`core/CAPABILITIES.yaml`](../../core/CAPABILITIES.yaml);
`scripts/product-health/checks/capability-coverage.sh` verifies every row against the source (entry
declares the symbol, every showcase still calls it, every `core/*` module is claimed) and that every
id below is listed here. This page is the readable twin — same ids, same order.

**Status** · `showcased` a demo exercises it top to bottom · `api-only` provided and tested, with a
stated reason no demo calls it · `seam` a fork-owned extension point the template ships empty on purpose.

## The one shape every feature follows

```
core/network (API)  ─┐
core/database (SoT) ─┼─▶ core/store (archetype) ─▶ core/data (Repository → ScreenDataStream)
core/datastore ──────┘                                      │
                                       ViewModel EXPOSES the stream (derives on it; never stateIn)
                                                            │
                                   Screen: ScreenContent / MutationScreenContent / PagingScreenContent
```

A feature module depends on `core/data`, `core/store`, `core/model`, `core/domain`, `core/ui`,
`core/common` (and `core/sync`, `core/firebase`, `core/platform` when it needs them) — never on
`core/network`, `core/database`, `core/datastore` or any `core-base/*` infrastructure directly.

## Reading data

| id | need | module · entry | status |
|---|---|---|---|
| `offline-first-read-stream` | show data with loading / empty / error / offline decided for you | `core-base/store` · `ScreenDataStream` | showcased — `LoanRepository`, `PersonalLoansListViewModel` |
| `stream-operators` | derive / combine / filter streams WITHOUT leaving the stream | `core-base/store` · `ScreenDataStreamOperators.kt` | showcased — `HomeViewModel` |
| `dynamic-key-stream` | a read whose key changes at runtime (selected country) | `core-base/store` · `switchScreenStream` | showcased — `CountryMacroViewModel` |
| `store-archetypes` | cache + fetch policy per source (8 archetypes) | `core-base/store` · `StoreFactory` | showcased — `CoinMarketsStore`, `UserDataStore` |
| `store-provider-codegen` | register a store — qualifier, TTL, keys, DI, logout purge generated | `core-base/store` · `@StoreProvider` | showcased — `UserDataStore` |
| `fork-screen-state-visuals` | brand loading / empty / error visuals once | `core/store` · `ForkScreenStateDefaults` | showcased — `KptScreenStateDefaults` |
| `paging-stream` | infinite-scroll list from a paged API | `core-base/store` · `PagingScreenStream` | showcased — `CryptoRepository` |

## Writing data

| id | need | module · entry | status |
|---|---|---|---|
| `submit-handler` | a simple mutation with Submitting / Submitted / Failed | `core-base/store` · `SubmitHandler` | showcased — `LoanDetailViewModel` |
| `draft-submit` | a form that survives process death and offline | `core-base/store` · `DraftSubmitHandler` | showcased — `EditLoanViewModel` |
| `offline-submit-replay` | replay pending drafts when online | `core-base/store` · `OfflineSubmitSyncer` | showcased — `EditLoanViewModel` |
| `mutable-store-bookkeeping` | write-through store with conflict bookkeeping | `core-base/database` · `BookkeeperDao` | showcased — `CloudTodoStore` |

## Persistence

| id | need | module · entry | status |
|---|---|---|---|
| `room-source-of-truth` | persist entities locally | `core/database` · `LoanDao` | showcased — `LoansStore` |
| `schema-migrations` | evolve the schema without losing data | `core/database` · `MigrationSpec8to10` | showcased — `app-profile/migration-ledger.yaml` |
| `key-value-preferences` | remember a flag / choice / token — NOT a table, NOT a store | `core/datastore` · `UserPreferencesRepository` | showcased — `UserDataRepositoryImpl` |
| `fork-preferences` | add YOUR preferences beside the framework's | `core/datastore` · `ForkPreferencesRepository` | seam |
| `device-scoped-state` | state that belongs to the device, not the user | `core/datastore` · `AppLockStore` | showcased — `AppLockController` |
| `sync-state-persistence` | remember when a sync last ran | `core-base/datastore` · `SyncStatePersister` | showcased — `DataSyncWorker` |

## Network

| id | need | module · entry | status |
|---|---|---|---|
| `api-binding-codegen` | call a REST endpoint — client, base URL, headers, DI generated | `core-base/network` · `@ApiBinding` | showcased — `WorldBankApi` |
| `network-access-points` | declare an endpoint once in app-profile, read it typed | `core/network` · `AppAccessPoints` | showcased — `NetworkModule` |
| `network-auth-header-showcase` | an API with a declared + runtime auth header | `core/network` · `FineractApi` | api-only |
| `app-server-config` | resolve the backend instance a user talks to | `core/network` · `ServerInstanceApi` | api-only |
| `network-monitor` | know whether the device is online | `core-base/data` · `NetworkMonitorContract` | showcased — `CurrencyRatesViewModel` |

## Domain

| id | need | module · entry | status |
|---|---|---|---|
| `domain-model` | the app's own shapes | `core/model` · `Loan` | showcased — `LoanRepository` |
| `pure-calculation` | a computation with no I/O | `core/domain` · `computeEmi` | showcased — `LoanCalcWizardViewModel` |
| `repository-binding-codegen` | compose a repository, DI generated | `core-base/data` · `@RepositoryBinding` | showcased — `CryptoRepositoryImpl` |
| `formatting` | money / dates / durations, locale-aware | `core/common` · `formatGrouped` | showcased — `HomeDashboard` |
| `dispatchers` | a dispatcher without naming `Dispatchers.IO` | `core-base/common` · `DispatcherManager` | showcased — `UserLogoutManagerImpl` |

## Security

| id | need | module · entry | status |
|---|---|---|---|
| `secure-vault` | a secret on device in platform-secure storage | `core-base/security` · `SecureVault` | showcased — `AppLockStore`, `UserPreferencesRepositoryImpl` |
| `biometrics` | Face ID / fingerprint unlock | `core-base/security` · `BiometricAuthenticator` | showcased — `AppLockWiringModule` |
| `app-lock-gate` | lock the app on return to foreground | `core/data` · `AppLockGate` | showcased — `AppLockViewModel`, `AppLockGateImpl` |
| `session` | the signed-in session and its expiry | `core-base/security` · `SessionManager` | showcased — `AppLockGate` |
| `field-encryption` | encrypt one column at rest | `core-base/crypto` · `FieldEncryptor` | showcased — `ChargeTypeConverters` |
| `logout-purge` | wipe caches and drafts on sign-out | `core-base/store` · `StoreCacheManager` | showcased — `UserLogoutManagerImpl` |

## Background work

| id | need | module · entry | status |
|---|---|---|---|
| `background-work` | work that outlives the screen | `core-base/sync` · `WorkScheduler` | showcased — `BillNotificationGateway`, `LoanReminderUseCase` |
| `local-notifications` | post a local notification | `core-base/sync` · `NotificationWorker` | showcased — `ForkWorkerDeclarations` |
| `data-sync-worker` | refresh every Syncable repository in the background | `core/sync` · `DataSyncWorker` | showcased — `KoinExt` |
| `syncable-repository` | take part in the background sync | `core-base/data` · `Syncable` | showcased — `CurrencyRepository` |

## Observability

| id | need | module · entry | status |
|---|---|---|---|
| `analytics-per-feature` | record what users do, banded, through one tracker per feature | `core/firebase` · `LoansAnalyticsTracker` | showcased — `PersonalLoansListViewModel`, `EditLoanViewModel` |
| `analytics-cross-cutting` | login / session / sync / performance events | `core/firebase` · `KptAnalyticsTracker` | api-only |
| `firebase-bootstrap` | Firebase initialised once from app-profile | `core-base/firebase` · `firebaseModule` | showcased — `KoinModules` |
| `crash-reporting` | record a non-fatal with context | `core-base/observability` · `CrashReporter` | showcased — `CloudTodoSyncOrchestrator` |

## Platform

| id | need | module · entry | status |
|---|---|---|---|
| `share` | share text / URL / file / image | `core-base/platform` · `ShareManager` | api-only (demo share action pending — loans detail is design-ledger-gated) |
| `open-url` | open web / mail / phone / maps | `core-base/platform` · `UrlLauncher` | showcased — `PrivacySheet` |
| `system-intents` | app settings, create document, pick file | `core-base/platform` · `IntentManager` | api-only |
| `app-review` | ask for a store review | `core-base/platform` · `AppReviewManager` | showcased — `AppViewModel` |
| `in-app-update` | prompt for / apply an update | `core-base/platform` · `AppUpdateManager` | showcased — `AppViewModel` |
| `fork-platform-config` | tune a platform capability per fork | `core/platform` · `AppReviewConfig` | showcased — `AppViewModel` |
| `platform-context` | the expect/actual app context | `core-base/platform` · `AppContext` | showcased — `LocalManagerProviders` |

## UI

| id | need | module · entry | status |
|---|---|---|---|
| `screen-content` | render a read stream with framework-owned states + retry | `core-base/ui` · `ScreenContent` | showcased — `LoanDetailScreen` |
| `mutation-screen` | read stream + submit state in one wrapper | `core-base/ui` · `MutationScreenContent` | showcased — `AddOrEditLoanScreen` |
| `paging-screen` | infinite-scroll list UI | `core-base/ui` · `PagingScreenContent` | showcased — `CoinMarketsScreen` |
| `dashboard-cards` | N independent cards, one progress rollup | `core-base/ui` · `IndependentCardLayout` | showcased — `CountryMacroScreen` |
| `freshness-indicator` | how stale cached data is | `core-base/ui` · `FreshnessIndicator` | showcased — `HomeDashboard` |
| `app-scaffold` | screen frame with top bar, pull-to-refresh, toast host | `core/ui` · `KptScaffold` | showcased — `SyncAndDraftsScreen` |
| `toast` | a transient message: ViewModel emits a one-shot event, the screen localizes + dispatches, the shell renders | `core-base/designsystem` · `ToastDispatcher` | showcased — `PersonalLoansListScreen` (event from `PersonalLoansListViewModel`) |
| `design-primitives` | cards, hero blocks, chips | `core-base/designsystem` · `AppCard` | showcased — `LoanDetailScreen` |
| `brand-theme` | brand colours, type, spacing as tokens | `core/designsystem` · `KptTheme` | showcased — `ComposeApp` |
| `localized-strings` | every string in composeResources, 20 locales | `feature/*/composeResources` | showcased — `feature/loans` |

## App shell

| id | need | module · entry | status |
|---|---|---|---|
| `feature-destination` | put a feature's screens on the signed-in graph — annotate | `core-base/ui` · `@FeatureDestination` | showcased — `RatesNavigation` |
| `feature-tab` | give a feature a bottom-nav tab — annotate | `core/ui` · `@FeatureTab` | showcased — `RatesTab` |
| `tabs-seam` | decide which tabs the app has — including none | `cmp-navigation` · `ForkTabRegistry` | showcased — `AuthenticatedNavbarNavigationScreen` |
| `features-seam` | wire cross-feature links | `cmp-navigation` · `ForkFeatureRegistry` | showcased — `AuthenticatedNavigation` |
| `app-root-seam` | theme override, SDK wrap, root replacement, sign-in screen | `cmp-navigation` · `ForkAppShell` | showcased — `ComposeApp` |
| `startup-hooks` | run something once at app start | `cmp-navigation` · `ForkInitializers` | showcased — `KoinExt` |
| `deep-links` | open a screen from a URL / widget / notification | `cmp-navigation` · `ForkDeepLinkRegistry` | seam |

### No bottom bar?

`ForkTabRegistry.tabs` IS the tab design. A single-screen app sets it to one tab; the shell draws no
navigation surface when fewer than two tabs exist (never a one-item bar). Codegen derives the list
from `app-shell.yaml#bottom_navigation` — `enabled: false` yields the single tab.

## Not in the template (yet)

- **Runtime permissions** (camera, location, notifications on Android 13+) — no shared abstraction.
  A fork adds the expect/actual pair under `core/platform` (RULE-KMP-COMMONMAIN-FIRST-001); the
  framework's `kmp-platform-gen` emits it per feature.
- **Authentication / login** — the template ships signed-in with no backend of its own. `ForkAppShell.rootDestinations`
  is where a sign-in screen goes; `SessionManager`, `AuthTokenBridge` and `app-server-config` are the pieces it wires.
