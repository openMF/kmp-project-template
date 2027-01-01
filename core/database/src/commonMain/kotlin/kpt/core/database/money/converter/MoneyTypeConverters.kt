/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.database.money.converter

import androidx.room3.ColumnTypeConverter
import kpt.core.base.database.annotation.DbConverters
import kpt.core.model.money.AccountKind

/**
 * Room 3 [ColumnTypeConverter] collection for the money-domain tables (`money_accounts`,
 * `money_balance_snapshots`).
 *
 * [AccountKind] persists as its `name` (TEXT) — the same literal the net-worth `CASE`
 * query in `AccountDao` matches on (`'LOAN'`). Adding a new enum entry is forward-compatible;
 * removing or renaming one requires a data migration (and the net-worth query's literal).
 * `BalanceSnapshotEntity` is all primitives, so it needs no converter.
 *
 * Registered on `kpt.core.database.AppDatabase` via `@ColumnTypeConverters`.
 */
@DbConverters
class MoneyTypeConverters {

    /** Stores an [AccountKind] as its enum name. */
    @ColumnTypeConverter
    fun fromAccountKind(value: AccountKind): String = value.name

    /**
     * Reads an [AccountKind] back. Throws on an unknown name — a renamed constant needs a migration,
     * not a silent fallback.
     */
    @ColumnTypeConverter
    fun toAccountKind(value: String): AccountKind = AccountKind.valueOf(value)
}
