/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.database.debts.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey
import kpt.core.base.database.annotation.DbEntity
import kpt.core.model.debts.DebtKind

/**
 * Persistent row for a debt (F4). Stored locally only. Mirrors [kpt.core.model.debts.Debt]; mapping
 * lives in `core/store/debts/`. `kind` uses the [kpt.core.database.debts.converter.DebtTypeConverters].
 * Payoff progress is derived from `originalBalance` vs `balance` — the payment history is separate.
 */
@DbEntity
@Entity(tableName = "money_debts")
data class DebtEntity(
    /** Client-generated UUID. Primary key. */
    @PrimaryKey
    val id: String,
    /** User-facing debt name. */
    val name: String,
    /** Loan or credit card. */
    val kind: DebtKind,
    /** Starting principal when added. */
    val originalBalance: Double,
    /** Current amount still owed. */
    val balance: Double,
    /** Annual percentage rate, as a percent (e.g. 6.5). */
    val apr: Double,
    /** Minimum monthly payment; drives the payoff projection. */
    val minimumPayment: Double,
    /** Optional due day-of-month (1–31), or null. */
    val dueDayOfMonth: Int?,
    /** Epoch millis when the debt was added. */
    val createdAtMs: Long,
    /** Epoch millis of the most recent edit. */
    val updatedAtMs: Long,
)
