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

/**
 * Read-side ViewModel for `HouseholdHomeScreen` (F8). [home] is the composed read-model the screen
 * renders (household + members + balances + activity + sync status); a null household is the Empty
 * (Create) state. `S = Unit`.
 */
class HouseholdHomeViewModel(
    private val householdRepository: HouseholdRepository,
) : BaseViewModel<Unit, Nothing, Nothing>(Unit) {

    /** The household home read-model stream. */
    val home: ScreenDataStream<HouseholdHome> = householdRepository.home(viewModelScope)

    /** Create the local household (empty-state action). */
    fun createHousehold(name: String) {
        viewModelScope.launch { householdRepository.createHousehold(name) }
    }

    override fun handleAction(action: Nothing) = Unit
}
