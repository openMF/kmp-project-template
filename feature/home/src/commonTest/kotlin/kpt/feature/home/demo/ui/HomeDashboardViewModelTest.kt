/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.home.demo.ui

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kpt.core.base.data.infra.Synchronizer
import kpt.core.base.store.screen.ExperimentalScreenDataStreamTestingApi
import kpt.core.base.store.screen.FetchPolicy
import kpt.core.base.store.screen.ScreenDataStream
import kpt.core.base.store.screen.ScreenState
import kpt.core.base.store.screen.screenDataStreamForTesting
import kpt.core.data.banking.BillReminderRepository
import kpt.core.data.banking.LoanRepository
import kpt.core.data.currency.CurrencyRepository
import kpt.core.data.economic.EconomicRatesRepository
import kpt.core.model.banking.BillReminder
import kpt.core.model.banking.Loan
import kpt.core.model.currency.ExchangeRates
import kpt.core.model.currency.RateHistory
import kpt.core.model.currency.RateHistoryKey
import kpt.core.model.economic.InterestRateSeries
import kpt.core.store.economic.impl.InterestRateSeriesKey
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Focused archetype showcase test for the **PERIODIC(300_000L)** pattern in
 * [HomeViewModel].
 *
 * The home dashboard exchange-rate tile must auto-refresh every 5 minutes in the
 * background without requiring a user pull-to-refresh. This is implemented by
 * passing [FetchPolicy.PERIODIC] with [HomeViewModel.EXCHANGE_RATE_REFRESH_INTERVAL_MS]
 * when opening the exchange-rate stream.
 *
 * Full dashboard-state + fan-in tests (slots, aggregates, RefreshAll, RetryRates, etc.)
 * live in [HomeViewModelTest].
 */
@OptIn(ExperimentalCoroutinesApi::class, ExperimentalScreenDataStreamTestingApi::class)
class HomeDashboardViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    /**
     * **Archetype showcase: PERIODIC(300_000L)**
     *
     * The exchange-rate tile MUST be opened with [FetchPolicy.PERIODIC] at the
     * canonical 5-minute (300 000 ms) cadence. Any other policy — in particular the
     * default [FetchPolicy.NETWORK_WITH_CACHE] — would require the user to manually
     * pull-to-refresh to see an updated FX rate, breaking the "ambient, always-fresh"
     * UX contract of the home dashboard.
     */
    @Test
    fun periodic_policy_is_configured() = runTest {
        val currency = FakeDashboardCurrencyRepository()
        buildViewModel(currency = currency)
        dispatcher.scheduler.advanceUntilIdle()

        val policy = currency.lastFetchPolicy
        assertTrue(
            policy is FetchPolicy.PERIODIC,
            "Exchange-rate tile must use FetchPolicy.PERIODIC — found: $policy",
        )
        assertEquals(
            HomeViewModel.EXCHANGE_RATE_REFRESH_INTERVAL_MS,
            policy.intervalMillis,
            "Periodic interval must be exactly ${HomeViewModel.EXCHANGE_RATE_REFRESH_INTERVAL_MS} ms (5 minutes).",
        )
    }

    /**
     * **Nav-scoped VM regression (Phase 3 / AC-13 of 03-vm-scoping.md).**
     *
     * `HomeScreen` migrated to `retainedKoinViewModel()` — the same VM instance now
     * survives across bottom-nav tab switches instead of being re-created. The dashboard
     * collects the ViewModel's streams directly (there is no retained state object), so the
     * regression signal is that the SAME stream instance is re-collectable after the tab has
     * been away long enough for every collector to have stopped, and yields the same decision.
     */
    @Test
    fun `streams re-emit after a subscriber dip — nav-scoped VM regression`() = runTest {
        val vm = buildViewModel()
        dispatcher.scheduler.advanceUntilIdle()

        // First collect — the stream decides its initial state.
        val firstExchange = vm.exchangeRate.state.first()
        val firstRates = vm.rates.state.first()

        // Simulate tab-switch: no active collectors; drive the scheduler well past any
        // WhileSubscribed-style stop timeout a screen wrapper might use.
        dispatcher.scheduler.advanceTimeBy(6_000L)
        dispatcher.scheduler.advanceUntilIdle()

        // Second collect (simulates tab return + re-subscribe) — same instance, same decision.
        assertEquals(
            firstExchange,
            vm.exchangeRate.state.first(),
            "the exchange-rate stream must re-emit the same decision after a subscriber-count dip",
        )
        assertEquals(
            firstRates,
            vm.rates.state.first(),
            "the combined rates stream must re-emit the same decision after a subscriber-count dip",
        )
    }

    // region helpers

    private fun buildViewModel(
        currency: FakeDashboardCurrencyRepository = FakeDashboardCurrencyRepository(),
    ): HomeViewModel = HomeViewModel(
        loanRepository = EmptyLoanRepository,
        billReminderRepository = EmptyBillReminderRepository,
        economicRatesRepository = LoadingEconomicRatesRepository,
        currencyRepository = currency,
        accountRepository = FakeAccountRepository(),
    )

    // endregion
}

// region Minimal test doubles (file-private)

@OptIn(ExperimentalScreenDataStreamTestingApi::class)
internal class FakeDashboardCurrencyRepository : CurrencyRepository {
    override suspend fun syncWith(synchronizer: Synchronizer): Boolean = true
    private val source = MutableStateFlow<ScreenState<ExchangeRates>>(ScreenState.Loading)
    var lastFetchPolicy: FetchPolicy? = null
        private set

    override fun exchangeRatesStream(
        baseCurrency: String,
        scope: CoroutineScope,
        fetchPolicy: FetchPolicy,
    ): ScreenDataStream<ExchangeRates> {
        lastFetchPolicy = fetchPolicy
        return screenDataStreamForTesting(
            state = source,
            refreshTrigger = MutableSharedFlow(extraBufferCapacity = 64),
        )
    }

    override fun spotRateStream(
        baseCurrency: String,
        online: Boolean,
        scope: CoroutineScope,
    ): ScreenDataStream<ExchangeRates> = screenDataStreamForTesting(state = source)

    override fun rateHistoryStream(
        keyFlow: Flow<RateHistoryKey>,
        scope: CoroutineScope,
    ): ScreenDataStream<RateHistory> = throw UnsupportedOperationException(
        "Home dashboard does not subscribe to rate-history streams.",
    )
}

@OptIn(ExperimentalScreenDataStreamTestingApi::class)
internal object EmptyLoanRepository : LoanRepository {
    private val empty = MutableStateFlow<List<Loan>>(emptyList())

    override fun loansStream(scope: CoroutineScope): ScreenDataStream<List<Loan>> =
        screenDataStreamForTesting(empty.map { if (it.isEmpty()) ScreenState.Empty else ScreenState.Content(it) })
    override fun loanDetailStream(id: String, scope: CoroutineScope): ScreenDataStream<Loan> =
        screenDataStreamForTesting(empty.map { ScreenState.Empty })
    override suspend fun upsert(loan: Loan) = Unit
    override suspend fun delete(id: String) = Unit
}

@OptIn(ExperimentalScreenDataStreamTestingApi::class)
internal object EmptyBillReminderRepository : BillReminderRepository {
    private val empty = MutableStateFlow<List<BillReminder>>(emptyList())

    override fun billRemindersStream(scope: CoroutineScope): ScreenDataStream<List<BillReminder>> =
        screenDataStreamForTesting(empty.map { ScreenState.Empty })

    override fun billReminderDetailStream(id: String, scope: CoroutineScope): ScreenDataStream<BillReminder> =
        screenDataStreamForTesting(empty.map { ScreenState.Empty })
    override fun observeUpcoming(maxDays: Int): Flow<List<BillReminder>> = empty
    override suspend fun upsert(bill: BillReminder) = throw UnsupportedOperationException()
    override suspend fun delete(id: String) = throw UnsupportedOperationException()
    override fun observeTotalUpcomingAmount(maxDays: Int): Flow<Double> = throw UnsupportedOperationException()
}

@OptIn(ExperimentalScreenDataStreamTestingApi::class)
internal object LoadingEconomicRatesRepository : EconomicRatesRepository {
    override fun interestRateSeriesStream(
        key: InterestRateSeriesKey,
        scope: CoroutineScope,
    ): ScreenDataStream<InterestRateSeries> = screenDataStreamForTesting(
        state = MutableStateFlow(ScreenState.Loading),
        refreshTrigger = MutableSharedFlow<Unit>(extraBufferCapacity = 64)
            .also { trigger -> trigger.onEach {}.launchIn(scope) },
    )

    override fun interestRateSeriesStream(
        keyFlow: Flow<InterestRateSeriesKey>,
        scope: CoroutineScope,
    ): ScreenDataStream<InterestRateSeries> = throw UnsupportedOperationException()
}

// endregion
