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

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kpt.core.base.store.screen.FetchPolicy
import kpt.core.base.store.screen.ScreenDataStream
import kpt.core.base.store.screen.asLocalScreenDataStream
import kpt.core.base.store.screen.combineScreenStreams
import kpt.core.base.store.screen.emptyIfContent
import kpt.core.base.store.screen.mapContent
import kpt.core.base.ui.viewmodel.BaseViewModel
import kpt.core.data.banking.BillReminderRepository
import kpt.core.data.banking.LoanRepository
import kpt.core.data.currency.CurrencyRepository
import kpt.core.data.economic.EconomicRatesRepository
import kpt.core.data.money.AccountRepository
import kpt.core.model.banking.BillReminder
import kpt.core.model.currency.ExchangeRates
import kpt.core.store.economic.impl.InterestRateSeriesKey

/**
 * **Home dashboard ViewModel — the DASHBOARD FAN-OUT read shape.**
 *
 * Four independent cards, four independent streams, each EXPOSED as-is: one card can be Loading
 * while another shows Content, and the dashboard collects each stream's state for its card and its
 * freshness for the card's indicator. Nothing is copied into a `HomeUiState` — there is none;
 * `S = Unit` — so no card's state can lag the stream that produced it.
 *
 * Sources split by character:
 *  - [exchangeRate] and the two FRED rate streams behind [rates] are network-backed
 *    `ScreenDataStream`s with their own Loading/Error/Content + freshness. The two rate streams are
 *    folded into ONE stream with [combineScreenStreams] (Content only when both are; freshness is
 *    the worse of the two; `retry()` fans out to both).
 *  - [loans] derives the summary from the loans Store's stream with [mapContent].
 *  - [bills] is a purely local reactive `Flow` (a filtered DAO projection, not the bills Store's
 *    full-list read) lifted with [asLocalScreenDataStream] — Loading first, Content per emission,
 *    `Empty` when nothing is due.
 */
class HomeViewModel(
    loanRepository: LoanRepository,
    billReminderRepository: BillReminderRepository,
    economicRatesRepository: EconomicRatesRepository,
    currencyRepository: CurrencyRepository,
    accountRepository: AccountRepository,
) : BaseViewModel<Unit, Nothing, HomeAction>(Unit) {

    /**
     * **Net-worth headline card (F1 Accounts & net worth).** The Money Toolkit's top figure — net
     * worth (assets − liabilities), its split and account count, derived from the accounts Store's
     * stream with [mapContent] and lifted to `Empty` when there are no accounts yet, so the card
     * shows a "add accounts" prompt rather than $0. The trend series for the sparkline is a SECOND
     * flow ([netWorthTrend]) — different data, not a split-read of the account rows.
     */
    val netWorth: ScreenDataStream<NetWorthSummary> = accountRepository.accountsStream(viewModelScope)
        .mapContent { accounts, _ ->
            NetWorthSummary(
                netWorth = accounts.sumOf { it.netWorthContribution },
                totalAssets = accounts.filterNot { it.isLiability }.sumOf { it.currentBalance },
                totalLiabilities = accounts.filter { it.isLiability }.sumOf { it.currentBalance },
                accountCount = accounts.size,
            )
        }
        .emptyIfContent { it.accountCount == 0 }

    /**
     * The net-worth trend (oldest first), folded from every account's balance snapshots — drives the
     * card's sparkline and the "since last update" delta. A local `Flow` lifted to a `StateFlow`, kept
     * alive only while the dashboard is on screen.
     */
    val netWorthTrend: StateFlow<List<Double>> = accountRepository.netWorthTrend()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STATE_TIMEOUT_MS), emptyList())

    /**
     * **Archetype showcase: PERIODIC(300_000L)**
     *
     * The home dashboard exchange-rate tile is an ambient surface — the user expects
     * it to stay fresh without manually pulling to refresh. By passing
     * [FetchPolicy.PERIODIC] with a 5-minute cadence the framework's [ScreenDataStream]
     * fires a background refresh every 5 minutes automatically, through the same
     * debounce + lastContent preservation pipeline as a user-tap refresh.
     */
    val exchangeRate: ScreenDataStream<ExchangeRates> = currencyRepository.exchangeRatesStream(
        baseCurrency = "USD",
        scope = viewModelScope,
        fetchPolicy = FetchPolicy.PERIODIC(intervalMillis = EXCHANGE_RATE_REFRESH_INTERVAL_MS),
    )

    /**
     * Rates quick view: Fed Funds + 30Y Mortgage as ONE stream. `combineScreenStreams` applies the
     * canonical priority (NoNetwork > Loading > Unauthenticated > Error > Empty > Content), carries
     * the worse of the two freshness bands, and fans `retry()` / `refresh()` out to both series.
     */
    val rates: ScreenDataStream<RatesQuickView> = combineScreenStreams(
        economicRatesRepository.interestRateSeriesStream(key = FedFundsKey, scope = viewModelScope),
        economicRatesRepository.interestRateSeriesStream(key = Mortgage30YKey, scope = viewModelScope),
    ) { fed, mortgage ->
        RatesQuickView(
            fedFundsPercent = fed.current,
            mortgage30YPercent = mortgage.current,
        )
    }

    /** Loans summary card: the loans Store's stream (empty portfolio → Empty) projected with [mapContent]. */
    val loans: ScreenDataStream<LoansSummary> = loanRepository.loansStream(viewModelScope)
        .mapContent { loans, _ ->
            LoansSummary(
                count = loans.size,
                totalMonthlyEmi = loans.sumOf { it.monthlyPayment },
                totalOutstanding = loans.sumOf { it.principalRemaining },
                loans = loans,
            )
        }

    /** Upcoming bills (next 7 days) — a local filtered projection; nothing to refetch, so refresh is a no-op. */
    val bills: ScreenDataStream<List<BillReminder>> = billReminderRepository
        .observeUpcoming(maxDays = UPCOMING_BILLS_WINDOW_DAYS)
        .asLocalScreenDataStream()
        .emptyIfContent { it.isEmpty() }

    override fun handleAction(action: HomeAction) = when (action) {
        HomeAction.RefreshAll -> {
            exchangeRate.refresh()
            rates.refresh()
            // Loans + Bills are local reactive Flows — nothing to refresh.
        }
        HomeAction.RetryExchangeRate -> exchangeRate.retry()
        HomeAction.RetryRates -> rates.retry()
    }

    /** Stream tuning shared by every card on the dashboard. */
    companion object {
        /** Lookahead window for the "Upcoming Bills" widget. */
        const val UPCOMING_BILLS_WINDOW_DAYS: Int = 7

        /** `WhileSubscribed` stop-timeout for the net-worth trend `StateFlow` (ms). */
        const val STATE_TIMEOUT_MS: Long = 5_000L

        /**
         * **Archetype: PERIODIC** — background refresh cadence for the exchange-rate tile.
         *
         * 5 minutes (300 000 ms). FX rates are volatile; refreshing every 5 minutes keeps
         * the dashboard tile reasonably fresh without hammering the Frankfurter API. The
         * ticker fires through [ScreenDataStream]'s internal refresh pipeline so last-known
         * content is preserved across intervals and no Loading flicker occurs.
         */
        const val EXCHANGE_RATE_REFRESH_INTERVAL_MS: Long = 300_000L

        /** Effective Federal Funds Rate — the overnight bank-to-bank lending rate. */
        val FedFundsKey: InterestRateSeriesKey = InterestRateSeriesKey(
            seriesId = "DFF",
            name = "Federal Funds Rate",
            unit = "%",
            days = 30,
        )

        /** 30-Year Fixed Mortgage Average — Freddie Mac weekly survey. */
        val Mortgage30YKey: InterestRateSeriesKey = InterestRateSeriesKey(
            seriesId = "MORTGAGE30US",
            name = "30-Year Mortgage",
            unit = "%",
            days = 30,
        )
    }
}

/**
 * Compact projection of the user's loan portfolio for the home dashboard.
 *
 * Only the dashboard's summary surface needs these aggregates; the full list
 * lives on the Loans screen.
 *
 * @property count Number of tracked loans.
 * @property totalMonthlyEmi Sum of every loan's monthly EMI.
 * @property totalOutstanding Sum of every loan's remaining principal.
 */
data class LoansSummary(
    val count: Int,
    val totalMonthlyEmi: Double,
    val totalOutstanding: Double,
    /**
     * The actual loans, sorted soonest-due first. The home dashboard hero renders these as a
     * horizontally-scrollable carousel below the totals so users can flip through every loan
     * without leaving the dashboard.
     */
    val loans: List<kpt.core.model.banking.Loan> = emptyList(),
)

/**
 * Compact projection of the two headline rate series for the home dashboard.
 *
 * @property fedFundsPercent Latest Effective Federal Funds Rate, in percent.
 * @property mortgage30YPercent Latest 30-Year Fixed Mortgage Average, in percent.
 */
data class RatesQuickView(
    val fedFundsPercent: Double,
    val mortgage30YPercent: Double,
)

/**
 * Compact net-worth projection for the home dashboard headline card (F1).
 *
 * @property netWorth Assets minus liabilities, summed over every account.
 * @property totalAssets Sum of asset balances.
 * @property totalLiabilities Sum of liability balances (as a positive figure).
 * @property accountCount Number of accounts.
 */
data class NetWorthSummary(
    val netWorth: Double,
    val totalAssets: Double,
    val totalLiabilities: Double,
    val accountCount: Int,
)

/** What the dashboard can be asked to do. */
sealed interface HomeAction {
    /** Pull-to-refresh — fans out to every network-backed stream. */
    data object RefreshAll : HomeAction

    /** Retry just the Exchange Rate widget (after an error). */
    data object RetryExchangeRate : HomeAction

    /** Retry the Rates Quick widget (refreshes both FRED-backed streams). */
    data object RetryRates : HomeAction
}
