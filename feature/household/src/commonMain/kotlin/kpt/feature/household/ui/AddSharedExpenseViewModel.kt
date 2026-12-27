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

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kpt.core.base.store.screen.ScreenState
import kpt.core.base.store.submit.SubmitHandler
import kpt.core.base.store.submit.submitHandler
import kpt.core.base.ui.viewmodel.BaseViewModel
import kpt.core.data.household.HouseholdRepository
import kpt.core.model.household.HouseholdHome
import kpt.core.model.household.HouseholdMember
import kpt.core.model.household.SplitKind

/**
 * ViewModel for `AddSharedExpenseScreen` (INPUT/FORM, F8). Logs a shared expense via the repository's
 * MutableStore write; when cloud sync is on the write is mirrored + reconciled downstream. [members]
 * backs the "paid by" picker.
 */
class AddSharedExpenseViewModel(
    private val householdRepository: HouseholdRepository,
) : BaseViewModel<Unit, Nothing, Nothing>(Unit) {

    /** Members of the current household (the paid-by options). */
    val members: StateFlow<List<HouseholdMember>> =
        householdRepository.home(viewModelScope).state
            .map { (it as? ScreenState.Content<HouseholdHome>)?.data?.members.orEmpty() }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    /** Amount as typed. */
    var amountText by mutableStateOf("")
        private set

    /** Description as typed. */
    var description by mutableStateOf("")
        private set

    /** The selected payer member id, or null until chosen. */
    var paidByMemberId by mutableStateOf<String?>(null)
        private set

    /** How the expense is split. */
    var split by mutableStateOf(SplitKind.EQUAL)
        private set

    /** The write submit handler. */
    val saveSubmit: SubmitHandler<Unit> = viewModelScope.submitHandler()

    /** Update the amount field. */
    fun onAmountChange(value: String) {
        amountText = value
    }

    /** Update the description field. */
    fun onDescriptionChange(value: String) {
        description = value
    }

    /** Select the payer. */
    fun onPaidByChange(memberId: String) {
        paidByMemberId = memberId
    }

    /** Change the split kind. */
    fun onSplitChange(value: SplitKind) {
        split = value
    }

    /** Submittable when the amount parses positive, a description is present and a payer is chosen. */
    val canSave: Boolean
        get() = (amountText.toDoubleOrNull()?.let { it > 0.0 } == true) &&
            description.isNotBlank() &&
            paidByMemberId != null

    /** Validate and log the shared expense. */
    fun save() {
        val amount = amountText.toDoubleOrNull()
        val payer = paidByMemberId
        if (!canSave || amount == null || payer == null) return
        saveSubmit.submit {
            householdRepository.addSharedExpense(
                description = description.trim(),
                amount = amount,
                paidByMemberId = payer,
                split = split,
            )
        }
    }

    /** Reset the terminal submit state. */
    fun dismissSaveResult() {
        saveSubmit.reset()
    }

    override fun handleAction(action: Nothing) = Unit

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
