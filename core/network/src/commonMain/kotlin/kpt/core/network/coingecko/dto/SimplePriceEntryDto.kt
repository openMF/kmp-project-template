/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.network.coingecko.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * One coin's entry in CoinGecko's `/simple/price` response. The response is a map keyed by coin id,
 * each value this object: `{"bitcoin": {"usd": 123.0, "usd_24h_change": 1.5}}`. Used by the F6
 * Investments price feed. A newly listed coin may omit `usd_24h_change`, so it is nullable.
 *
 * @property usd Price in USD.
 * @property usd24hChange Signed 24h change as a percentage, or null when unavailable.
 */
@Serializable
data class SimplePriceEntryDto(
    @SerialName("usd") val usd: Double? = null,
    @SerialName("usd_24h_change") val usd24hChange: Double? = null,
)
