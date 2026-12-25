/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.rates.ui

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kpt.core.base.store.freshness.FreshnessSignal
import kpt.core.base.store.freshness.worst
import kpt.core.base.ui.viewmodel.BaseViewModel
import kpt.core.data.economic.EconomicRatesRepository

/**
 * **B7 Interest Rate Tracker** — canonical `NETWORK_WITH_CACHE` + DataFreshness showcase, on the
 * INDEPENDENT-CARDS read shape.
 *
 * Four FRED-backed streams, each EXPOSED as-is, so each row evolves independently — one card may
 * show Content while another is still Loading or surfacing an error. The screen collects each
 * stream's state for its `RateRowCard` and its freshness for the row indicator; nothing is copied
 * into a dashboard state object (`S = Unit`), so no row can lag its stream. Pull-to-refresh fans
 * out to all four streams.
 *
 * Stream lifecycle is owned by the framework's `ScreenDataStream` (built on top of Store5) — see
 * [RateStreamFactory]. The 24h Store5 TTL means the first subscription emits cached data
 * immediately, then silently refreshes from FRED.
 */
internal class InterestRatesViewModel(
    streamFactory: RateStreamFactory,
) : BaseViewModel<Unit, Nothing, RatesAction>(Unit) {

    /** Convenience constructor — uses the default repository-backed stream factory. */
    constructor(repository: EconomicRatesRepository) : this(DefaultRateStreamFactory(repository))

    /** Federal funds rate row — its own stream, so one slow series does not hold the others. */
    val fedFunds: RateStream = streamFactory.open(RateSeriesCatalog.FedFunds, viewModelScope)

    /** Bank prime rate row. Its own stream, so one FRED series failing does not blank the dashboard. */
    val prime: RateStream = streamFactory.open(RateSeriesCatalog.Prime, viewModelScope)

    /** 30-year mortgage rate row. */
    val mortgage30Y: RateStream = streamFactory.open(RateSeriesCatalog.Mortgage30Y, viewModelScope)

    /** 10-year treasury yield row. */
    val treasury10Y: RateStream = streamFactory.open(RateSeriesCatalog.Treasury10Y, viewModelScope)

    /**
     * Per-screen aggregate freshness for the TopAppBar [FreshnessIndicator] — the worst band across
     * all four FRED series, so the header indicator surfaces the weakest signal. Per-row freshness is
     * each stream's own `freshness`, collected by its `RateRowCard`.
     */
    val aggregateFreshness: Flow<FreshnessSignal> = combine(
        fedFunds.freshness,
        prime.freshness,
        mortgage30Y.freshness,
        treasury10Y.freshness,
    ) { fed, primeSignal, mortgage, treasury -> listOf(fed, primeSignal, mortgage, treasury).worst() }

    override fun handleAction(action: RatesAction) = when (action) {
        RatesAction.RefreshAll -> {
            fedFunds.refresh()
            prime.refresh()
            mortgage30Y.refresh()
            treasury10Y.refresh()
        }
        RatesAction.RetryFedFunds -> fedFunds.refresh()
        RatesAction.RetryPrime -> prime.refresh()
        RatesAction.RetryMortgage30Y -> mortgage30Y.refresh()
        RatesAction.RetryTreasury10Y -> treasury10Y.refresh()
    }
}

/** What the dashboard can be asked to do. */
sealed interface RatesAction {
    /** Pull-to-refresh — fans out to every backing stream. */
    data object RefreshAll : RatesAction

    /** Retry the Federal Funds Rate row (after a row-level error). */
    data object RetryFedFunds : RatesAction

    /** Retry the Prime Rate row. */
    data object RetryPrime : RatesAction

    /** Retry the 30-Year Mortgage row. */
    data object RetryMortgage30Y : RatesAction

    /** Retry the 10-Year Treasury row. */
    data object RetryTreasury10Y : RatesAction
}
