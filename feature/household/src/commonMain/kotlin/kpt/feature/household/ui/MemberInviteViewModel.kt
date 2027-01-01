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
 * ViewModel for `MemberInviteScreen` (F8). [home] carries the invite code + the member list; [addMember]
 * simulates a member joining (single-device demo — there is no real multi-device channel). `S = Unit`.
 */
class MemberInviteViewModel(
    private val householdRepository: HouseholdRepository,
) : BaseViewModel<Unit, Nothing, Nothing>(Unit) {

    /** The household home read-model (invite code + members live here). */
    val home: ScreenDataStream<HouseholdHome> = householdRepository.home(viewModelScope)

    /** Add a member to the current household (demo "they joined"). */
    fun addMember(name: String) {
        viewModelScope.launch { householdRepository.addMember(name) }
    }

    override fun handleAction(action: Nothing) = Unit
}
