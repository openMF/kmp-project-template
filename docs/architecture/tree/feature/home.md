# `feature/home/`

> Part of [`feature/`](../feature.md)  
> **Measured:** 37 tracked files — 21× `.xml`, 12× `.kt`, 1× `.gitignore`, 1× `.md`, 1× `.kts`

**12 Kotlin files** — 1 screen(s), 1 ViewModel(s).

Screens: `HomeScreen`

ViewModels: `HomeViewModel`

**Consumes:** `core/store/banking`, `core/store/currency`, `core/store/economic`, `core/store/money`

**Store5 archetype(s) exercised:** `CACHE_ONLY`, `LOAD_ONCE`, `MEMORY_ONLY`, `NETWORK_WITH_CACHE`, `OFFLINE_LOCAL_ONLY`, `PERIODIC` — from `core/store/STORE_ARCHETYPES.yaml`, which product-health fails the build against when an archetype loses its last showcase.

### Docs in the tree

| Path | |
|---|---|
| `feature/home/README.md` | :feature:home |

<!-- tree-scaffold:end -->
## Significance

The dashboard, and the **4-way `combineScreenStates` fan-in**: loans summary, upcoming bills, rates and
an exchange rate, each an independent card with its own loading, empty, error and content state.

It is also a **fork seam**. `HomeDashboard` is public rather than internal because `cmp-navigation`'s
`ForkBackboneRegistry.homeBody` renders it as the default home body, and it lives in the fork-owned `demo/`
package so `--clean` removes it together with that default. A fork replaces the body without touching
the shell.

<!-- api-docs:begin module=feature/home sha=c41056a81d56ecd11a204b041fa7b15f7a46d0e8 -->
## API reference

_Generated from `feature/home` at tree `c41056a81d56` by `scripts/docs/api-docs-gen.sh`._
_Do not hand-edit inside this block — re-run the generator. Authored prose belongs outside it._

This module is **fork-owned and writable** — the opposite of `core-base/**`. It is published
here as a WORKED EXAMPLE: this is the shape a generator should produce for a new feature,
with its real Screen / ViewModel / Route wiring. Call into `core/**` and `core-base/**`
rather than re-declaring what they already own.

### `feature/home/src/commonMain/kotlin/kpt/feature/home/HomeDestination.kt`

```kotlin
data object HomeDestination
```
Route for the home GRAPH — what `navigateToHome` targets. Distinct from `HomeRoute` so a fork can nest extra destinations under home without the bottom bar's selection tracking breaking.

```kotlin
data object HomeRoute
```
Route for the home SCREEN itself, the graph's start destination.

```kotlin
fun NavController.navigateToHome(navOptions: NavOptions? = null)
```
Navigates to the home graph.

```kotlin
fun NavGraphBuilder.homeGraph(
```
The backbone home graph. `homeBody` is the fork-owned home content (default supplied by `cmp-navigation`'s `ForkBackboneRegistry.homeBody`); this template graph carries zero demo imports.

### `feature/home/src/commonMain/kotlin/kpt/feature/home/demo/HomeDashboard.kt`

```kotlin
fun HomeDashboard(
```
The demo dashboard: loans summary, upcoming bills, rates and an exchange rate, each an independent card.

<details><summary>Used in the template — <code>feature/home/src/commonTest/kotlin/kpt/feature/home/HomeScreenUiTest.kt:58</code></summary>

```kotlin
                    // production where cmp-navigation's ForkBackboneRegistry.homeBody supplies it.
                    homeBody = {
                        HomeDashboard(
                            onNavigateToAccounts = {},
                            onNavigateToLoans = {},
                            onNavigateToBills = {},
                            onNavigateToRates = {},
```

</details>

```kotlin
data class ToolsNav(
```
Navigation callbacks for the Money-Toolkit tool tiles, grouped so `HomeDashboard` stays well under the parameter-count limit as tools grow.

<details><summary>Used in the template — <code>feature/home/src/commonTest/kotlin/kpt/feature/home/HomeScreenUiTest.kt:64</code></summary>

```kotlin
                            onNavigateToRates = {},
                            onNavigateToExchangeRates = {},
                            toolsNav = ToolsNav(
                                onNavigateToTransactions = {},
                                onNavigateToGoals = {},
                                onNavigateToDebts = {},
                                onNavigateToSubscriptions = {},
```

</details>

### `feature/home/src/commonMain/kotlin/kpt/feature/home/demo/ui/HomeViewModel.kt`

```kotlin
class HomeViewModel(
```
**Home dashboard ViewModel — the DASHBOARD FAN-OUT read shape.** Four independent cards, four independent streams, each EXPOSED as-is: one card can be Loading while another shows Content, and the dashboard collects each stream's state for its card and its freshness for the card's indicator. Nothing is copied into a `HomeUiState` — there is none; `S = Unit` — so no card's state can lag the stream that produced it. Sources split by character: - `exchangeRate` and the two FRED rate streams behind `rates` are network-backed `ScreenDataStream`s with their own Loading/Error/Content + freshness. The two rate streams are folded into ONE stream with `combineScreenStreams` (Content only when both are; freshness is the worse of the two; `retry()` fans out to both). - `loans` derives the summary from the loans Store's stream with `mapContent`. - `bills` is a purely local reactive `Flow` (a filtered DAO projection, not the bills Store's full-list read) lifted with `asLocalScreenDataStream` — Loading first, Content per emission, `Empty` when nothing is due.

<details><summary>Used in the template — <code>feature/home/src/commonMain/kotlin/kpt/feature/home/demo/HomeDashboard.kt:193</code></summary>

```kotlin
    toolsNav: ToolsNav,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = retainedKoinViewModel(),
) {
    // Five independent streams, collected here for five independent cards. The ViewModel exposes
    // the streams; it never copies their states into a dashboard object — so no card can lag.
    val netWorth by viewModel.netWorth.state.collectAsStateWithLifecycle(ScreenState.Loading)
```

</details>

```kotlin
data class LoansSummary(
```
Compact projection of the user's loan portfolio for the home dashboard. Only the dashboard's summary surface needs these aggregates; the full list lives on the Loans screen.

<details><summary>Used in the template — <code>feature/home/src/commonMain/kotlin/kpt/feature/home/demo/HomeDashboard.kt:591</code></summary>

```kotlin
 */
@Composable
private fun HeroSnapshot(state: ScreenState<LoansSummary>) {
    kpt.core.base.designsystem.component.HeroCard {
        ScreenContent(
            state = state,
            onRetry = {},
```

</details>

```kotlin
data class RatesQuickView(
```
Compact projection of the two headline rate series for the home dashboard.

<details><summary>Used in the template — <code>feature/home/src/commonMain/kotlin/kpt/feature/home/demo/HomeDashboard.kt:837</code></summary>

```kotlin
@Composable
private fun RatesQuickCard(
    state: ScreenState<RatesQuickView>,
    freshness: FreshnessSignal,
    onRetry: () -> Unit,
    onSeeAll: () -> Unit,
) {
```

</details>

```kotlin
data class NetWorthSummary(
```
Compact net-worth projection for the home dashboard headline card (F1).

<details><summary>Used in the template — <code>feature/home/src/commonMain/kotlin/kpt/feature/home/demo/HomeDashboard.kt:481</code></summary>

```kotlin
@Composable
private fun NetWorthCard(
    state: ScreenState<NetWorthSummary>,
    trend: List<Double>,
    onClick: () -> Unit,
) {
    kpt.core.base.designsystem.component.HeroCard(
```

</details>

```kotlin
sealed interface HomeAction
```
What the dashboard can be asked to do.

<details><summary>Used in the template — <code>feature/home/src/commonMain/kotlin/kpt/feature/home/demo/HomeDashboard.kt:263</code></summary>

```kotlin
            state = rates,
            freshness = ratesFreshness,
            onRetry = { viewModel.trySendAction(HomeAction.RetryRates) },
            onSeeAll = onNavigateToRates,
        )

        ExchangeRateCard(
```

</details>

### `feature/home/src/commonMain/kotlin/kpt/feature/home/di/HomeModule.kt`

```kotlin
val HomeModule = module
```
Koin bindings for the home feature. Picked up by the generated feature-module aggregate, so removing the feature removes the module with it.

### `feature/home/src/commonMain/kotlin/kpt/feature/home/ui/TestTags.kt`

```kotlin
object TestTags
```
Test-tag registry for the home / bottom-nav dashboard. Consumed by: - `HomeScreen` via `Modifier.testTag(...)`.

<details><summary>Used in the template — <code>feature/accounts/src/commonMain/kotlin/kpt/feature/accounts/ui/AccountDetailScreen.kt:102</code></summary>

```kotlin

    Scaffold(
        modifier = modifier.testTag(TestTags.AccountDetail.SCAFFOLD),
        topBar = {
            AccountDetailTopBar(
                accountId = accountId,
                stream = viewModel,
```

</details>

- `const val SCREEN: String = "home.screen"` — Root `Scaffold` surface of `HomeScreen` — always rendered regardless of dashboard loading state. Stable target for Compose UI tests.
- `const val DASHBOARD_SCROLL: String = "home_dashboard_scroll"` — The vertically-scrollable dashboard `Column`.
- `const val NET_WORTH_CARD: String = "home_net_worth_card"` — The net-worth headline hero (accounts slot, F1). Tap target → onNavigateToAccounts.
- `const val TOOLS_GRID: String = "home_tools_grid"` — The responsive `KptGrid` of tool tiles under the Tools header (1 / 2 / 3 per row by window width).
- `const val RATES_FRED_KEY_MISSING: String = "home_rates_fred_key_missing"` — The rates card's setup notice when the build has no FRED key — shown instead of a retryable error.

---

_9 type(s), 9 function(s)/property(ies); 18 carry KDoc at source; 0 authored example(s); 8 live call site(s)._
<!-- api-docs:end -->
