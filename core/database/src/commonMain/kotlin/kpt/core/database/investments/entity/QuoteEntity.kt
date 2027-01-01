/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.database.investments.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey
import kpt.core.base.database.annotation.DbEntity

/**
 * Cached quote for one symbol (F6) — the source-of-truth for the NETWORK_WITH_CACHE price feed, so
 * the portfolio shows last-known prices offline. Keyed by [symbol]. Mirrors
 * [kpt.core.model.investments.Quote].
 */
@DbEntity
@Entity(tableName = "money_quotes")
data class QuoteEntity(
    /** Price-feed id (CoinGecko coin id). Primary key. */
    @PrimaryKey
    val symbol: String,
    /** Last-fetched price in the app currency. */
    val price: Double,
    /** Signed 24h change as a percentage. */
    val dayChangePercent: Double,
    /** Epoch millis the quote was fetched (staleness note). */
    val asOfMs: Long,
)
