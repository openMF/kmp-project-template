/*
 * Copyright 2025 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.currencyrates.ui

import androidx.lifecycle.viewModelScope
import io.github.mobilebytelabs.kmptoolkit.networkmonitor.NetworkMonitor
import io.github.mobilebytelabs.kmptoolkit.networkmonitor.NetworkStatus
import kotlinx.coroutines.flow.map
import kpt.core.base.store.screen.ScreenDataStream
import kpt.core.base.store.screen.combineContent
import kpt.core.base.store.screen.emptyIfContent
import kpt.core.base.store.screen.switchScreenStream
import kpt.core.base.ui.viewmodel.BaseViewModel
import kpt.core.data.currency.CurrencyRepository
import kpt.core.model.currency.ExchangeRates
import kpt.core.store.config.AppStoreRegistry

/**
 * **Archetype showcase: CACHE_ONLY + NETWORK_ONLY**
 *
 * In addition to the regular exchange-rates stream (NETWORK_WITH_CACHE default),
 * this ViewModel demonstrates policy routing based on network status:
 * - Online  → [FetchPolicy.NETWORK_ONLY]  (always-fresh spot rate, no stale cache)
 * - Offline → [FetchPolicy.CACHE_ONLY]    (read cached value, never call API)
 *
 * The [spotRate] property is the canonical reference implementation for this archetype pattern.
 * See [AppStoreRegistry.SpotRate] for the store registration.
 *
 * Both reads are EXPOSED as streams: the screen hands [rates] to `ScreenContent(stream = …)` and
 * collects `rates.freshness` for the TopAppBar indicator. The local form state ([RatesLocalState]:
 * search query, converter inputs) stays in `S`; the store's state never does.
 */
class CurrencyRatesViewModel(
    private val currencyRepository: CurrencyRepository,
    private val networkMonitor: NetworkMonitor,
) : BaseViewModel<RatesLocalState, Nothing, RatesAction>(RatesLocalState()) {

    private val stream = currencyRepository.exchangeRatesStream(
        baseCurrency = "USD",
        scope = viewModelScope,
    )

    /**
     * The rates filtered by the search query — the `NETWORK_WITH_CACHE` archetype, so a cached set
     * renders immediately and is replaced when the fetch lands. [combineContent] folds the local
     * query into the Content; a filter that leaves nothing is [ScreenState.Empty], not an empty list.
     */
    val rates: ScreenDataStream<RatesDisplay> = stream
        .combineContent(stateFlow) { rates, local, _ ->
            RatesDisplay(
                base = rates.base,
                date = rates.date,
                rates = rates.rates.filter {
                    local.searchQuery.isEmpty() || it.key.contains(local.searchQuery, true)
                },
            )
        }
        .emptyIfContent { it.rates.isEmpty() }

    /**
     * **Archetype: CACHE_ONLY + NETWORK_ONLY**
     *
     * Spot conversion rate for the currently-selected currency pair (defaults to
     * "USD"). Policy is chosen based on live network connectivity:
     * - Online  → [FetchPolicy.NETWORK_ONLY]:  skip cache, always fetch fresh rate.
     * - Offline → [FetchPolicy.CACHE_ONLY]:    read from cache, never call the API
     *   (avoids an error-state flicker when the user is known to be offline).
     *
     * [switchScreenStream] re-keys on every connectivity flip, so the displayed rate immediately
     * reflects the right freshness contract — and `retry()` reaches whichever stream is live now.
     */
    val spotRate: ScreenDataStream<ExchangeRates> = networkMonitor.networkStatus
        .map { status -> status is NetworkStatus.Available }
        .switchScreenStream { isOnline ->
            currencyRepository.spotRateStream(baseCurrency = "USD", online = isOnline, scope = viewModelScope)
        }

    /** Retries the failed fetch. */
    fun onRetry() {
        trySendAction(RatesAction.Retry)
    }

    /** Forces a fetch, bypassing the cache — what pull-to-refresh calls. */
    fun onRefresh() {
        trySendAction(RatesAction.Refresh)
    }

    override fun handleAction(action: RatesAction) = when (action) {
        is RatesAction.Search -> updateState { copy(searchQuery = action.query) }
        is RatesAction.ConverterAmount -> updateState { copy(converterAmount = action.amount) }
        is RatesAction.ConverterTarget -> updateState { copy(converterTarget = action.code) }
        // This stream reads at NETWORK_WITH_CACHE (the CurrencyRepository default), which already
        // refetches on every refresh — no force needed. retry() forces fresh on its own.
        RatesAction.Retry -> stream.retry()
        RatesAction.Refresh -> stream.refresh()
    }
}

/**
 * @property searchQuery filter applied to the rate list.
 * @property converterAmount raw amount text typed into the converter card (kept as
 *   String so the field renders partial/empty input; parsed at render time).
 * @property converterTarget target currency code the converter converts the base
 *   ([spotConversionRate]'s USD base) into. Uppercased at lookup time.
 */
data class RatesLocalState(
    val searchQuery: String = "",
    val converterAmount: String = "1",
    val converterTarget: String = "EUR",
)

/**
 * What the list renders: the base currency, its date, and the rates.
 *
 * @property base the base currency every rate is quoted against.
 * @property date the day the rates are for.
 * @property rates quote-code → rate.
 */
data class RatesDisplay(val base: String, val date: String, val rates: Map<String, Double>)

/** What the screen can be asked to do. */
sealed interface RatesAction {
    /**
     * The search query changed.
     *
     * @property query the new search text.
     */
    data class Search(val query: String) : RatesAction

    /**
     * The converter's amount changed.
     *
     * @property amount the amount as raw text, so a partially typed number survives recomposition.
     */
    data class ConverterAmount(val amount: String) : RatesAction

    /**
     * The converter's target currency changed.
     *
     * @property code the target currency code.
     */
    data class ConverterTarget(val code: String) : RatesAction

    /** Retry the failed fetch. */
    data object Retry : RatesAction

    /** Force a fetch, bypassing the cache. */
    data object Refresh : RatesAction
}
