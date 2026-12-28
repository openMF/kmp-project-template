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

package kpt.feature.security.ui

import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.math.roundToLong
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

private val MONTH_ABBREV = listOf(
    "Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec",
)

/** "Mon D, Year" label for an instant, e.g. "Dec 27, 2026". */
internal fun formatDate(epochMs: Long): String {
    val dt = Instant.fromEpochMilliseconds(epochMs).toLocalDateTime(TimeZone.currentSystemDefault())
    val month = MONTH_ABBREV.getOrElse(dt.month.ordinal.plus(1) - 1) { dt.month.ordinal.plus(1).toString() }
    return "$month ${dt.day}, ${dt.year}"
}

private const val KB = 1024L
private const val MB = KB * 1024L

/** Human byte size — "820 B" / "4.1 KB" / "2.3 MB". */
internal fun formatSize(bytes: Long): String = when {
    bytes < KB -> "$bytes B"
    bytes < MB -> "${oneDecimal(bytes.toDouble() / KB)} KB"
    else -> "${oneDecimal(bytes.toDouble() / MB)} MB"
}

private fun oneDecimal(value: Double): String {
    val scaled = (value * 10.0).roundToLong()
    val whole = scaled / 10L
    val tenth = scaled % 10L
    return if (tenth == 0L) "$whole" else "$whole.$tenth"
}
