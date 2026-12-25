/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.macro.ui

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kpt.core.base.store.freshness.FreshnessBand
import kpt.core.base.store.screen.ScreenDataStream
import kpt.core.base.store.screen.ScreenState
import kpt.core.base.store.screen.switchScreenStream
import kpt.core.base.ui.viewmodel.BaseViewModel
import kpt.core.data.economic.MacroIndicatorsRepository
import kpt.core.model.economic.IndicatorKind
import kpt.core.model.economic.MacroIndicator
import kpt.core.store.economic.impl.MacroIndicatorKey

/**
 * Country Macro Snapshot ViewModel — the INDEPENDENT-CARDS shape over a DYNAMIC KEY.
 *
 * Three independent [ScreenDataStream]s (GDP, Inflation, Unemployment), each EXPOSED as-is, so one
 * failing indicator never takes the other two down and each card retries on its own. The only
 * ViewModel state is the selected country ([MacroLocalState]); every stream is a
 * [switchScreenStream] over it, so [MacroAction.ChangeCountry] re-keys all three at once — the
 * previous country's inner streams are dropped and cannot bleed into the post-switch UI — and
 * `retry()` always reaches the inner stream that is live now. The screen collects the three states
 * and assembles [MacroUiState] for its stateless body; the ViewModel never copies a stream's state.
 *
 * @param initialCountryCode ISO 3166-1 alpha-2 — typically `"US"` from the
 *   navigation default; users override via the country picker.
 * @param repository Source of the World Bank-backed [ScreenDataStream]s.
 */
class CountryMacroViewModel(
    initialCountryCode: String,
    private val repository: MacroIndicatorsRepository,
) : BaseViewModel<MacroLocalState, Nothing, MacroAction>(
    MacroLocalState(countryCode = initialCountryCode),
) {

    private val countryCode: Flow<String> = stateFlow.map { it.countryCode }

    private fun indicator(kind: IndicatorKind): ScreenDataStream<MacroIndicator> =
        countryCode.switchScreenStream { code ->
            repository.macroIndicatorStream(
                key = MacroIndicatorKey(countryCode = code, indicator = kind),
                scope = viewModelScope,
            )
        }

    /** GDP card — its own stream, so one slow indicator does not hold the other two. */
    val gdp: ScreenDataStream<MacroIndicator> = indicator(IndicatorKind.GDP)

    /** CPI inflation card. */
    val inflation: ScreenDataStream<MacroIndicator> = indicator(IndicatorKind.INFLATION_CPI)

    /** Unemployment card. */
    val unemployment: ScreenDataStream<MacroIndicator> = indicator(IndicatorKind.UNEMPLOYMENT)

    /** The three cards in [TRACKED_INDICATORS] order — what RefreshAll fans out to. */
    val cards: List<ScreenDataStream<MacroIndicator>> = listOf(gdp, inflation, unemployment)

    override fun handleAction(action: MacroAction) {
        when (action) {
            MacroAction.RefreshAll -> cards.forEach { it.refresh() }
            MacroAction.RetryGdp -> gdp.retry()
            MacroAction.RetryInflation -> inflation.retry()
            MacroAction.RetryUnemployment -> unemployment.retry()
            is MacroAction.ChangeCountry -> {
                if (action.code == state.countryCode) return
                // Re-keys every indicator stream through switchScreenStream — nothing to cancel by hand.
                updateState { copy(countryCode = action.code) }
            }
        }
    }

    /** Which indicators the dashboard tracks. */
    companion object {
        /** Indicators rendered on the Country Macro Snapshot dashboard. */
        val TRACKED_INDICATORS: List<IndicatorKind> = listOf(
            IndicatorKind.GDP,
            IndicatorKind.INFLATION_CPI,
            IndicatorKind.UNEMPLOYMENT,
        )
    }
}

/** The ViewModel's own state: only the selection. The indicator data lives on the exposed streams. */
data class MacroLocalState(
    /** Which country the three cards describe. Changing it re-keys all three streams together. */
    val countryCode: String,
)

/**
 * The SCREEN's model for the country-macro dashboard — assembled by the stateful screen from the
 * ViewModel's three streams (collected with `ScreenState.Loading` as the initial) plus the selected
 * country, and handed to the stateless body / previews / UI tests.
 *
 * Each indicator is its own [ScreenState] so the screen can render three
 * cards in three independent states (e.g., GDP showing content while
 * inflation is still loading). The aggregate freshness lets the screen
 * surface a single overall STALE badge in the TopAppBar without callers
 * having to manually fold the three.
 */
data class MacroUiState(
    /**
     * Which country the three cards describe. Changing it re-keys all three stores, so every cell returns to Loading
     * together.
     */
    val countryCode: String,
    /** GDP cell — its own state, so one slow indicator does not hold the other two. */
    val gdp: ScreenState<MacroIndicator> = ScreenState.Loading,
    /** CPI inflation cell. */
    val inflation: ScreenState<MacroIndicator> = ScreenState.Loading,
    /** Unemployment cell. Its own state, so the card can show a failure while GDP and inflation render content. */
    val unemployment: ScreenState<MacroIndicator> = ScreenState.Loading,
) {
    /**
     * Worst-case freshness band across the three indicator cells.
     *
     * VeryStale > Stale > Fresh > Initial — cells not in Content (Loading / Error /
     * Empty / NoNetwork) do not contribute. The screen's freshness badge is only
     * meaningful once at least one indicator has surfaced data.
     */
    val overallBand: FreshnessBand
        get() {
            val bands = listOfNotNull(
                (gdp as? ScreenState.Content<*>)?.freshnessSignal?.band,
                (inflation as? ScreenState.Content<*>)?.freshnessSignal?.band,
                (unemployment as? ScreenState.Content<*>)?.freshnessSignal?.band,
            )
            if (bands.isEmpty()) return FreshnessBand.Fresh
            return when {
                bands.any { it == FreshnessBand.VeryStale } -> FreshnessBand.VeryStale
                bands.any { it == FreshnessBand.Stale } -> FreshnessBand.Stale
                bands.any { it == FreshnessBand.Initial } -> FreshnessBand.Initial
                else -> FreshnessBand.Fresh
            }
        }
}

/** User intents the country-macro dashboard accepts. */
sealed interface MacroAction {
    /** Refresh all 3 indicator streams in parallel (pull-to-refresh UX). */
    data object RefreshAll : MacroAction

    /** Retry only the GDP card after an Error / NoNetwork state. */
    data object RetryGdp : MacroAction

    /** Retry only the Inflation card. */
    data object RetryInflation : MacroAction

    /** Retry only the Unemployment card. */
    data object RetryUnemployment : MacroAction

    /**
     * Switch the dashboard to a new country — re-keys all 3 streams.
     *
     * @property code the country code to switch to.
     */
    data class ChangeCountry(val code: String) : MacroAction
}
