/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.database.money.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey
import kpt.core.base.database.annotation.DbEntity
import kpt.core.model.money.AccountKind

/**
 * Persistent row for a manual financial account.
 *
 * Mirrors [kpt.core.model.money.Account]; mapping lives in `core/store/money/`. Stored
 * locally only — no remote sync. The [AccountKind] enum column is handled by
 * [kpt.core.database.money.converter.MoneyTypeConverters] (TEXT). The `isLiability` flag
 * is NOT stored — it is derived from [kind] on the domain model, so there is one source
 * of truth and the net-worth query reasons about [kind] directly.
 */
@DbEntity
@Entity(tableName = "money_accounts")
data class AccountEntity(
    /** Client-generated UUID. Primary key. */
    @PrimaryKey
    val id: String,
    /** User-facing label, e.g. "Checking Account". */
    val name: String,
    /** Account category — drives icons, grouping and the liability rule. */
    val kind: AccountKind,
    /** ISO-4217 currency code, e.g. "USD". */
    val currencyCode: String,
    /** Latest recorded balance; equals the most recent snapshot amount. */
    val currentBalance: Double,
    /** Epoch millis when the account was added. */
    val createdAtMs: Long,
    /** Epoch millis of the most recent edit. */
    val updatedAtMs: Long,
)
