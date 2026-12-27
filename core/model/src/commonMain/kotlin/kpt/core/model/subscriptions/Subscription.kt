/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.model.subscriptions

import kotlinx.serialization.Serializable

/** Whether a recurring item is a bill or a subscription — drives the card chip + grouping (F5). */
@Serializable
enum class SubscriptionKind {
    /** A recurring bill (utilities, rent, insurance). */
    BILL,

    /** A recurring subscription (streaming, SaaS, membership). */
    SUBSCRIPTION,
}

/** How often a recurring item charges — drives the monthly-cost roll-up + next-due advance (F5). */
@Serializable
enum class Cadence {
    /** Charges every week. */
    WEEKLY,

    /** Charges every month. */
    MONTHLY,

    /** Charges every year. */
    YEARLY,
}

/** Where an item sits relative to now — the list groups by this (F5). */
@Serializable
enum class DueBucket {
    /** Next-due date is in the past. */
    OVERDUE,

    /** Next-due date is within the next [DUE_SOON_WINDOW_MS] (7 days). */
    DUE_SOON,

    /** Next-due date is further out. */
    UPCOMING,
}

/**
 * A recurring bill or subscription the user tracks (F5 Money Toolkit). Purely local, no remote sync.
 *
 * The monthly-cost roll-up normalizes [amount] by [cadence] (weekly ≈ ×4.33, yearly ÷12); marking an
 * item paid advances [nextDueMs] by its cadence and records a [SubscriptionPayment].
 *
 * @property id Stable identifier (client-generated UUID). Primary key.
 * @property name User-facing name, e.g. "Netflix" or "Electricity".
 * @property kind Bill or subscription.
 * @property amount The per-cycle charge (> 0).
 * @property cadence How often it charges.
 * @property nextDueMs Epoch millis of the next due date.
 * @property category Optional free-text category (e.g. "Streaming", "Utilities"), or null.
 * @property createdAtMs Epoch millis when the item was added.
 * @property updatedAtMs Epoch millis of the most recent edit.
 */
@Serializable
data class Subscription(
    val id: String,
    val name: String,
    val kind: SubscriptionKind,
    val amount: Double,
    val cadence: Cadence,
    val nextDueMs: Long,
    val category: String?,
    val createdAtMs: Long,
    val updatedAtMs: Long,
)

/**
 * One payment toward a [Subscription]. Purely local; append-only history.
 *
 * @property id Stable identifier (client-generated UUID). Primary key.
 * @property subscriptionId The item this pays (FK to [Subscription.id]).
 * @property amount The paid amount (> 0).
 * @property accountId Optional F1 account the money came from (the cross-feature seam), or null.
 * @property paidAtMs Epoch millis of the payment.
 */
@Serializable
data class SubscriptionPayment(
    val id: String,
    val subscriptionId: String,
    val amount: Double,
    val accountId: String?,
    val paidAtMs: Long,
)

/** Average lengths used by the pure calculators. */
private const val AVG_MONTH_MS = 2_629_746_000L // 30.44 days
private const val WEEK_MS = 604_800_000L // 7 days
private const val YEAR_MS = 31_556_952_000L // 365.24 days

/** Weeks per month (≈ 52.14 / 12) used to normalize a weekly charge to a monthly figure. */
private const val WEEKS_PER_MONTH = 4.3452381

/** Window (7 days) within which an item counts as DUE_SOON rather than UPCOMING. */
const val DUE_SOON_WINDOW_MS: Long = 7 * 24 * 60 * 60 * 1000L

/** The [Subscription.amount] normalized to a per-month cost (weekly ×4.35, yearly ÷12). */
fun Subscription.monthlyCost(): Double = when (cadence) {
    Cadence.WEEKLY -> amount * WEEKS_PER_MONTH
    Cadence.MONTHLY -> amount
    Cadence.YEARLY -> amount / 12.0
}

/** Sum of every item's normalized [monthlyCost] — the list hero roll-up. Pure. */
fun totalMonthlyCostOf(items: List<Subscription>): Double = items.sumOf { it.monthlyCost() }

/** Which [DueBucket] an item falls in, given [nowMs]. Pure. */
fun dueBucketOf(nextDueMs: Long, nowMs: Long): DueBucket = when {
    nextDueMs < nowMs -> DueBucket.OVERDUE
    nextDueMs - nowMs <= DUE_SOON_WINDOW_MS -> DueBucket.DUE_SOON
    else -> DueBucket.UPCOMING
}

/** The next due instant after a payment — advances [nextDueMs] by one [cadence] period. Pure. */
fun advanceDue(nextDueMs: Long, cadence: Cadence): Long = nextDueMs + when (cadence) {
    Cadence.WEEKLY -> WEEK_MS
    Cadence.MONTHLY -> AVG_MONTH_MS
    Cadence.YEARLY -> YEAR_MS
}

/**
 * Group items into the three due buckets, each inner list ordered by soonest-due first. Pure, stable.
 * Buckets with no items are still present (empty) so the screen can decide whether to render a header.
 */
fun bucketByDue(items: List<Subscription>, nowMs: Long): Map<DueBucket, List<Subscription>> {
    val sorted = items.sortedBy { it.nextDueMs }
    return DueBucket.entries.associateWith { bucket ->
        sorted.filter { dueBucketOf(it.nextDueMs, nowMs) == bucket }
    }
}
