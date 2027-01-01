/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.investments.ui

import kpt.core.model.investments.Holding
import kpt.core.model.investments.Quote
import kpt.core.model.investments.WatchSymbol

private const val BASE_MS = 1_759_276_800_000L

/** A sample holding with deterministic timestamps. */
internal fun sampleHolding(
    id: String = "h-btc",
    symbol: String = "bitcoin",
    name: String = "Bitcoin",
    quantity: Double = 0.5,
    costBasisPerUnit: Double = 40_000.0,
    createdAtMs: Long = BASE_MS,
): Holding = Holding(
    id = id,
    symbol = symbol,
    name = name,
    quantity = quantity,
    costBasisPerUnit = costBasisPerUnit,
    purchaseDateMs = createdAtMs,
    createdAtMs = createdAtMs,
    updatedAtMs = createdAtMs,
)

/** A sample quote. */
internal fun sampleQuote(
    symbol: String = "bitcoin",
    price: Double = 50_000.0,
    dayChangePercent: Double = 2.5,
    asOfMs: Long = BASE_MS,
): Quote = Quote(symbol = symbol, price = price, dayChangePercent = dayChangePercent, asOfMs = asOfMs)

/** A sample watchlist symbol. */
internal fun sampleWatch(
    id: String = "w-eth",
    symbol: String = "ethereum",
    name: String = "Ethereum",
    createdAtMs: Long = BASE_MS,
): WatchSymbol = WatchSymbol(id = id, symbol = symbol, name = name, createdAtMs = createdAtMs)
