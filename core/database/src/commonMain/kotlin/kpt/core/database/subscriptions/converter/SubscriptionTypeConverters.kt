/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.database.subscriptions.converter

import androidx.room3.ColumnTypeConverter
import kpt.core.base.database.annotation.DbConverters
import kpt.core.model.subscriptions.Cadence
import kpt.core.model.subscriptions.SubscriptionKind

/**
 * Room 3 [ColumnTypeConverter]s for the subscriptions tables (F5). [SubscriptionKind] and [Cadence]
 * each persist as their enum `name` (TEXT). Adding an enum entry is forward-compatible; a rename
 * needs a data migration.
 *
 * Registered on `kpt.core.database.AppDatabase` via `@ColumnTypeConverters`.
 */
@DbConverters
class SubscriptionTypeConverters {
    /** Stores a [SubscriptionKind] as its enum name. */
    @ColumnTypeConverter
    fun fromSubscriptionKind(value: SubscriptionKind): String = value.name

    /** Reads a [SubscriptionKind] back. Throws on an unknown name — a rename needs a migration. */
    @ColumnTypeConverter
    fun toSubscriptionKind(value: String): SubscriptionKind = SubscriptionKind.valueOf(value)

    /** Stores a [Cadence] as its enum name. */
    @ColumnTypeConverter
    fun fromCadence(value: Cadence): String = value.name

    /** Reads a [Cadence] back. Throws on an unknown name — a rename needs a migration. */
    @ColumnTypeConverter
    fun toCadence(value: String): Cadence = Cadence.valueOf(value)
}
