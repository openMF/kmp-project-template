/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.model.money

import kotlinx.serialization.Serializable

/**
 * One recorded balance for an [Account] at a point in time — purely local.
 *
 * Snapshots are append-only history: recording a new balance inserts a row and updates
 * [Account.currentBalance]. The sequence of snapshots across all accounts is what the
 * net-worth sparkline (and a single account's trend) is drawn from.
 *
 * @property id Stable identifier (client-generated UUID). Primary key.
 * @property accountId The owning [Account.id].
 * @property amount The account balance recorded at [recordedAtMs].
 * @property recordedAtMs Epoch millis when this balance was recorded.
 */
@Serializable
data class BalanceSnapshot(
    val id: String,
    val accountId: String,
    val amount: Double,
    val recordedAtMs: Long,
)
