/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.model.investments

import kotlinx.serialization.Serializable

/**
 * A holding in the user's portfolio (F6 Money Toolkit). Local; the live price comes from the
 * networked [Quote] feed. [symbol] is the price-feed id (CoinGecko coin id, e.g. "bitcoin").
 *
 * @property id Stable identifier (client-generated UUID). Primary key.
 * @property symbol Price-feed id used to look up the live [Quote].
 * @property name User-facing display name, e.g. "Bitcoin".
 * @property quantity Units held (> 0).
 * @property costBasisPerUnit What one unit cost when bought (≥ 0), for gain/loss.
 * @property purchaseDateMs Epoch millis of the purchase.
 * @property createdAtMs Epoch millis when the holding was added.
 * @property updatedAtMs Epoch millis of the most recent edit.
 */
@Serializable
data class Holding(
    val id: String,
    val symbol: String,
    val name: String,
    val quantity: Double,
    val costBasisPerUnit: Double,
    val purchaseDateMs: Long,
    val createdAtMs: Long,
    val updatedAtMs: Long,
)

/**
 * A symbol on the watchlist — tracked for its price, with no position. Local.
 *
 * @property id Stable identifier (client-generated UUID). Primary key.
 * @property symbol Price-feed id.
 * @property name Display name.
 * @property createdAtMs Epoch millis when added.
 */
@Serializable
data class WatchSymbol(
    val id: String,
    val symbol: String,
    val name: String,
    val createdAtMs: Long,
)

/**
 * A live (or last-cached) price for one [symbol], from the networked feed.
 *
 * @property symbol Price-feed id this quote is for.
 * @property price Current price in the app currency.
 * @property dayChangePercent Signed 24h change as a percentage.
 * @property asOfMs Epoch millis the quote was fetched (drives the staleness note).
 */
@Serializable
data class Quote(
    val symbol: String,
    val price: Double,
    val dayChangePercent: Double,
    val asOfMs: Long,
)

/**
 * Computed value of one holding against its [quote] — the list/detail read model. Not persisted.
 * A null [quote] (price not yet fetched / offline with no cache) yields a zero market value and a
 * zero gain, so the row renders truthfully as "—" rather than a false loss.
 *
 * @property holding The holding.
 * @property quote The latest quote for its symbol, or null.
 */
@Serializable
data class PositionValue(
    val holding: Holding,
    val quote: Quote?,
) {
    /** Live market value = quantity × price (0 when there is no quote). */
    val marketValue: Double get() = quote?.let { holding.quantity * it.price } ?: 0.0

    /** What the position cost = quantity × cost basis per unit. */
    val costBasis: Double get() = holding.quantity * holding.costBasisPerUnit

    /** Gain or loss = market value − cost basis (0 without a quote). */
    val gainLoss: Double get() = if (quote == null) 0.0 else marketValue - costBasis

    /** Gain/loss as a fraction of cost basis, in decimal (0 when cost basis is 0 or no quote). */
    val gainLossPercent: Double get() = if (quote == null || costBasis <= 0.0) 0.0 else gainLoss / costBasis

    /** True once there is a live/cached quote to value the position. */
    val hasQuote: Boolean get() = quote != null
}

/**
 * Portfolio roll-up across every [PositionValue] — the list hero. Pure projection.
 *
 * @property totalValue Sum of market values.
 * @property totalCost Sum of cost bases.
 * @property totalGainLoss [totalValue] − [totalCost].
 * @property totalGainLossPercent [totalGainLoss] / [totalCost] (0 when cost is 0).
 * @property todayChange Sum of each position's value × its quote day-change fraction.
 */
@Serializable
data class PortfolioSummary(
    val totalValue: Double,
    val totalCost: Double,
    val totalGainLoss: Double,
    val totalGainLossPercent: Double,
    val todayChange: Double,
)

/** Build a [PositionValue] from a holding and the latest quote for its symbol. Pure. */
fun positionValueOf(holding: Holding, quote: Quote?): PositionValue = PositionValue(holding, quote)

/** Fold a list of positions into a [PortfolioSummary]. Pure, stable. */
fun portfolioSummaryOf(positions: List<PositionValue>): PortfolioSummary {
    val totalValue = positions.sumOf { it.marketValue }
    val totalCost = positions.sumOf { it.costBasis }
    val totalGainLoss = totalValue - totalCost
    val todayChange = positions.sumOf { pos ->
        val q = pos.quote ?: return@sumOf 0.0
        // value moved today = today's fraction × the value it moved from (value / (1 + fraction)).
        val fraction = q.dayChangePercent / 100.0
        if (fraction <= -1.0) 0.0 else pos.marketValue - pos.marketValue / (1 + fraction)
    }
    return PortfolioSummary(
        totalValue = totalValue,
        totalCost = totalCost,
        totalGainLoss = totalGainLoss,
        totalGainLossPercent = if (totalCost <= 0.0) 0.0 else totalGainLoss / totalCost,
        todayChange = todayChange,
    )
}
