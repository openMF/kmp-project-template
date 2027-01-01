/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.goals.ui

import kpt.core.model.goals.Goal
import kpt.core.model.goals.GoalContribution

/** Fixed base instant for deterministic fixtures (2026-10-01T00:00:00Z-ish). */
private const val BASE_MS = 1_759_276_800_000L

/** A sample goal with a stable created-at so progress math is deterministic. */
internal fun sampleGoal(
    id: String = "goal-emergency",
    name: String = "Emergency Fund",
    targetAmount: Double = 10_000.0,
    targetDateMs: Long? = null,
    createdAtMs: Long = BASE_MS,
): Goal = Goal(
    id = id,
    name = name,
    targetAmount = targetAmount,
    targetDateMs = targetDateMs,
    createdAtMs = createdAtMs,
    updatedAtMs = createdAtMs,
)

/** A sample contribution toward [goalId]. */
internal fun sampleContribution(
    id: String = "gc-01",
    goalId: String = "goal-emergency",
    amount: Double = 2_000.0,
    accountId: String? = null,
    contributedAtMs: Long = BASE_MS,
): GoalContribution = GoalContribution(
    id = id,
    goalId = goalId,
    amount = amount,
    accountId = accountId,
    contributedAtMs = contributedAtMs,
)
