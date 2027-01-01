/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.database.debts.converter

import androidx.room3.ColumnTypeConverter
import kpt.core.base.database.annotation.DbConverters
import kpt.core.model.debts.DebtKind

/**
 * Room 3 [ColumnTypeConverter]s for the debts tables (F4). [DebtKind] persists as its enum `name`
 * (TEXT). Adding an enum entry is forward-compatible; a rename needs a data migration.
 *
 * Registered on `kpt.core.database.AppDatabase` via `@ColumnTypeConverters`.
 */
@DbConverters
class DebtTypeConverters {
    /** Stores a [DebtKind] as its enum name. */
    @ColumnTypeConverter
    fun fromDebtKind(value: DebtKind): String = value.name

    /** Reads a [DebtKind] back. Throws on an unknown name — a rename needs a migration. */
    @ColumnTypeConverter
    fun toDebtKind(value: String): DebtKind = DebtKind.valueOf(value)
}
