/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.data.household

import kpt.core.base.data.annotation.DataProvider
import kpt.core.store.household.impl.HouseholdSyncRemote

/**
 * The household cloud-sync demo remote (F8), provided as a singleton so its in-memory "server" state
 * survives for the session — a replayed write must reach the same remote, not a fresh one. The
 * `HouseholdRepository` injects it to mirror shared-expense writes + reconcile conflicts.
 */
@DataProvider
fun provideHouseholdSyncRemote(): HouseholdSyncRemote = HouseholdSyncRemote()
