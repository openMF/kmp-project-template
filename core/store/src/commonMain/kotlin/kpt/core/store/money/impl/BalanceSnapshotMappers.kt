/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.store.money.impl

import kpt.core.database.money.entity.BalanceSnapshotEntity
import kpt.core.model.money.BalanceSnapshot

/**
 * Entity ⇄ domain mappers for balance snapshots — the account's balance history.
 * `AccountRepositoryImpl` maps the DAO rows to the domain [BalanceSnapshot] for the detail
 * trend + the net-worth series, and maps a new recording to its entity on the write path.
 */
fun BalanceSnapshotEntity.toDomain(): BalanceSnapshot = BalanceSnapshot(
    id = id,
    accountId = accountId,
    amount = amount,
    recordedAtMs = recordedAtMs,
)

/** @see toDomain — the persistable inverse used when recording a new balance. */
fun BalanceSnapshot.toEntity(): BalanceSnapshotEntity = BalanceSnapshotEntity(
    id = id,
    accountId = accountId,
    amount = amount,
    recordedAtMs = recordedAtMs,
)
