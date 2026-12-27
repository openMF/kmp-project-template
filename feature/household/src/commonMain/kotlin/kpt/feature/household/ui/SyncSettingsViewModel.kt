/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.household.ui

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import kpt.core.base.store.screen.ScreenDataStream
import kpt.core.base.ui.viewmodel.BaseViewModel
import kpt.core.data.household.HouseholdRepository
import kpt.core.model.household.HouseholdHome
import kpt.core.model.household.SharedExpenseConflict

/**
 * ViewModel for `SyncSettingsScreen` (F8) — the one cloud-sync surface. [home] carries the sync status
 * + the cloud-sync flag; [conflicts] is the unresolved-conflict list. Toggling sync, syncing now and
 * resolving conflicts delegate to the repository. `S = Unit`.
 */
class SyncSettingsViewModel(
    private val householdRepository: HouseholdRepository,
) : BaseViewModel<Unit, Nothing, Nothing>(Unit) {

    /** The household home read-model (sync status + the cloud-sync flag live here). */
    val home: ScreenDataStream<HouseholdHome> = householdRepository.home(viewModelScope)

    /** The current unresolved conflicts. */
    val conflicts: ScreenDataStream<List<SharedExpenseConflict>> =
        householdRepository.conflicts(viewModelScope)

    /** Turn cloud sync on or off. */
    fun setCloudSync(enabled: Boolean) {
        viewModelScope.launch { householdRepository.setCloudSync(enabled) }
    }

    /** Mirror every pending expense now. */
    fun syncNow() {
        viewModelScope.launch { householdRepository.syncNow() }
    }

    /** Resolve one conflict: keep mine, or adopt theirs. */
    fun resolveConflict(expenseId: String, keepMine: Boolean) {
        viewModelScope.launch { householdRepository.resolveConflict(expenseId, keepMine) }
    }

    override fun handleAction(action: Nothing) = Unit
}
