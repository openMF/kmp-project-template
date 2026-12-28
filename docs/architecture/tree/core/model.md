# `core/model`

> **Layer:** core — fork-owned; a codegen target
> **Corpus surface:** `CORE_MODEL.md`
> **Measured:** 44 Kotlin files, 3 test files

## Principal types

`Account`, `AccountKind`, `AlertDirection`, `AmortizationBreakdown`, `AmortizationRow`, `AppLockPolicy`, `AppLockSettings`, `AppOrg`, `AppOrgLinks`, `AppPrivacyConfig`, `AppSecurityConfig`, `AuthState`, `AutoLockTimer`, `BalanceSnapshot`  …and 76 more

<!-- scaffold:end -->

## Notes

_Authored prose below this marker is preserved by the scaffolder._

<!-- api-docs:begin module=core/model sha=cf550d2deeb54da8314926825fb163ee988adc84 -->
## API reference

_Generated from `core/model` at tree `cf550d2deeb5` by `scripts/docs/api-docs-gen.sh`._
_Do not hand-edit inside this block — re-run the generator. Authored prose belongs outside it._

### `core/model/src/commonMain/kotlin/kpt/core/model/alerts/PriceAlert.kt`

```kotlin
data class PriceAlert(
```
A price alert configured by the user for a specific coin.

<details><summary>Used in the template — <code>feature/alerts/src/commonMain/kotlin/kpt/feature/alerts/di/AlertsModule.kt:31</code></summary>

```kotlin
        AlertCreateViewModel(
            repository = get(),
            outbox = get(qualifier = AppOutboxQualifiers.PriceAlert),
        )
    }
}
```

</details>

```kotlin
enum class AlertDirection
```
Which way a price must cross the threshold to fire the alert (above or below).

<details><summary>Used in the template — <code>feature/alerts/src/commonMain/kotlin/kpt/feature/alerts/ui/AlertCreateScreen.kt:107</code></summary>

```kotlin
    onSubmitted: () -> Unit,
    onCoinIdChange: (String) -> Unit,
    onDirectionChange: (AlertDirection) -> Unit,
    onTargetValueChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onRetry: () -> Unit,
    onResume: () -> Unit,
```

</details>

### `core/model/src/commonMain/kotlin/kpt/core/model/applock/AppLock.kt`

```kotlin
enum class BiometricMethod
```
The platform's biometric method — drives the unlock label and icon. Resolved by `core/platform` at DI time.

<details><summary>Used in the template — <code>feature/applock/src/androidMain/kotlin/kpt/feature/applock/BiometricMethodResolver.android.kt:15</code></summary>

```kotlin

/** androidMain: FINGERPRINT. */
actual fun platformBiometricMethod(): BiometricMethod = BiometricMethod.FINGERPRINT
```

</details>

```kotlin
enum class AutoLockTimer(val millis: Long)
```
How long the app may sit unused before it locks (Settings › Security).

<details><summary>Used in the template — <code>feature/applock/src/commonMain/kotlin/kpt/feature/applock/ui/AppLockPreviews.kt:43</code></summary>

```kotlin
    biometricAvailable = true,
    biometricEnabled = true,
    autoLock = AutoLockTimer.M1,
    maxAutoLock = AutoLockTimer.M1,
)

@Composable
```

</details>

```kotlin
object AppLockPolicy
```
The app-lock policy. A fork (or, later, a server field) may set a stricter limit; the stricter one wins over the user's choice.

<details><summary>Used in the template — <code>feature/applock/src/commonMain/kotlin/kpt/feature/applock/ui/AppLockState.kt:114</code></summary>

```kotlin
    val step: LockStep,
    val entered: Int = 0,
    val length: Int = AppLockPolicy.DEFAULT_PASSCODE_LENGTH,
    val message: PadMessage? = null,
    val shake: Int = 0,
    val officer: Officer = Officer(),
    val method: BiometricMethod = BiometricMethod.FINGERPRINT,
```

</details>

- `val MAX_AUTO_LOCK: AutoLockTimer = AutoLockTimer.M5` — The longest auto-lock timer a user may choose.
- `const val MAX_ATTEMPTS: Int = 5` — Wrong passcodes before the app signs out / resets (== SecurityPolicy.lockAfterFailedAttempts).
- `val PASSCODE_LENGTHS: List<Int> = listOf(4, 6, 8)` — The passcode lengths a user may choose from when creating one.
- `const val DEFAULT_PASSCODE_LENGTH: Int = 4` — The length offered first, and assumed when none is stored.
- `const val BACKGROUND_LOCK_MILLIS: Long = 5_000L` — Time in the background after which the app locks on return, whatever the timer says.

```kotlin
data class AppLockSettings(
```
The app lock's non-secret settings. The passcode itself is NEVER here (the template-managed `kpt.core.base.security.SecureVault` holds the passcode-wrapped data key); this is only the prefs the UI reads.

<details><summary>Used in the template — <code>core/data/src/commonMain/kotlin/kpt/core/data/applock/AppLockController.kt:117</code></summary>

```kotlin

    /** A snapshot of the current settings from the vault state + the prefs store. */
    fun settings(): AppLockSettings {
        val state = vault.state.value
        return AppLockSettings(
            hasPasscode = state !is VaultState.NoCredential,
            biometricEnabled = when (state) {
```

</details>

### `core/model/src/commonMain/kotlin/kpt/core/model/banking/AmortizationRow.kt`

```kotlin
data class AmortizationRow(
```
A single monthly row in a reducing-balance amortization schedule. Every row satisfies: `payment` = `principal` + `interest` (within floating-point tolerance).

<details><summary>Used in the template — <code>feature/amortization/src/commonMain/kotlin/kpt/feature/amortization/ui/AmortizationScheduleScreen.kt:96</code></summary>

```kotlin

@Composable
internal fun AmortizationTable(rows: List<AmortizationRow>, modifier: Modifier = Modifier) {
    LazyColumn(modifier = modifier.fillMaxSize()) {
        item { ScheduleTableHeader() }
        item { HorizontalDivider(thickness = 1.5.dp) }
        itemsIndexed(rows) { index, row ->
```

</details>

### `core/model/src/commonMain/kotlin/kpt/core/model/banking/BillReminder.kt`

```kotlin
data class BillReminder(
```
A recurring (or one-time) bill the user wants to be reminded about. Purely local — no remote sync, no calendar export. The "reminder" itself is delivered by the in-app notification surface; this record is the declarative configuration.

<details><summary>Used in the template — <code>feature/bills/src/commonMain/kotlin/kpt/feature/bills/di/BillsModule.kt:43</code></summary>

```kotlin
            scheduler = get(),
            billId = billId,
            outbox = get(qualifier = AppOutboxQualifiers.BillReminder),
        )
    } bind EditBillReminderViewModel::class
}
```

</details>

```kotlin
enum class Recurrence
```
How often a bill repeats.

<details><summary>Used in the template — <code>feature/bills/src/commonMain/kotlin/kpt/feature/bills/domain/BillReminderRecurrence.kt:60</code></summary>

```kotlin
        val anchorYear = today.year
        return when (bill.recurrence) {
            Recurrence.ONCE -> {
                // First viable date >= today using current month/year as the anchor.
                val candidate = clampedDate(anchorYear, anchorMonth.number, bill.dueDay)
                if (candidate >= today) candidate else null
            }
```

</details>

```kotlin
enum class BillCategory
```
Coarse spending category — drives icons and dashboard grouping.

<details><summary>Used in the template — <code>feature/bills/src/commonMain/kotlin/kpt/feature/bills/ui/AddOrEditBillReminderScreen.kt:355</code></summary>

```kotlin

@Composable
internal fun CategorySection(selected: BillCategory, isSubmitting: Boolean, onChange: (BillCategory) -> Unit) {
    val sp = MaterialTheme.spacing
    AppCard {
        Column(
            modifier = Modifier
```

</details>

### `core/model/src/commonMain/kotlin/kpt/core/model/banking/Loan.kt`

```kotlin
data class Loan(
```
A personal loan tracked by the user — purely local, no remote sync.

<details><summary>Used in the template — <code>feature/accounts/src/commonMain/kotlin/kpt/feature/accounts/ui/AccountsListScreenPreview.kt:54</code></summary>

```kotlin
    previewAccount(id = "acct-2", name = "Cash Wallet", kind = AccountKind.CASH, currentBalance = 420.0),
    previewAccount(id = "acct-3", name = "Rainy-day Fund", kind = AccountKind.SAVINGS, currentBalance = 8_500.0),
    previewAccount(id = "acct-4", name = "Car Loan", kind = AccountKind.LOAN, currentBalance = 14_200.0),
)

private fun previewUiState(accounts: List<Account>) = AccountsListUiState(
    accounts = accounts,
```

</details>

```kotlin
enum class LoanKind
```
High-level loan category used for grouping, icons, and analytics.

<details><summary>Used in the template — <code>feature/amortization/src/commonTest/kotlin/kpt/feature/amortization/ui/AmortizationScheduleViewModelTest.kt:169</code></summary>

```kotlin
    id = id,
    name = "Test Loan",
    kind = LoanKind.PERSONAL,
    principal = 10_000.0,
    principalRemaining = principalRemaining,
    annualRatePercent = annualRatePercent,
    tenureMonths = monthsRemaining,
```

</details>

### `core/model/src/commonMain/kotlin/kpt/core/model/banking/LoanCalcScenario.kt`

```kotlin
data class LoanCalcScenario(
```
Wizard payload — the serialized snapshot of the loan-calc wizard at the current step. Serializable so the offline-resilient `DraftSubmitHandler` can persist it across process death and the next session can resume in-place.

<details><summary>Used in the template — <code>feature/calculators/src/commonMain/kotlin/kpt/feature/calculators/di/CalculatorsModule.kt:79</code></summary>

```kotlin
    viewModel { (scenarioId: String?) ->
        LoanCalcWizardViewModel(
            outbox = get(qualifier = AppOutboxQualifiers.LoanCalcScenario),
            repository = get(),
            scenarioIdArg = scenarioId,
        )
    }
```

</details>

### `core/model/src/commonMain/kotlin/kpt/core/model/calc/AmortizationBreakdown.kt`

```kotlin
data class AmortizationBreakdown(
```
One amortization calculation: the per-installment `rows` and the `summary` totals.

<details><summary>Used in the template — <code>feature/calculators/src/commonMain/kotlin/kpt/feature/calculators/amortizationcalc/AmortizationViewModel.kt:58</code></summary>

```kotlin
     * first load.
     */
    val breakdown: ScreenDataStream<AmortizationBreakdown> = stateFlow
        .map { AmortizationCalcParams(it.principal, it.ratePercent, it.tenureMonths) }
        .switchScreenStream { params ->
            // Incomplete inputs are Empty (a null build), not Error — the user hasn't finished typing.
            if (params.isComputable) calcRepository.breakdownStream(params, viewModelScope) else null
```

</details>

### `core/model/src/commonMain/kotlin/kpt/core/model/cloudtodo/CloudTodo.kt`

```kotlin
data class CloudTodo(
```
A cloud-synced todo — the toolkit's MUTABLE (offline-write) Store5 archetype showcase.

<details><summary>Used in the template — <code>feature/cloudtodo/src/commonMain/kotlin/kpt/feature/cloudtodo/ui/CloudTodoScreen.kt:100</code></summary>

```kotlin
        onNavigationIconClick = onBackClick,
        title = stringResource(Res.string.screens_cloudtodo_detail_title),
        modifier = modifier.testTag(TestTags.CloudTodo.SCREEN),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
```

</details>

### `core/model/src/commonMain/kotlin/kpt/core/model/config/AppOrg.kt`

```kotlin
object AppOrg
```
The fork's organisation, for brand lines such as "{app} · {organisation}". **SoT: `app-profile/app.yaml#org.name`.** The constant below is GENERATED by `./gradlew syncForkConfig`; change the YAML, not this file.

<details><summary>Used in the template — <code>core/ui/src/commonMain/kotlin/kpt/core/ui/components/BrandBand.kt:207</code></summary>

```kotlin
                overflow = TextOverflow.Ellipsis,
            )
            if (showOrg && AppOrg.NAME.isNotBlank()) {
                Text(
                    text = AppOrg.NAME,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
```

</details>

- `const val NAME: String = "Mifos Initiative"` — `org.name` — the organisation shown beside the app name; empty when the profile names none.

### `core/model/src/commonMain/kotlin/kpt/core/model/config/AppOrgLinks.kt`

```kotlin
object AppOrgLinks
```
The fork's own named organisation links — a community chat, a product site, a status page — for whatever surface the fork builds (an About screen, a help sheet). **SoT: `app-profile/app.yaml#org.links`** (`name: url`).

<details><summary>Example</summary>

```kotlin
AppOrgLinks["community"]?.let { url -> LinkRow("Community", url) }
```

</details>

<details><summary>Used in the template — <code>feature/onboarding/src/commonMain/kotlin/kpt/feature/onboarding/ui/OnboardingScreen.kt:155</code></summary>

```kotlin
        onOpenServerConfig = onOpenServerConfig,
        onOpenPrivacyPolicy = { urlLauncher.launchInApp(AppPrivacyConfig.PRIVACY_POLICY_URL) },
        onOpenTerms = { AppOrgLinks["terms"]?.let(urlLauncher::launchInApp) },
        modifier = modifier,
    )
}
```

</details>

- `val all: Map<String, String> get() = links` — Every declared link, in app-profile order.

### `core/model/src/commonMain/kotlin/kpt/core/model/config/AppPrivacyConfig.kt`

```kotlin
object AppPrivacyConfig
```
Consent defaults a fresh install starts with — analytics and crash reporting. **SoT: `app-profile/app.yaml#privacy`.** The block below is GENERATED by `./gradlew syncForkConfig`; change the YAML, not this file.

<details><summary>Used in the template — <code>feature/onboarding/src/commonMain/kotlin/kpt/feature/onboarding/ui/OnboardingScreen.kt:154</code></summary>

```kotlin
        onAction = viewModel::trySendAction,
        onOpenServerConfig = onOpenServerConfig,
        onOpenPrivacyPolicy = { urlLauncher.launchInApp(AppPrivacyConfig.PRIVACY_POLICY_URL) },
        onOpenTerms = { AppOrgLinks["terms"]?.let(urlLauncher::launchInApp) },
        modifier = modifier,
    )
}
```

</details>

- `const val ANALYTICS_ENABLED_BY_DEFAULT: Boolean = false` — `privacy.analytics_enabled_by_default` — whether a fresh install shares usage analytics.
- `const val CRASH_REPORTING_ENABLED_BY_DEFAULT: Boolean = false` — `privacy.crash_reporting_enabled_by_default` — whether a fresh install sends crash reports.
- `const val PRIVACY_POLICY_URL: String =` — `org.privacy_url` — the privacy policy page, opened in the in-app browser; empty when not set.

### `core/model/src/commonMain/kotlin/kpt/core/model/config/AppSecurityConfig.kt`

```kotlin
object AppSecurityConfig
```
Security defaults a fresh install starts with. **SoT: `app-profile/app.yaml#security`.** The block below is GENERATED by `./gradlew syncForkConfig`; change the YAML, not this file.

<details><summary>Used in the template — <code>core/model/src/commonMain/kotlin/kpt/core/model/user/UserData.kt:85</code></summary>

```kotlin
            useDynamicColor = false,
            appLanguage = LanguageConfig.DEFAULT,
            isAuthenticated = AppSecurityConfig.SIGNED_IN_BY_DEFAULT,
            isUnlocked = true,
            isPasscodeEnabled = AppSecurityConfig.APP_LOCK_ENABLED,
            isBiometricsEnabled = false,
            showOnboarding = false,
```

</details>

- `const val SCREEN_CAPTURE_ALLOWED_BY_DEFAULT: Boolean = false` — `security.screen_capture_allowed_by_default` — whether a fresh install allows screenshots + recording.
- `const val SIGNED_IN_BY_DEFAULT: Boolean = true` — `security.signed_in_by_default` — whether a fresh install starts signed in (false = the app has a login).
- `const val FIRST_RUN_ONBOARDING: Boolean = false` — `security.first_run_onboarding` — whether a fresh install shows onboarding once (false = skip it).
- `const val APP_LOCK_ENABLED: Boolean = true` — `security.app_lock_enabled` — app lock on/off; seeds UserData.isPasscodeEnabled.
- `const val REQUIRE_BIOMETRIC_FOR_SENSITIVE_OPS: Boolean = true` — `security.policy.require_biometric_for_sensitive_ops` — a biometric prompt gates sensitive ops.
- `const val LOCK_AFTER_FAILED_ATTEMPTS: Int = 5` — `security.policy.lock_after_failed_attempts` — failed passcode attempts before the first lockout delay.
- `const val WIPE_AFTER_FAILED_ATTEMPTS: Int = 10` — `security.policy.wipe_after_failed_attempts` — failed attempts before local data is wiped (terminal).
- `val LOCKOUT_DELAYS_SECONDS: List<Int> = listOf(30, 60, 300, 900)` — `security.policy.lockout_delays_seconds` — escalating wait after each failure from the lock threshold on.
- `const val SESSION_TIMEOUT_MINUTES: Int = 30` — `security.policy.session_timeout_minutes` — idle minutes before the session ends and re-auth is required.
- `const val CLIPBOARD_WIPE_SECONDS: Int = 60` — `security.policy.clipboard_wipe_seconds` — seconds before a copied sensitive value is cleared.
- `val DEEP_LINK_SCHEMES: Set<String> = emptySet()` — `security.deep_links.schemes` — the only deep-link schemes routed; empty = no deep links.
- `val DEEP_LINK_HOSTS: Set<String> = emptySet()` — `security.deep_links.hosts` — hosts accepted for http/https deep links (`*.x` = subdomains).

### `core/model/src/commonMain/kotlin/kpt/core/model/crypto/CoinMarket.kt`

```kotlin
data class CoinMarket(
```
One row of the coin market list — the fields a list item renders, nothing more.

<details><summary>Used in the template — <code>feature/crypto/src/commonMain/kotlin/kpt/feature/crypto/ui/CoinMarketsScreen.kt:123</code></summary>

```kotlin
@Composable
internal fun CoinMarketRow(
    coin: CoinMarket,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    action: @Composable () -> Unit = {},
) {
```

</details>

```kotlin
data class CoinDetail(
```
A single coin's full detail, as shown on its own screen.

<details><summary>Used in the template — <code>feature/crypto/src/commonMain/kotlin/kpt/feature/crypto/ui/CoinDetailViewModel.kt:40</code></summary>

```kotlin

    /** The repository-built stream — the screen renders it directly via `ScreenContent(stream)`. */
    val detail: ScreenDataStream<CoinDetail> = repository.coinDetailStream(
        coinId = coinId,
        scope = viewModelScope,
    )
```

</details>

### `core/model/src/commonMain/kotlin/kpt/core/model/currency/Country.kt`

```kotlin
data class Country(
```
A currency-bearing country: ISO code, display name and the currency it uses.

<details><summary>Used in the template — <code>feature/macro/src/commonMain/kotlin/kpt/feature/macro/ui/CountryPickerScreen.kt:108</code></summary>

```kotlin

@Composable
internal fun CountryRow(country: Country, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
```

</details>

### `core/model/src/commonMain/kotlin/kpt/core/model/currency/CountryFlagUtils.kt`

```kotlin
object CountryFlagUtils
```
Maps an ISO country code to its flag emoji, by offsetting ASCII letters into the Unicode regional-indicator range.

- `fun detectCountryFromPhoneNumber(phoneNumber: String): Country?` — Get country by phone number (auto-detect)
- `val cleanedNumber = phoneNumber.filter { it.isDigit() || it == '+' }`
- `val sortedCountries = worldCountries.sortedByDescending { it.phoneCode.length }`
- `val mobileRegex = Regex(country.mobilePattern)`
- `val landlineRegex = country.landlinePattern?.let { Regex(it) }`
- `fun getAllCountriesForSelection(): List<Country>` — Get all countries for dropdown/picker
- `fun getCountriesWithPopularFirst(): List<Country>` — Get popular countries first, then alphabetical
- `val popularCodes = listOf("US", "GB", "ES", "FR", "DE", "IT", "CA", "AU")`
- `val popular = worldCountries.filter { it.code in popularCodes }`
- `val others = worldCountries.filter { it.code !in popularCodes }`
- `fun searchCountries(query: String): List<Country>` — Search countries by name or code
- `val lowercaseQuery = query.lowercase()`
- `fun getFlagEmoji(countryCode: String): String?` — Get flag emoji by country code
- `fun getFlagResourceName(countryCode: String): String?` — Get flag resource name by country code

```kotlin
val worldCountries: List<Country> = listOf(
```
The static country/currency catalogue the picker offers. Static because it changes on the order of once a decade and a network round-trip for it would be absurd.

### `core/model/src/commonMain/kotlin/kpt/core/model/currency/ExchangeRates.kt`

```kotlin
data class ExchangeRates(
```
FX rates for one base currency on one day — the `rates` map is quote-code → rate.

<details><summary>Used in the template — <code>feature/currency-rates/src/commonMain/kotlin/kpt/feature/currencyrates/ui/CurrencyRatesScreen.kt:193</code></summary>

```kotlin
    amount: String,
    targetCode: String,
    spotState: ScreenState<ExchangeRates>,
    onAmountChange: (String) -> Unit,
    onTargetChange: (String) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
```

</details>

```kotlin
data class RateHistoryKey(
```
Store key for a historical series: currency pair plus window length. The window is PART of the key, so widening it is a different key and a full re-fetch. That is the `read_windowed_series` contract — a widened window is not a page append.

<details><summary>Used in the template — <code>feature/currency-rates/src/commonMain/kotlin/kpt/feature/currencyrates/ui/RateHistoryViewModel.kt:32</code></summary>

```kotlin

    private val keyFlow = stateFlow.map { local ->
        RateHistoryKey(from = "USD", to = local.targetCurrency, days = local.periodDays)
    }.distinctUntilChanged()

    /**
     * The series for the current selection. Re-keys whenever the pair or window changes, so a
```

</details>

```kotlin
data class RateHistory(
```
A historical FX series for one pair over a date range.

<details><summary>Used in the template — <code>feature/currency-rates/src/commonMain/kotlin/kpt/feature/currencyrates/ui/RateHistoryScreen.kt:80</code></summary>

```kotlin

    Scaffold(
        modifier = modifier.testTag(TestTags.RateHistory.ROOT),
        topBar = {
            TopAppBar(
                title = {
                    androidx.compose.foundation.layout.Row(
```

</details>

```kotlin
data class RatePoint(
```
One (date, rate) sample within a `RateHistory`.

<details><summary>Used in the template — <code>core/database/src/commonMain/kotlin/kpt/core/database/currency/mapper/RateHistoryEntityMapper.kt:40</code></summary>

```kotlin
    endDate = endDate,
    rates = Json.decodeFromString<List<RatePointPair>>(ratesJson)
        .map { RatePoint(it.date, it.value) },
)
```

</details>

### `core/model/src/commonMain/kotlin/kpt/core/model/debts/Debt.kt`

```kotlin
enum class DebtKind
```
What kind of debt this is — drives the card chip + grouping.

<details><summary>Used in the template — <code>feature/debts/src/commonMain/kotlin/kpt/feature/debts/ui/AddOrEditDebtScreen.kt:135</code></summary>

```kotlin
                ) {
                    SegmentedButton(
                        selected = viewModel.kind == DebtKind.LOAN,
                        onClick = { viewModel.onKindChange(DebtKind.LOAN) },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    ) { Text(stringResource(Res.string.screens_debts_kind_loan)) }
                    SegmentedButton(
```

</details>

```kotlin
enum class PayoffStrategy
```
Payoff strategy ordering for the debts list (F4).

<details><summary>Used in the template — <code>feature/debts/src/commonMain/kotlin/kpt/feature/debts/ui/DebtsListScreen.kt:174</code></summary>

```kotlin
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StrategyToggle(selected: PayoffStrategy, onSelect: (PayoffStrategy) -> Unit) {
    SingleChoiceSegmentedButtonRow(
        modifier = Modifier.fillMaxWidth().testTag(TestTags.DebtsList.STRATEGY),
    ) {
        SegmentedButton(
```

</details>

```kotlin
data class Debt(
```
A debt the user is paying down (F4 Money Toolkit). Purely local, no remote sync.

<details><summary>Used in the template — <code>feature/debts/src/commonMain/kotlin/kpt/feature/debts/ui/DebtDetailViewModel.kt:68</code></summary>

```kotlin
data class DebtDetailUiState(
    /** The debt being shown. */
    val debt: Debt,
)
```

</details>

```kotlin
data class DebtPayment(
```
One payment toward a `Debt`. Purely local.

<details><summary>Used in the template — <code>feature/debts/src/commonMain/kotlin/kpt/feature/debts/ui/AddPaymentViewModel.kt:60</code></summary>

```kotlin

    /** Write side. */
    val saveSubmit: SubmitHandler<DebtPayment> = viewModelScope.submitHandler()

    /** Update the amount field. */
    fun onAmountChange(value: String) {
        amountText = value
```

</details>

```kotlin
data class DebtPayoff(
```
Computed payoff state for one debt — the list + detail read model. Not persisted; folded from the `Debt` alone (balance vs original) plus a minimum-payment projection.

<details><summary>Used in the template — <code>feature/debts/src/commonMain/kotlin/kpt/feature/debts/ui/DebtCard.kt:46</code></summary>

```kotlin
@Composable
internal fun DebtCard(
    payoff: DebtPayoff,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val sp = MaterialTheme.spacing
```

</details>

```kotlin
fun debtPayoffOf(debt: Debt, nowMs: Long): DebtPayoff
```
Build a `DebtPayoff`, projecting the payoff instant from the minimum payment (interest-free approximation: months = ceil(balance / minimumPayment)). Pure — callers pass `nowMs`.

```kotlin
fun orderByStrategy(debts: List<Debt>, strategy: PayoffStrategy): List<Debt>
```
Order debts by the chosen `PayoffStrategy`: AVALANCHE = highest APR first, SNOWBALL = smallest balance first. Pure, stable. Paid-off debts sink to the end.

### `core/model/src/commonMain/kotlin/kpt/core/model/economic/Country.kt`

```kotlin
data class Country(
```
Country reference for the Banking Utility Toolkit's macro-indicator screens. Distinct from `kpt.core.model.currency.Country` which is a phone-number-formatting model.

<details><summary>Used in the template — <code>feature/macro/src/commonMain/kotlin/kpt/feature/macro/ui/CountryPickerScreen.kt:108</code></summary>

```kotlin

@Composable
internal fun CountryRow(country: Country, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
```

</details>

### `core/model/src/commonMain/kotlin/kpt/core/model/economic/FredApiKeyMissingException.kt`

```kotlin
class FredApiKeyMissingException : IllegalStateException(
```
The build has no FRED developer key, so no interest-rate series can be fetched. A setup gap, not a failure: retrying cannot succeed, so screens render it as an explicit "not configured" notice rather than a generic error with a retry button.

<details><summary>Used in the template — <code>feature/home/src/commonMain/kotlin/kpt/feature/home/demo/HomeDashboard.kt:859</code></summary>

```kotlin
            error = { error ->
                // No FRED key is a setup gap, not a failure: a retry button here could never succeed.
                if (error is FredApiKeyMissingException) {
                    DefaultEmptyContent(
                        modifier = Modifier.testTag(TestTags.Home.RATES_FRED_KEY_MISSING),
                        config = LocalScreenStateDefaults.current.empty.copy(
                            visual = ScreenStateVisual.Vector(Icons.Default.Key),
```

</details>

### `core/model/src/commonMain/kotlin/kpt/core/model/economic/InterestRateSeries.kt`

```kotlin
data class InterestRateSeries(
```
Domain representation of an interest-rate time series sourced from FRED (Federal Reserve Economic Data). The default consumer is the Banking Utility Toolkit's "B7 Interest Rate Tracker" screen.

<details><summary>Used in the template — <code>feature/home/src/commonTest/kotlin/kpt/feature/home/demo/ui/HomeDashboardUiTest.kt:101</code></summary>

```kotlin
        key: InterestRateSeriesKey,
        scope: CoroutineScope,
    ): ScreenDataStream<InterestRateSeries> = screenDataStreamForTesting(
        state = MutableStateFlow(ScreenState.Error(FredApiKeyMissingException())),
        refreshTrigger = MutableSharedFlow(extraBufferCapacity = 64),
    )
```

</details>

```kotlin
data class RateObservation(
```
Single observation in an interest-rate time series.

<details><summary>Used in the template — <code>feature/home/src/commonTest/kotlin/kpt/feature/home/demo/ui/HomeViewModelTest.kt:370</code></summary>

```kotlin
        current = current,
        unit = "%",
        observations = listOf(RateObservation(LocalDate(2026, 5, 23), current)),
        source = "FRED",
    )

    // endregion
```

</details>

### `core/model/src/commonMain/kotlin/kpt/core/model/economic/MacroIndicator.kt`

```kotlin
data class MacroIndicator(
```
Domain representation of a country-level macro indicator sourced from the World Bank Open Data API. The default consumer is the Banking Utility Toolkit's "B8 Country Macro Snapshot" screen.

<details><summary>Used in the template — <code>feature/macro/src/commonMain/kotlin/kpt/feature/macro/ui/CountryMacroScreenPreview.kt:33</code></summary>

```kotlin
 */

private fun indicator(kind: IndicatorKind, value: Double) = MacroIndicator(
    countryCode = "US",
    countryName = "United States",
    indicator = kind,
    observations = listOf(
```

</details>

```kotlin
data class IndicatorObservation(
```
Single year-level macro observation.

<details><summary>Used in the template — <code>feature/macro/src/commonMain/kotlin/kpt/feature/macro/ui/CountryMacroScreenPreview.kt:38</code></summary>

```kotlin
    indicator = kind,
    observations = listOf(
        IndicatorObservation(year = 2024, value = value),
        IndicatorObservation(year = 2025, value = value * 1.02),
    ),
)
```

</details>

```kotlin
enum class IndicatorKind(val worldBankCode: String)
```
Macro indicators surfaced by the toolkit. Each kind maps to a stable World Bank indicator code via `worldBankCode`.

<details><summary>Used in the template — <code>feature/macro/src/commonMain/kotlin/kpt/feature/macro/di/MacroModule.kt:34</code></summary>

```kotlin
        CountryMacroViewModel(initialCountryCode = countryCode, repository = get())
    }
    viewModel { (countryCode: String, kind: IndicatorKind) ->
        MacroIndicatorDetailViewModel(
            countryCode = countryCode,
            indicatorKind = kind,
            repository = get(),
```

</details>

### `core/model/src/commonMain/kotlin/kpt/core/model/emi/EmiResult.kt`

```kotlin
data class EmiResult(
```
Output of an EMI calculation: the monthly instalment plus the totals it implies.

<details><summary>Used in the template — <code>feature/calculators/src/commonMain/kotlin/kpt/feature/calculators/comparison/LoanComparisonScreen.kt:207</code></summary>

```kotlin
    index: Int,
    scenario: LoanScenario,
    result: EmiResult?,
    isCheapest: Boolean,
    onChange: (LoanScenario) -> Unit,
    modifier: Modifier = Modifier,
) {
```

</details>

### `core/model/src/commonMain/kotlin/kpt/core/model/goals/Goal.kt`

```kotlin
data class Goal(
```
A named savings goal the user works toward (F3 Money Toolkit). Purely local, no remote sync.

<details><summary>Used in the template — <code>feature/goals/src/commonMain/kotlin/kpt/feature/goals/ui/EditGoalViewModel.kt:64</code></summary>

```kotlin
        private set

    private var existing: Goal? = null

    /** Update the name field. */
    fun onNameChange(value: String) {
        nameText = value
```

</details>

```kotlin
data class GoalContribution(
```
One contribution toward a `Goal`. Purely local.

<details><summary>Used in the template — <code>feature/goals/src/commonMain/kotlin/kpt/feature/goals/ui/AddContributionViewModel.kt:63</code></summary>

```kotlin

    /** Write side — its `state` is the SubmitState the Add button + screen surface. */
    val saveSubmit: SubmitHandler<GoalContribution> = viewModelScope.submitHandler()

    /** Update the amount field. */
    fun onAmountChange(value: String) {
        amountText = value
```

</details>

```kotlin
data class GoalProgress(
```
Computed progress for one goal — the goals list + detail read model. Not persisted; folded at the repository/VM layer from a `Goal` and its summed contributions.

<details><summary>Used in the template — <code>feature/goals/src/commonMain/kotlin/kpt/feature/goals/ui/GoalCard.kt:45</code></summary>

```kotlin
@Composable
internal fun GoalCard(
    progress: GoalProgress,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val sp = MaterialTheme.spacing
```

</details>

```kotlin
fun goalProgressOf(goal: Goal, saved: Double, nowMs: Long): GoalProgress
```
Build a `GoalProgress`, computing the projected completion instant from the goal's funding pace (saved so far over elapsed time since creation, extrapolated to the remaining amount).

### `core/model/src/commonMain/kotlin/kpt/core/model/household/Household.kt`

```kotlin
data class Household(
```
A shared household — local-first, with optional cloud sync (F8).

<details><summary>Used in the template — <code>feature/household/src/commonMain/kotlin/kpt/feature/household/ui/HouseholdHomeScreen.kt:131</code></summary>

```kotlin
            if (home.household == null) {
                EmptyHousehold(
                    onCreate = { viewModel.createHousehold(defaultName) },
                    modifier = Modifier.fillMaxSize().padding(horizontal = sp.lg),
                )
            } else {
                Populated(
```

</details>

```kotlin
data class HouseholdMember(
```
A member of a `Household` (F8).

<details><summary>Used in the template — <code>feature/household/src/commonMain/kotlin/kpt/feature/household/ui/AddSharedExpenseViewModel.kt:39</code></summary>

```kotlin

    /** Members of the current household (the paid-by options). */
    val members: StateFlow<List<HouseholdMember>> =
        householdRepository.home(viewModelScope).state
            .map { (it as? ScreenState.Content<HouseholdHome>)?.data?.members.orEmpty() }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())
```

</details>

```kotlin
enum class MemberRole
```
A member's role in a household (F8).

<details><summary>Used in the template — <code>feature/household/src/commonMain/kotlin/kpt/feature/household/ui/MemberInviteScreen.kt:172</code></summary>

```kotlin
private fun MemberRow(member: HouseholdMember) {
    val roleLabel = when (member.role) {
        MemberRole.OWNER -> stringResource(Res.string.screens_household_role_owner)
        MemberRole.MEMBER -> stringResource(Res.string.screens_household_role_member)
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
```

</details>

```kotlin
enum class SplitKind
```
How a `SharedExpense` is divided among members (F8).

<details><summary>Used in the template — <code>feature/household/src/commonMain/kotlin/kpt/feature/household/ui/AddSharedExpenseScreen.kt:144</code></summary>

```kotlin
                ) {
                    SegmentedButton(
                        selected = viewModel.split == SplitKind.EQUAL,
                        onClick = { viewModel.onSplitChange(SplitKind.EQUAL) },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    ) { Text(stringResource(Res.string.screens_household_split_equal)) }
                    SegmentedButton(
```

</details>

```kotlin
enum class SyncState
```
The sync state of a single `SharedExpense` write (F8).

<details><summary>Used in the template — <code>feature/household/src/commonTest/kotlin/kpt/feature/household/ui/HouseholdCalculatorsTest.kt:52</code></summary>

```kotlin
    fun syncStatusCountsPendingAndConflicts() {
        val expenses = listOf(
            HouseholdFixtures.expense(id = "a", syncState = SyncState.PENDING),
            HouseholdFixtures.expense(id = "b", syncState = SyncState.CONFLICT),
            HouseholdFixtures.expense(id = "c", syncState = SyncState.SYNCED),
        )
        val status = syncStatusOf(cloudSyncEnabled = true, expenses = expenses, lastSyncedMs = 123L)
```

</details>

```kotlin
data class SharedExpense(
```
A shared expense logged against a household (F8). The MUTABLE write-sync archetype's payload.

<details><summary>Used in the template — <code>feature/household/src/commonMain/kotlin/kpt/feature/household/ui/AddSharedExpenseViewModel.kt:95</code></summary>

```kotlin
        if (!canSave || amount == null || payer == null) return
        saveSubmit.submit {
            householdRepository.addSharedExpense(
                description = description.trim(),
                amount = amount,
                paidByMemberId = payer,
                split = split,
```

</details>

```kotlin
data class MemberBalance(
```
A member's net position in the household: positive = owed to them, negative = they owe (F8).

<details><summary>Used in the template — <code>feature/household/src/commonMain/kotlin/kpt/feature/household/ui/HouseholdHomeScreen.kt:240</code></summary>

```kotlin

@Composable
private fun BalancesSection(balances: List<MemberBalance>) {
    val sp = MaterialTheme.spacing
    AppCard {
        Column(verticalArrangement = Arrangement.spacedBy(sp.sm)) {
            Text(
```

</details>

```kotlin
data class SyncStatus(
```
The household sync surface shown in the status chip + sync-settings (F8).

<details><summary>Used in the template — <code>feature/household/src/commonMain/kotlin/kpt/feature/household/ui/HouseholdHomeScreen.kt:217</code></summary>

```kotlin

@Composable
private fun SyncChip(status: SyncStatus, onClick: () -> Unit) {
    val sp = MaterialTheme.spacing
    val label = when {
        !status.enabled -> stringResource(Res.string.screens_household_sync_off)
        status.conflictCount > 0 -> stringResource(Res.string.screens_household_sync_conflict, status.conflictCount)
```

</details>

```kotlin
data class HouseholdHome(
```
The composed read-model the household home screen renders (F8). A null `household` is the "no household yet" state (the Create / Join empty surface); otherwise the shared space is populated.

<details><summary>Used in the template — <code>feature/household/src/commonMain/kotlin/kpt/feature/household/ui/AddSharedExpenseViewModel.kt:41</code></summary>

```kotlin
    val members: StateFlow<List<HouseholdMember>> =
        householdRepository.home(viewModelScope).state
            .map { (it as? ScreenState.Content<HouseholdHome>)?.data?.members.orEmpty() }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    /** Amount as typed. */
    var amountText by mutableStateOf("")
```

</details>

```kotlin
data class SharedExpenseConflict(
```
One unresolved field-level divergence between the local and remote copy of an expense (F8).

<details><summary>Used in the template — <code>feature/household/src/commonMain/kotlin/kpt/feature/household/ui/SyncSettingsScreen.kt:75</code></summary>

```kotlin
    val sp = MaterialTheme.spacing
    val conflictsState by viewModel.conflicts.state.collectAsStateWithLifecycle(ScreenState.Loading)
    val conflicts = (conflictsState as? ScreenState.Content<List<SharedExpenseConflict>>)?.data.orEmpty()

    Scaffold(
        modifier = modifier.testTag(TestTags.SyncSettings.SCAFFOLD),
        topBar = {
```

</details>

```kotlin
fun memberBalancesOf(members: List<HouseholdMember>, expenses: List<SharedExpense>): List<MemberBalance>
```
Net balance per member across `expenses`, under each expense's `SplitKind`. Pure. EQUAL: the amount splits across every member (payer included). OTHERS: it splits across everyone but the payer (who fronted it).

```kotlin
fun totalSharedSpendOf(expenses: List<SharedExpense>): Double = expenses.sumOf { it.amount }
```
Total shared spending across `expenses`. Pure.

```kotlin
fun syncStatusOf(cloudSyncEnabled: Boolean, expenses: List<SharedExpense>, lastSyncedMs: Long?): SyncStatus =
```
The sync status folded from a household's cloud-sync flag + its expenses' sync states. Pure.

### `core/model/src/commonMain/kotlin/kpt/core/model/insights/Insight.kt`

```kotlin
enum class InsightsPeriod(
```
The analytics period the Insights screen scopes every projection to (F7).

<details><summary>Used in the template — <code>feature/insights/src/commonMain/kotlin/kpt/feature/insights/di/InsightsModule.kt:31</code></summary>

```kotlin
    viewModel { InsightsOverviewViewModel(insightsRepository = get()) }
    viewModel { params ->
        SpendingByCategoryViewModel(insightsRepository = get(), period = params.get<InsightsPeriod>())
    }
    viewModel { params ->
        CashflowTrendViewModel(insightsRepository = get(), period = params.get<InsightsPeriod>())
    }
```

</details>

```kotlin
data class PeriodSummary(
```
Income / expense / net rolled up across a period (F7).

<details><summary>Used in the template — <code>feature/insights/src/commonMain/kotlin/kpt/feature/insights/ui/InsightsOverviewScreen.kt:197</code></summary>

```kotlin

@Composable
private fun SummaryHero(summary: PeriodSummary) {
    val sp = MaterialTheme.spacing
    HeroCard(modifier = Modifier.testTag(TestTags.Overview.HERO)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
```

</details>

```kotlin
data class CategorySpend(
```
One expense category's share of period spending (F7).

<details><summary>Used in the template — <code>feature/insights/src/commonMain/kotlin/kpt/feature/insights/ui/SpendingByCategoryScreen.kt:129</code></summary>

```kotlin

@Composable
private fun DonutHeader(categories: List<CategorySpend>, total: Double) {
    val sp = MaterialTheme.spacing
    HeroCard {
        Column(
            modifier = Modifier.fillMaxWidth(),
```

</details>

```kotlin
data class CategoryBreakdown(
```
Period spending split by category, sorted highest-first (F7).

<details><summary>Used in the template — <code>feature/insights/src/commonMain/kotlin/kpt/feature/insights/ui/SpendingByCategoryViewModel.kt:30</code></summary>

```kotlin

    /** The per-category spend breakdown for the fixed period, highest-first. */
    val breakdown: ScreenDataStream<CategoryBreakdown> =
        insightsRepository.categoryBreakdown(flowOf(period), viewModelScope)

    override fun handleAction(action: Nothing) = Unit
}
```

</details>

```kotlin
data class CashflowMonth(
```
One month's income / expense / net in the cash-flow series (F7).

<details><summary>Used in the template — <code>feature/insights/src/commonMain/kotlin/kpt/feature/insights/ui/CashflowTrendScreen.kt:143</code></summary>

```kotlin

@Composable
private fun MonthRow(month: CashflowMonth, modifier: Modifier = Modifier) {
    val sp = MaterialTheme.spacing
    AppCard(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
```

</details>

```kotlin
data class CashflowSeries(
```
Income vs expense across the period's months, oldest-first (F7).

<details><summary>Used in the template — <code>feature/insights/src/commonMain/kotlin/kpt/feature/insights/ui/CashflowTrendViewModel.kt:30</code></summary>

```kotlin

    /** Per-month income / expense / net across the fixed period, oldest-first. */
    val series: ScreenDataStream<CashflowSeries> =
        insightsRepository.cashflow(flowOf(period), viewModelScope)

    override fun handleAction(action: Nothing) = Unit
}
```

</details>

```kotlin
data class InsightsOverview(
```
The composed read-model the Insights overview screen renders — a single projection folded from the period's transactions, month summaries and the net-worth trend (F7).

<details><summary>Used in the template — <code>feature/insights/src/commonMain/kotlin/kpt/feature/insights/ui/InsightsOverviewViewModel.kt:37</code></summary>

```kotlin

    /** The composed overview projection for [period] — summary, spending trend, top categories, net worth. */
    val overview: ScreenDataStream<InsightsOverview> =
        insightsRepository.overview(periodFlow, viewModelScope)

    /** Change the analytics period; the overview re-folds automatically. */
    fun setPeriod(value: InsightsPeriod) {
```

</details>

```kotlin
fun periodSummaryOf(monthSummaries: List<MonthSummary>): PeriodSummary = PeriodSummary(
```
Fold a list of per-month `MonthSummary` into a `PeriodSummary`. Pure.

```kotlin
fun categoryBreakdownOf(transactions: List<Transaction>): CategoryBreakdown
```
Break period `transactions` into per-category expense shares, highest-first. Income categories and income transactions are excluded (this is a SPENDING breakdown). Pure, stable.

```kotlin
fun cashflowSeriesOf(monthsOldestFirst: List<Pair<String, MonthSummary>>): CashflowSeries = CashflowSeries(
```
Build a cash-flow series from oldest-first `(yearMonth, MonthSummary)` pairs. Pure.

```kotlin
fun spendingTrendOf(monthsOldestFirst: List<Pair<String, MonthSummary>>): List<Double> =
```
Per-month expense totals, oldest-first — the overview spending-trend sparkline. Pure.

```kotlin
fun recentYearMonths(nowMs: Long, count: Int): List<String>
```
The last `count` calendar months as `YYYY-MM` strings, oldest-first, ending at `nowMs`'s month. Pure (caller passes the clock).

### `core/model/src/commonMain/kotlin/kpt/core/model/investments/Investment.kt`

```kotlin
data class Holding(
```
A holding in the user's portfolio (F6 Money Toolkit). Local; the live price comes from the networked `Quote` feed. `symbol` is the price-feed id (CoinGecko coin id, e.g. "bitcoin").

<details><summary>Used in the template — <code>feature/investments/src/commonMain/kotlin/kpt/feature/investments/ui/EditHoldingViewModel.kt:56</code></summary>

```kotlin
        private set

    private var existing: Holding? = null

    /** Write side. */
    val saveSubmit: SubmitHandler<Holding> = viewModelScope.submitHandler()
```

</details>

```kotlin
data class WatchSymbol(
```
A symbol on the watchlist — tracked for its price, with no position. Local.

<details><summary>Used in the template — <code>feature/investments/src/commonMain/kotlin/kpt/feature/investments/ui/AddWatchSymbolViewModel.kt:42</code></summary>

```kotlin

    /** Write side. */
    val saveSubmit: SubmitHandler<WatchSymbol> = viewModelScope.submitHandler()

    /** Update the symbol field. */
    fun onSymbolChange(value: String) {
        symbolText = value
```

</details>

```kotlin
data class Quote(
```
A live (or last-cached) price for one `symbol`, from the networked feed.

<details><summary>Used in the template — <code>feature/investments/src/commonMain/kotlin/kpt/feature/investments/ui/HoldingCard.kt:74</code></summary>

```kotlin
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(sp.xs)) {
                if (position.hasQuote) {
                    MoneyText(
                        text = formatMoney(position.marketValue),
                        tone = MoneyTone.Neutral,
                        style = MaterialTheme.typography.titleSmall,
```

</details>

```kotlin
data class PositionValue(
```
Computed value of one holding against its `quote` — the list/detail read model. Not persisted.

<details><summary>Used in the template — <code>feature/investments/src/commonMain/kotlin/kpt/feature/investments/ui/HoldingCard.kt:46</code></summary>

```kotlin
@Composable
internal fun HoldingCard(
    position: PositionValue,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val sp = MaterialTheme.spacing
```

</details>

```kotlin
data class PortfolioSummary(
```
Portfolio roll-up across every `PositionValue` — the list hero. Pure projection.

<details><summary>Used in the template — <code>feature/investments/src/commonMain/kotlin/kpt/feature/investments/ui/PortfolioListScreen.kt:161</code></summary>

```kotlin

@Composable
private fun PortfolioHero(summary: PortfolioSummary, asOfMs: Long?) {
    val sp = MaterialTheme.spacing
    HeroCard(modifier = Modifier.testTag(TestTags.PortfolioList.HERO)) {
        Column(verticalArrangement = Arrangement.spacedBy(sp.xs)) {
            Text(
```

</details>

```kotlin
fun positionValueOf(holding: Holding, quote: Quote?): PositionValue = PositionValue(holding, quote)
```
Build a `PositionValue` from a holding and the latest quote for its symbol. Pure.

```kotlin
fun portfolioSummaryOf(positions: List<PositionValue>): PortfolioSummary
```
Fold a list of positions into a `PortfolioSummary`. Pure, stable.

### `core/model/src/commonMain/kotlin/kpt/core/model/ledger/Budget.kt`

```kotlin
data class Budget(
```
A monthly spend limit for one `TransactionCategory` — purely local, no remote sync. Backs the budgets half of F2.

<details><summary>Used in the template — <code>feature/transactions/src/commonMain/kotlin/kpt/feature/transactions/ui/CategorySpendCard.kt:125</code></summary>

```kotlin
                )
            } else {
                val noBudget = stringResource(Res.string.screens_budgets_no_budget)
                val hint = stringResource(Res.string.screens_budgets_set_limit_hint)
                Text(
                    text = "$noBudget · $hint",
                    style = MaterialTheme.typography.labelMedium,
```

</details>

```kotlin
data class CategorySpend(
```
Computed budget-vs-actual row for one category in a month — the budgets screen's read model. Joins a `Budget` (the limit) with the summed expense transactions of the same category + month (the `spent`).

<details><summary>Used in the template — <code>feature/insights/src/commonMain/kotlin/kpt/feature/insights/ui/SpendingByCategoryScreen.kt:129</code></summary>

```kotlin

@Composable
private fun DonutHeader(categories: List<CategorySpend>, total: Double) {
    val sp = MaterialTheme.spacing
    HeroCard {
        Column(
            modifier = Modifier.fillMaxWidth(),
```

</details>

```kotlin
data class BudgetSummary(
```
Total-budgeted vs total-spent for one month — the budgets screen header.

<details><summary>Used in the template — <code>feature/transactions/src/commonMain/kotlin/kpt/feature/transactions/ui/BudgetsScreen.kt:149</code></summary>

```kotlin

@Composable
private fun BudgetSummaryHero(summary: BudgetSummary) {
    val sp = MaterialTheme.spacing
    HeroCard(modifier = Modifier.testTag(TestTags.Budgets.SUMMARY)) {
        Column(verticalArrangement = Arrangement.spacedBy(sp.sm)) {
            Text(
```

</details>

```kotlin
data class MonthSummary(
```
Income / expense / net totals for one month — the transactions list header.

<details><summary>Used in the template — <code>feature/insights/src/commonTest/kotlin/kpt/feature/insights/ui/CashflowTrendViewModelTest.kt:57</code></summary>

```kotlin
        val series = cashflowSeriesOf(
            listOf(
                "2026-11" to MonthSummary(income = 3000.0, expense = 1800.0),
                "2026-12" to MonthSummary(income = 3200.0, expense = 2100.0),
            ),
        )
        assertEquals(listOf("2026-11", "2026-12"), series.months.map { it.yearMonth })
```

</details>

### `core/model/src/commonMain/kotlin/kpt/core/model/ledger/Transaction.kt`

```kotlin
data class Transaction(
```
One income or expense entry in the user's money ledger — purely local, no remote sync. Backs the F2 Transactions & budgets feature (Money Toolkit).

<details><summary>Used in the template — <code>feature/insights/src/commonTest/kotlin/kpt/feature/insights/ui/SpendingByCategoryViewModelTest.kt:71</code></summary>

```kotlin
    }

    private fun expense(category: TransactionCategory, amount: Double) = Transaction(
        id = "e-${category.name}-$amount",
        type = TransactionType.EXPENSE,
        amount = amount,
        category = category,
```

</details>

```kotlin
enum class TransactionType
```
Whether a transaction brings money in or takes it out.

<details><summary>Used in the template — <code>feature/insights/src/commonTest/kotlin/kpt/feature/insights/ui/SpendingByCategoryViewModelTest.kt:73</code></summary>

```kotlin
    private fun expense(category: TransactionCategory, amount: Double) = Transaction(
        id = "e-${category.name}-$amount",
        type = TransactionType.EXPENSE,
        amount = amount,
        category = category,
        accountId = null,
        note = null,
```

</details>

```kotlin
enum class TransactionCategory(val isIncome: Boolean = false)
```
High-level category for a `Transaction` — drives grouping, icons, the budget rows, and analytics.

<details><summary>Used in the template — <code>feature/insights/src/commonMain/kotlin/kpt/feature/insights/ui/InsightLabels.kt:64</code></summary>

```kotlin

/** Human-readable category label — Title-case of the enum name (FOOD → "Food", GROCERIES → "Groceries"). */
internal fun categoryLabel(category: TransactionCategory): String =
    category.name.lowercase().replaceFirstChar { it.uppercase() }

private val MONTH_ABBREV = listOf(
    "Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec",
```

</details>

### `core/model/src/commonMain/kotlin/kpt/core/model/ledger/YearMonth.kt`

```kotlin
fun yearMonthOf(epochMs: Long): String
```
The ISO `YYYY-MM` month bucket of an epoch-millis instant, in the device's current time zone.

```kotlin
fun currentYearMonth(): String = yearMonthOf(Clock.System.now().toEpochMilliseconds())
```
The current `YYYY-MM` in the device's time zone — the month the F2 screens default to.

### `core/model/src/commonMain/kotlin/kpt/core/model/money/Account.kt`

```kotlin
data class Account(
```
A manual financial account the user keeps by hand — purely local, no remote sync. Backs the F1 Accounts & net worth feature (Money Toolkit). Each account has a `kind`, a `currencyCode` and a `currentBalance` (the latest recorded figure).

<details><summary>Used in the template — <code>feature/accounts/src/commonMain/kotlin/kpt/feature/accounts/ui/AccountDetailScreen.kt:159</code></summary>

```kotlin
) {
    val account by stream.account.state.collectAsStateWithLifecycle(initialValue = ScreenState.Loading)
    val title = (account as? ScreenState.Content<Account>)?.data?.name.orEmpty()
    TopAppBar(
        title = {
            Text(
                title,
```

</details>

```kotlin
enum class AccountKind
```
High-level account category used for grouping, icons, analytics, and the liability rule.

<details><summary>Used in the template — <code>feature/accounts/src/commonMain/kotlin/kpt/feature/accounts/ui/AccountLabels.kt:33</code></summary>

```kotlin

/** The localized string resource for an [AccountKind]'s label. */
internal fun accountKindLabelRes(kind: AccountKind): StringResource = when (kind) {
    AccountKind.CASH -> Res.string.screens_accounts_kind_cash
    AccountKind.BANK -> Res.string.screens_accounts_kind_bank
    AccountKind.MOBILE_WALLET -> Res.string.screens_accounts_kind_mobile_wallet
    AccountKind.SAVINGS -> Res.string.screens_accounts_kind_savings
```

</details>

### `core/model/src/commonMain/kotlin/kpt/core/model/money/BalanceSnapshot.kt`

```kotlin
data class BalanceSnapshot(
```
One recorded balance for an `Account` at a point in time — purely local. Snapshots are append-only history: recording a new balance inserts a row and updates `Account.currentBalance`.

<details><summary>Used in the template — <code>feature/accounts/src/commonMain/kotlin/kpt/feature/accounts/ui/AccountDetailScreen.kt:199</code></summary>

```kotlin
private fun AccountDetailContent(
    account: Account,
    snapshots: List<BalanceSnapshot>,
    onUpdateBalanceClick: () -> Unit,
) {
    val sp = MaterialTheme.spacing
    LazyColumn(
```

</details>

### `core/model/src/commonMain/kotlin/kpt/core/model/profile/ProfileInfo.kt`

```kotlin
data class ProfileInfo(
```
What the profile screen displays. In the template this carries only the app's display name — the demo profile is a local, signed-out placeholder.

<details><summary>Used in the template — <code>feature/profile/src/commonMain/kotlin/kpt/feature/profile/demo/ProfileDemoBody.kt:86</code></summary>

```kotlin
@Composable
private fun ProfileDemoContent(
    profile: ProfileInfo,
    demoAccountIds: IntRange,
    demoAccountId: Int,
    onSelectDemoAccount: (Int) -> Unit,
    modifier: Modifier = Modifier,
```

</details>

### `core/model/src/commonMain/kotlin/kpt/core/model/security/Vault.kt`

```kotlin
enum class DocumentType
```
The kind of document kept in the vault (F9).

<details><summary>Used in the template — <code>feature/security/src/commonMain/kotlin/kpt/feature/security/ui/AddDocumentScreen.kt:129</code></summary>

```kotlin
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                val types = DocumentType.entries
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier.fillMaxWidth().testTag(TestTags.AddDocument.TYPE),
                ) {
                    types.forEachIndexed { index, docType ->
```

</details>

```kotlin
data class VaultDocument(
```
A document in the local encrypted vault (F9). The template demo stores METADATA only (the bytes are represented by `sizeBytes`); a fork wires the real secure-storage seam to keep the content.

<details><summary>Used in the template — <code>feature/security/src/commonMain/kotlin/kpt/feature/security/ui/DocumentVaultScreen.kt:137</code></summary>

```kotlin

@Composable
private fun DocumentRow(document: VaultDocument, modifier: Modifier = Modifier) {
    val sp = MaterialTheme.spacing
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
```

</details>

```kotlin
data class VaultSummary(
```
Roll-up of the vault contents — the entry card on the security home (F9).

<details><summary>Used in the template — <code>feature/security/src/commonMain/kotlin/kpt/feature/security/ui/SecurityHomeViewModel.kt:31</code></summary>

```kotlin

    /** Vault roll-up (count + total size) for the entry card. */
    val summary: StateFlow<VaultSummary> = vaultRepository.summary()
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            VaultSummary(count = 0, totalBytes = 0L),
```

</details>

```kotlin
data class SecuritySettings(
```
Net-new local security settings (F9) — app-lock/biometric/auto-lock live in the app-lock feature.

<details><summary>Used in the template — <code>core/data/src/commonMain/kotlin/kpt/core/data/security/impl/VaultRepositoryImpl.kt:52</code></summary>

```kotlin
    @FromStore(AppStoreIds.VaultDocumentsMutable) private val documentWriteStore: MutableStore<String, VaultDocument>,
    @FromStore(AppStoreIds.SecuritySettingsMutable)
    private val settingsWriteStore: MutableStore<String, SecuritySettings>,
    private val vaultDao: VaultDocumentDao,
    private val settingsDao: SecuritySettingsDao,
) : VaultRepository {
```

</details>

```kotlin
fun vaultSummaryOf(documents: List<VaultDocument>): VaultSummary =
```
Fold the vault documents into a `VaultSummary`. Pure.

### `core/model/src/commonMain/kotlin/kpt/core/model/subscriptions/Subscription.kt`

```kotlin
enum class SubscriptionKind
```
Whether a recurring item is a bill or a subscription — drives the card chip + grouping (F5).

<details><summary>Used in the template — <code>feature/subscriptions/src/commonMain/kotlin/kpt/feature/subscriptions/ui/AddOrEditSubscriptionScreen.kt:139</code></summary>

```kotlin
                ) {
                    SegmentedButton(
                        selected = viewModel.kind == SubscriptionKind.BILL,
                        onClick = { viewModel.onKindChange(SubscriptionKind.BILL) },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    ) { Text(stringResource(Res.string.screens_subscriptions_kind_bill)) }
                    SegmentedButton(
```

</details>

```kotlin
enum class Cadence
```
How often a recurring item charges — drives the monthly-cost roll-up + next-due advance (F5).

<details><summary>Used in the template — <code>feature/subscriptions/src/commonMain/kotlin/kpt/feature/subscriptions/ui/AddOrEditSubscriptionScreen.kt:168</code></summary>

```kotlin
                ) {
                    SegmentedButton(
                        selected = viewModel.cadence == Cadence.WEEKLY,
                        onClick = { viewModel.onCadenceChange(Cadence.WEEKLY) },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 3),
                    ) { Text(stringResource(Res.string.screens_subscriptions_cadence_weekly)) }
                    SegmentedButton(
```

</details>

```kotlin
enum class DueBucket
```
Where an item sits relative to now — the list groups by this (F5).

<details><summary>Used in the template — <code>feature/subscriptions/src/commonMain/kotlin/kpt/feature/subscriptions/ui/SubscriptionDetailScreen.kt:134</code></summary>

```kotlin
            modifier = Modifier.fillMaxSize().padding(padding),
        ) { ui, _ ->
            val overdue = dueBucketOf(ui.subscription.nextDueMs, viewModel.nowMs()) == DueBucket.OVERDUE
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = sp.lg),
                contentPadding = PaddingValues(top = sp.sm, bottom = sp.xxl),
                verticalArrangement = Arrangement.spacedBy(sp.lg),
```

</details>

```kotlin
data class Subscription(
```
A recurring bill or subscription the user tracks (F5 Money Toolkit). Purely local, no remote sync.

<details><summary>Used in the template — <code>feature/subscriptions/src/commonMain/kotlin/kpt/feature/subscriptions/ui/EditSubscriptionViewModel.kt:71</code></summary>

```kotlin
        private set

    private var existing: Subscription? = null

    /** Write side. */
    val saveSubmit: SubmitHandler<Subscription> = viewModelScope.submitHandler()
```

</details>

```kotlin
data class SubscriptionPayment(
```
One payment toward a `Subscription`. Purely local; append-only history.

<details><summary>Used in the template — <code>feature/subscriptions/src/commonMain/kotlin/kpt/feature/subscriptions/ui/MarkPaidViewModel.kt:64</code></summary>

```kotlin

    /** Write side. */
    val saveSubmit: SubmitHandler<SubscriptionPayment> = viewModelScope.submitHandler()

    init {
        viewModelScope.launch {
            val settled = subscriptionRepository.subscriptionDetail(subscriptionId, viewModelScope).state
```

</details>

```kotlin
fun Subscription.monthlyCost(): Double = when (cadence)
```
The `Subscription.amount` normalized to a per-month cost (weekly ×4.35, yearly ÷12).

```kotlin
fun totalMonthlyCostOf(items: List<Subscription>): Double = items.sumOf { it.monthlyCost() }
```
Sum of every item's normalized `monthlyCost` — the list hero roll-up. Pure.

```kotlin
fun dueBucketOf(nextDueMs: Long, nowMs: Long): DueBucket = when
```
Which `DueBucket` an item falls in, given `nowMs`. Pure.

```kotlin
fun advanceDue(nextDueMs: Long, cadence: Cadence): Long = nextDueMs + when (cadence)
```
The next due instant after a payment — advances `nextDueMs` by one `cadence` period. Pure.

```kotlin
fun bucketByDue(items: List<Subscription>, nowMs: Long): Map<DueBucket, List<Subscription>>
```
Group items into the three due buckets, each inner list ordered by soonest-due first. Pure, stable. Buckets with no items are still present (empty) so the screen can decide whether to render a header.

### `core/model/src/commonMain/kotlin/kpt/core/model/user/AuthState.kt`

```kotlin
sealed class AuthState
```
Models high level auth state for the application.

### `core/model/src/commonMain/kotlin/kpt/core/model/user/DarkThemeConfig.kt`

```kotlin
enum class DarkThemeConfig(val configName: String, val osValue: Int)
```
The user's dark-mode preference: follow the system, or force light/dark. `osValue` maps to the platform's own night-mode constant, so the choice can be handed straight to the OS rather than re-interpreted per platform.

<details><summary>Used in the template — <code>feature/onboarding/src/commonTest/kotlin/kpt/feature/onboarding/ui/OnboardingViewModelTest.kt:73</code></summary>

```kotlin
        override suspend fun verifyPasscode(candidate: String): Boolean = unused()
        override val observeLanguage: Flow<LanguageConfig> get() = unused()
        override val observeDarkThemeConfig: Flow<DarkThemeConfig> get() = unused()
        override val observeDynamicColorPreference: Flow<Boolean> get() = unused()
        override val observeScreenCapturePreference: Flow<Boolean> get() = unused()
        override val observeAnalyticsConsent: Flow<Boolean> get() = unused()
        override val observeCrashReportingConsent: Flow<Boolean> get() = unused()
```

</details>

### `core/model/src/commonMain/kotlin/kpt/core/model/user/LanguageConfig.kt`

```kotlin
enum class LanguageConfig(
```
Every language the app can be switched to, in the user's OWN language. GENERATED from core/registries/LOCALE_REGISTRY.yaml by `core/scripts/language-picker-sync.sh --write` — DO NOT HAND-EDIT.

<details><summary>Used in the template — <code>feature/onboarding/src/commonTest/kotlin/kpt/feature/onboarding/ui/OnboardingViewModelTest.kt:72</code></summary>

```kotlin
        override val hasPasscode: Boolean get() = unused()
        override suspend fun verifyPasscode(candidate: String): Boolean = unused()
        override val observeLanguage: Flow<LanguageConfig> get() = unused()
        override val observeDarkThemeConfig: Flow<DarkThemeConfig> get() = unused()
        override val observeDynamicColorPreference: Flow<Boolean> get() = unused()
        override val observeScreenCapturePreference: Flow<Boolean> get() = unused()
        override val observeAnalyticsConsent: Flow<Boolean> get() = unused()
```

</details>

### `core/model/src/commonMain/kotlin/kpt/core/model/user/ThemeBrand.kt`

```kotlin
enum class ThemeBrand(val brandName: String)
```
The selected colour brand. A fork extends this to offer its own palettes.

<details><summary>Used in the template — <code>feature/onboarding/src/commonTest/kotlin/kpt/feature/onboarding/ui/OnboardingViewModelTest.kt:79</code></summary>

```kotlin
        override val observeCrashReportingConsent: Flow<Boolean> get() = unused()
        override suspend fun setLanguage(language: LanguageConfig) = unused()
        override suspend fun setThemeBrand(themeBrand: ThemeBrand) = unused()
        override suspend fun setDarkThemeConfig(darkThemeConfig: DarkThemeConfig) = unused()
        override suspend fun setDynamicColorPreference(useDynamicColor: Boolean) = unused()
        override suspend fun setIsAuthenticated(isAuthenticated: Boolean) = unused()
        override suspend fun setIsUnlocked(isUnlocked: Boolean) = unused()
```

</details>

### `core/model/src/commonMain/kotlin/kpt/core/model/user/UnlockType.kt`

```kotlin
enum class UnlockType
```
How the user unlocks the app — passcode or biometric.

### `core/model/src/commonMain/kotlin/kpt/core/model/user/UserData.kt`

```kotlin
data class UserData(
```
Everything the app persists about the current user — theme, language, onboarding progress and the lock state.

<details><summary>Used in the template — <code>feature/onboarding/src/commonTest/kotlin/kpt/feature/onboarding/ui/OnboardingViewModelTest.kt:67</code></summary>

```kotlin
        }

        override val userData: StateFlow<UserData> get() = unused()
        override fun userDataStream(scope: CoroutineScope): ScreenDataStream<UserData> = unused()
        override val authToken: String? get() = unused()
        override val hasPasscode: Boolean get() = unused()
        override suspend fun verifyPasscode(candidate: String): Boolean = unused()
```

</details>

### `core/model/src/commonMain/kotlin/kpt/core/model/watchlist/WatchlistItem.kt`

```kotlin
data class WatchlistItem(
```
Domain model for a personal-watchlist row (the `read_local_list` demo).

<details><summary>Used in the template — <code>feature/add-to-watchlist/src/commonTest/kotlin/kpt/feature/addtowatchlist/ui/AddToWatchlistViewModelTest.kt:120</code></summary>

```kotlin
    }

    override fun watchlistStream(scope: CoroutineScope): ScreenDataStream<List<WatchlistItem>> =
        error("watchlistStream is the read-side feature's concern; not used by AddToWatchlistViewModel")
}
```

</details>

---

_92 type(s), 58 function(s)/property(ies); 142 carry KDoc at source; 1 authored example(s); 89 live call site(s)._
<!-- api-docs:end -->
