/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.database.household.converter

import androidx.room3.ColumnTypeConverter
import kpt.core.base.database.annotation.DbConverters
import kpt.core.model.household.MemberRole
import kpt.core.model.household.SplitKind
import kpt.core.model.household.SyncState

/**
 * Room 3 [ColumnTypeConverter]s for the household tables (F8). [MemberRole], [SplitKind] and
 * [SyncState] each persist as their enum `name` (TEXT). Adding an entry is forward-compatible; a
 * rename needs a data migration. Registered on `kpt.core.database.AppDatabase` via `@ColumnTypeConverters`.
 */
@DbConverters
class HouseholdTypeConverters {
    /** Stores a [MemberRole] as its enum name. */
    @ColumnTypeConverter
    fun fromMemberRole(value: MemberRole): String = value.name

    /** Reads a [MemberRole] back. Throws on an unknown name — a rename needs a migration. */
    @ColumnTypeConverter
    fun toMemberRole(value: String): MemberRole = MemberRole.valueOf(value)

    /** Stores a [SplitKind] as its enum name. */
    @ColumnTypeConverter
    fun fromSplitKind(value: SplitKind): String = value.name

    /** Reads a [SplitKind] back. Throws on an unknown name — a rename needs a migration. */
    @ColumnTypeConverter
    fun toSplitKind(value: String): SplitKind = SplitKind.valueOf(value)

    /** Stores a [SyncState] as its enum name. */
    @ColumnTypeConverter
    fun fromSyncState(value: SyncState): String = value.name

    /** Reads a [SyncState] back. Throws on an unknown name — a rename needs a migration. */
    @ColumnTypeConverter
    fun toSyncState(value: String): SyncState = SyncState.valueOf(value)
}
