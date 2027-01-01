/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
@file:OptIn(ExperimentalTime::class)

package kpt.core.model.ledger

import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

/**
 * The ISO `YYYY-MM` month bucket of an epoch-millis instant, in the device's current time zone.
 *
 * F2 scopes every transaction and budget query to this bucket (an indexed TEXT column), so the list,
 * the month income/expense sums and the per-category spend group-by are plain `WHERE yearMonth = …`
 * reads. Computed once at write time for a transaction; derived from "now" for the current month.
 */
fun yearMonthOf(epochMs: Long): String {
    val dateTime = Instant.fromEpochMilliseconds(epochMs).toLocalDateTime(TimeZone.currentSystemDefault())
    val month = dateTime.month.ordinal.plus(1).toString().padStart(2, '0')
    return "${dateTime.year}-$month"
}

/** The current `YYYY-MM` in the device's time zone — the month the F2 screens default to. */
fun currentYearMonth(): String = yearMonthOf(Clock.System.now().toEpochMilliseconds())
