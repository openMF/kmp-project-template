# `core/datastore`

> **Layer:** core — fork-owned; a codegen target
> **Corpus surface:** `CORE_DATASTORE.md`
> **Measured:** 13 Kotlin files, 4 test files

## Principal types

`AppLockStore`, `AppReviewPromptState`, `AppReviewPromptStore`, `DemoAccountStore`, `ForkPreferencesRepository`, `ForkPreferencesRepositoryImpl`, `SettingsAppLockStore`, `SettingsAppReviewPromptStore`, `SettingsDemoAccountStore`, `UserPreferencesRepository`, `UserPreferencesRepositoryImpl`

<!-- scaffold:end -->

## Notes

_Authored prose below this marker is preserved by the scaffolder._

### The passcode is the vault's credential (KMPPT-106)

`UserPreferencesRepositoryImpl` takes the `SecureVault` and delegates the passcode trio to it:
`hasPasscode` = the vault has a credential, `verifyPasscode` = `vault.unlock` (so it counts toward the
persisted lockout), `setPasscode` = `vault.setCredential`. The passcode is never stored — not even the
KMPPT-102 hash: on start the repository deletes any `passcode` left in the secure record, and a user
who had one sets it again. Signing out (`clearUserData`) removes the credential when the vault is
open, keeping the data key.

<!-- api-docs:begin module=core/datastore sha=6328a8e5c882bd02b406067f60dafa2285f121e0 -->
## API reference

_Generated from `core/datastore` at tree `6328a8e5c882` by `scripts/docs/api-docs-gen.sh`._
_Do not hand-edit inside this block — re-run the generator. Authored prose belongs outside it._

### `core/datastore/src/commonMain/kotlin/kpt/core/datastore/account/DemoAccountStore.kt`

```kotlin
interface DemoAccountStore
```
Which DEMO account the toolkit is "signed in" as — the template's stand-in for a session. The template has no login, yet `owner-scoped-store` needs a signed-in owner to partition by.

<details><summary>Used in the template — <code>core/data/src/commonMain/kotlin/kpt/core/data/owner/DemoCurrentOwnerProviders.kt:34</code></summary>

```kotlin
 */
@DataProvider
fun provideCurrentOwner(demoAccounts: DemoAccountStore): CurrentOwner = CurrentOwner {
    demoAccounts.accountId.map { id ->
        StoreReadResponse.Data(OwnerScope(id.toLong()), StoreReadResponseOrigin.SourceOfTruth)
    }
}
```

</details>

- `val accountId: StateFlow<Int>` — The selected demo account id; `DEFAULT_DEMO_ACCOUNT_ID` until the user picks another.
- `fun select(id: Int)` — Switch the demo account. Must be one of `DEMO_ACCOUNT_IDS`.

```kotlin
val DEMO_ACCOUNT_IDS: IntRange = 1..3
```
jsonplaceholder ships ten users; three are enough to show the partition moving.

<details><summary>Used in the template — <code>core/data/src/commonMain/kotlin/kpt/core/data/owner/impl/DemoAccountRepositoryImpl.kt:23</code></summary>

```kotlin
    private val store: DemoAccountStore,
) : DemoAccountRepository {
    override val accountIds: IntRange = DEMO_ACCOUNT_IDS
    override val accountId: StateFlow<Int> = store.accountId
    override fun select(id: Int) = store.select(id)
}
```

</details>

```kotlin
class SettingsDemoAccountStore(private val settings: Settings) : DemoAccountStore
```
`Settings`-backed, like the other non-secret preferences.

<details><summary>Used in the template — <code>core/datastore/src/commonMain/kotlin/kpt/core/datastore/di/DatastoreModule.kt:54</code></summary>

```kotlin
    // The demo "signed-in" account the owner-scoped stores partition by (Profile tab picks it).
    single<DemoAccountStore> {
        SettingsDemoAccountStore(settings = get<Settings>(named("plain")))
    }

    // Sync state persister — Settings-backed (same store as user prefs).
    // Read by Synchronizer at sync start; written on snapshot/changeList completion.
```

</details>

### `core/datastore/src/commonMain/kotlin/kpt/core/datastore/applock/AppLockStore.kt`

```kotlin
interface AppLockStore
```
The app lock's NON-SECRET device prefs: the auto-lock timer and the passcode length.

<details><summary>Used in the template — <code>core/data/src/commonMain/kotlin/kpt/core/data/applock/AppLockController.kt:107</code></summary>

```kotlin
    private val auth: SecureAuthManager,
    private val wiper: SecureWiper,
    private val store: AppLockStore,
    private val policy: SecurityPolicy,
    private val biometric: BiometricHooks,
) {
    private var wipeNoticePending = false
```

</details>

- `val autoLock: StateFlow<AutoLockTimer>` — The auto-lock timer.
- `val passcodeLength: StateFlow<Int>` — The chosen passcode length (digits); the default until a passcode is created.
- `fun setAutoLock(timer: AutoLockTimer)` — Stores the auto-lock timer.
- `fun setPasscodeLength(length: Int)` — Stores the passcode length when a passcode is created.

```kotlin
class SettingsAppLockStore(private val settings: Settings) : AppLockStore
```
`Settings`-backed, like the other non-secret preferences.

### `core/datastore/src/commonMain/kotlin/kpt/core/datastore/di/DatastoreModule.kt`

```kotlin
val DatastoreModule = module
```
Koin module for `core/datastore` — the fork's preference stores, over the plain and secure `Settings` instances that `DatastoreBaseModule` binds. Preferences only.

<details><summary>Used in the template — <code>core/data/src/commonMain/kotlin/kpt/core/data/di/RepositoryModule.kt:41</code></summary>

```kotlin
 */
val DataModule = module {
    includes(platformModule, CommonModule, DatabaseModule, DatastoreModule, NetworkModule)

    // Every repository's Koin binding, GENERATED from `@RepositoryBinding` on the implementation.
    // Emitted into this same package, so this file needs no import and keeps its zero-demo-reference
    // property — which is what lets a template sync blind-copy it. A stripped fork simply generates
```

</details>

### `core/datastore/src/commonMain/kotlin/kpt/core/datastore/di/ForkDatastoreModule.kt`

```kotlin
val ForkDatastoreModule = module
```
THE FORK'S datastore DI seam. Empty on the neutral template — this is yours to fill. `DatastoreModule` beside it is `owner: template` and FULL-COPIES on a sync, so a binding added there is replaced on the next adopt.

### `core/datastore/src/commonMain/kotlin/kpt/core/datastore/prefs/AppReviewPromptStore.kt`

```kotlin
data class AppReviewPromptState(
```
What the review policy needs to know at app open, derived from `AppReviewPromptStore`.

```kotlin
interface AppReviewPromptStore
```
Persisted state behind the in-app review prompt — when it was last shown and whether the user already responded.

<details><summary>Used in the template — <code>core/datastore/src/commonMain/kotlin/kpt/core/datastore/di/DatastoreModule.kt:48</code></summary>

```kotlin
    // Review-prompt counters — Settings-backed, DEVICE-scoped (survives sign-out, unlike user prefs).
    // Read once per launch by the app shell, which asks AppReviewConfig whether they justify a prompt.
    single<AppReviewPromptStore> {
        SettingsAppReviewPromptStore(plainSettings = get<Settings>(named("plain")))
    }

    // The demo "signed-in" account the owner-scoped stores partition by (Profile tab picks it).
```

</details>

- `fun recordLaunch(): AppReviewPromptState` — Record an app launch and return the resulting state. Called once per launch from the app shell.
- `fun recordPromptShown()` — Stamp that a prompt was just requested, starting the cooldown. Recorded on REQUEST, not on a completed review, because neither Play nor StoreKit reports whether the user actually reviewed.

```kotlin
class SettingsAppReviewPromptStore(
```
`Settings`-backed `AppReviewPromptStore`, using the same plain store as user preferences.

<details><summary>Used in the template — <code>core/datastore/src/commonMain/kotlin/kpt/core/datastore/di/DatastoreModule.kt:49</code></summary>

```kotlin
    // Read once per launch by the app shell, which asks AppReviewConfig whether they justify a prompt.
    single<AppReviewPromptStore> {
        SettingsAppReviewPromptStore(plainSettings = get<Settings>(named("plain")))
    }

    // The demo "signed-in" account the owner-scoped stores partition by (Profile tab picks it).
    single<DemoAccountStore> {
```

</details>

### `core/datastore/src/commonMain/kotlin/kpt/core/datastore/prefs/ForkPreferencesRepository.kt`

```kotlin
interface ForkPreferencesRepository : UserPreferencesRepository
```
THE FORK'S preferences. Extends the framework's — this is yours to fill.

<details><summary>Example</summary>

```kotlin
interface ForkPreferencesRepository : UserPreferencesRepository {
    val observeMyFlag: Flow<Boolean>
    suspend fun setMyFlag(enabled: Boolean)
}
override suspend fun setDarkThemeConfig(darkThemeConfig: DarkThemeConfig) {
    analytics.log("theme_changed")
    delegate.setDarkThemeConfig(darkThemeConfig)
}
```

</details>

<details><summary>Used in the template — <code>core/data/src/commonMain/kotlin/kpt/core/data/sample/ShowcaseSampleSeeder.kt:64</code></summary>

```kotlin
fun provideShowcaseSampleSeeder(
    scope: CoroutineScope,
    preferences: ForkPreferencesRepository,
    transactions: TransactionRepository,
    budgets: BudgetRepository,
    goals: GoalRepository,
    debts: DebtRepository,
```

</details>

- `val isSampleDataSeeded: Boolean` — True once this install has written the template's showcase sample data. A fork-owned preference: whether the sample content has been laid down is the fork's concern, not a framework one, and a fork that ships real data simply never sets it.
- `suspend fun markSampleDataSeeded()` — Records that the showcase sample data has been written, so a viewer is never re-seeded.

### `core/datastore/src/commonMain/kotlin/kpt/core/datastore/prefs/ForkPreferencesRepositoryImpl.kt`

```kotlin
class ForkPreferencesRepositoryImpl(
```
Fork implementation of `ForkPreferencesRepository`. `owner: fork` — never synced.

<details><summary>Example</summary>

```kotlin
override val observeMyFlag: Flow<Boolean> =
    MutableStateFlow(plainSettings.getBoolean(KEY_MY_FLAG, false))

override suspend fun setMyFlag(enabled: Boolean) = withContext(dispatcher.io) {
    plainSettings.putBoolean(KEY_MY_FLAG, enabled)
}
override suspend fun setDarkThemeConfig(darkThemeConfig: DarkThemeConfig) {
    analytics.log("theme_changed")
    delegate.setDarkThemeConfig(darkThemeConfig)
}
```

</details>

<details><summary>Used in the template — <code>core/datastore/src/commonMain/kotlin/kpt/core/datastore/di/ForkDatastoreModule.kt:32</code></summary>

```kotlin
val ForkDatastoreModule = module {
    single<ForkPreferencesRepository> {
        ForkPreferencesRepositoryImpl(
            delegate = get<UserPreferencesRepository>(),
            // The SAME instances the framework's impl uses — an ownership boundary, not a second
            // store. Namespace fork keys so they cannot collide with a future framework preference.
            plainSettings = get<Settings>(named("plain")),
```

</details>

### `core/datastore/src/commonMain/kotlin/kpt/core/datastore/prefs/UserPreferencesRepository.kt`

```kotlin
interface UserPreferencesRepository
```
Repository interface for managing user preferences with reactive capabilities. This interface provides reactive access to user preferences including theme settings, dark mode configuration, and dynamic color preferences.

<details><summary>Used in the template — <code>core/data/src/commonMain/kotlin/kpt/core/data/devtools/impl/SandboxFineractSession.kt:28</code></summary>

```kotlin
class SandboxFineractSession(
    private val api: FineractApi,
    private val preferences: UserPreferencesRepository,
) : FineractSandbox {

    override suspend fun signIn(username: String, password: String): FineractSignIn = runCatching {
        val auth = api.authenticate(mapOf("username" to username, "password" to password))
```

</details>

- `val userData: StateFlow<UserData>` — The whole preference aggregate as hot state. A StateFlow, not a Flow, because almost every screen reads it during composition and needs a value immediately.
- `val authToken: String?` — The stored credential, or null when signed out. Synchronous read for a caller that already has one in hand; prefer `observeAuthToken` when the value can change under you.
- `val observeAuthToken: Flow<String?>` — The credential as a stream, re-emitting on sign-in and sign-out.
- `val hasPasscode: Boolean` — Whether an app-lock passcode is set. The passcode itself is never readable — see `verifyPasscode`.
- `suspend fun verifyPasscode(candidate: String): Boolean` — True when `candidate` is the app-lock passcode. Only a salted one-way hash is stored (KMPPT-102), so this is the one way to check it. Deliberately slow; it runs off the main thread.
- `val observeLanguage: Flow<LanguageConfig>` — Selected language, re-emitting on change so the locale switch takes effect without a restart.
- `val observeDarkThemeConfig: Flow<DarkThemeConfig>` — Dark-mode preference as a stream.
- `val observeDynamicColorPreference: Flow<Boolean>` — Whether to derive the palette from platform dynamic colour.
- `val observeScreenCapturePreference: Flow<Boolean>` — Whether screenshots and screen recording are permitted.
- `val observeAnalyticsConsent: Flow<Boolean>` — The user's consent to share usage analytics.
- `val observeCrashReportingConsent: Flow<Boolean>` — The user's consent to send crash reports.
- `suspend fun setAuthToken(token: String?)` — Persist `token` into the ENCRYPTED store, or clear it when null. Call on sign-in with the value the auth endpoint returned (for Basic, the base64 of `user:password`; for OAuth, the access token) and on sign-out with null.
- `suspend fun setLanguage(language: LanguageConfig)` — Persists the app language.
- `suspend fun setThemeBrand(themeBrand: ThemeBrand)` — Persists the colour brand.
  _…more members; read the file._

### `core/datastore/src/commonMain/kotlin/kpt/core/datastore/prefs/UserPreferencesRepositoryImpl.kt`

```kotlin
class UserPreferencesRepositoryImpl(
```
Splits user data storage between plain (UI preferences) and secure (credentials/auth state) Settings backends.

<details><summary>Used in the template — <code>core/datastore/src/commonMain/kotlin/kpt/core/datastore/di/DatastoreModule.kt:38</code></summary>

```kotlin

    single {
        UserPreferencesRepositoryImpl(
            plainSettings = get<Settings>(named("plain")),
            secureSettings = get<Settings>(named("secure")),
            dispatcher = get(),
            vault = get(),
```

</details>

---

_11 type(s), 27 function(s)/property(ies); 38 carry KDoc at source; 2 authored example(s); 11 live call site(s)._
<!-- api-docs:end -->
