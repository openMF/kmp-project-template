/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.store.investments.impl

import kpt.core.database.investments.entity.HoldingEntity
import kpt.core.database.investments.entity.QuoteEntity
import kpt.core.database.investments.entity.WatchSymbolEntity
import kpt.core.model.investments.Holding
import kpt.core.model.investments.Quote
import kpt.core.model.investments.WatchSymbol

/** Entity → domain for a holding. */
fun HoldingEntity.toDomain(): Holding = Holding(
    id = id,
    symbol = symbol,
    name = name,
    quantity = quantity,
    costBasisPerUnit = costBasisPerUnit,
    purchaseDateMs = purchaseDateMs,
    createdAtMs = createdAtMs,
    updatedAtMs = updatedAtMs,
)

/** Domain → entity for a holding. */
fun Holding.toEntity(): HoldingEntity = HoldingEntity(
    id = id,
    symbol = symbol,
    name = name,
    quantity = quantity,
    costBasisPerUnit = costBasisPerUnit,
    purchaseDateMs = purchaseDateMs,
    createdAtMs = createdAtMs,
    updatedAtMs = updatedAtMs,
)

/** Entity → domain for a watched symbol. */
fun WatchSymbolEntity.toDomain(): WatchSymbol = WatchSymbol(
    id = id,
    symbol = symbol,
    name = name,
    createdAtMs = createdAtMs,
)

/** Domain → entity for a watched symbol. */
fun WatchSymbol.toEntity(): WatchSymbolEntity = WatchSymbolEntity(
    id = id,
    symbol = symbol,
    name = name,
    createdAtMs = createdAtMs,
)

/** Entity → domain for a cached quote. */
fun QuoteEntity.toDomain(): Quote = Quote(
    symbol = symbol,
    price = price,
    dayChangePercent = dayChangePercent,
    asOfMs = asOfMs,
)

/** Domain → entity for a cached quote. */
fun Quote.toEntity(): QuoteEntity = QuoteEntity(
    symbol = symbol,
    price = price,
    dayChangePercent = dayChangePercent,
    asOfMs = asOfMs,
)
