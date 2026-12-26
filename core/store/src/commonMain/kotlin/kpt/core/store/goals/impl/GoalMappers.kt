/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.store.goals.impl

import kpt.core.database.goals.entity.GoalContributionEntity
import kpt.core.database.goals.entity.GoalEntity
import kpt.core.model.goals.Goal
import kpt.core.model.goals.GoalContribution

/** Entity → domain for a goal. */
fun GoalEntity.toDomain(): Goal = Goal(
    id = id,
    name = name,
    targetAmount = targetAmount,
    targetDateMs = targetDateMs,
    createdAtMs = createdAtMs,
    updatedAtMs = updatedAtMs,
)

/** Domain → entity for a goal. */
fun Goal.toEntity(): GoalEntity = GoalEntity(
    id = id,
    name = name,
    targetAmount = targetAmount,
    targetDateMs = targetDateMs,
    createdAtMs = createdAtMs,
    updatedAtMs = updatedAtMs,
)

/** Entity → domain for a contribution. */
fun GoalContributionEntity.toDomain(): GoalContribution = GoalContribution(
    id = id,
    goalId = goalId,
    amount = amount,
    accountId = accountId,
    contributedAtMs = contributedAtMs,
)

/** Domain → entity for a contribution. */
fun GoalContribution.toEntity(): GoalContributionEntity = GoalContributionEntity(
    id = id,
    goalId = goalId,
    amount = amount,
    accountId = accountId,
    contributedAtMs = contributedAtMs,
)
