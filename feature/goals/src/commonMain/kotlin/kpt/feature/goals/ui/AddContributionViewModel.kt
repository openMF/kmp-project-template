/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
@file:OptIn(ExperimentalTime::class, ExperimentalUuidApi::class)

package kpt.feature.goals.ui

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
import kpt.core.data.goals.GoalRepository
import kpt.core.data.money.AccountRepository
import kpt.core.model.goals.GoalContribution
import kpt.core.model.money.Account
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/**
 * ViewModel for `AddContributionScreen` — the INPUT/FORM shape (log a contribution toward a goal).
 *
 * Fields are Compose snapshot state ([amountText], [accountId]); [accountOptions] lists the F1
 * accounts for the optional source-account picker. [saveSubmit] is the write side (`SubmitHandler`):
 * on save it records the contribution via [GoalRepository.addContribution], which debits the linked
 * account's balance when one is chosen — the cross-feature seam.
 */
class AddContributionViewModel(
    private val goalRepository: GoalRepository,
    accountRepository: AccountRepository,
    private val goalId: String,
) : BaseViewModel<Unit, Nothing, Nothing>(Unit) {

    /** The amount as typed (parsed on save; a positive magnitude). */
    var amountText by mutableStateOf("")
        private set

    /** The optional linked source account id (null = unlinked). */
    var accountId by mutableStateOf<String?>(null)
        private set

    /** The F1 accounts available for the optional source-account picker. */
    val accountOptions: StateFlow<List<Account>> = accountRepository.accountsStream(viewModelScope).state
        .map { state -> (state as? ScreenState.Content<List<Account>>)?.data.orEmpty() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    /** Write side — its `state` is the SubmitState the Add button + screen surface. */
    val saveSubmit: SubmitHandler<GoalContribution> = viewModelScope.submitHandler()

    /** Update the amount field. */
    fun onAmountChange(value: String) {
        amountText = value
    }

    /** Select (or clear, with null) the optional source account. */
    fun onAccountChange(value: String?) {
        accountId = value
    }

    /** The form is submittable: the amount parses to a positive number. */
    val canSave: Boolean get() = parseAmount() != null

    /** Validate and record the contribution, debiting the linked account (the seam). */
    fun save() {
        val amount = parseAmount() ?: return
        saveSubmit.submit {
            val now = Clock.System.now().toEpochMilliseconds()
            val contribution = GoalContribution(
                id = Uuid.random().toString(),
                goalId = goalId,
                amount = amount,
                accountId = accountId,
                contributedAtMs = now,
            )
            goalRepository.addContribution(contribution)
            contribution
        }
    }

    /** Dismiss any terminal mutation state (Submitted / Failed) → resets to Idle. */
    fun dismissSaveResult() {
        saveSubmit.reset()
    }

    override fun handleAction(action: Nothing) = Unit

    private fun parseAmount(): Double? =
        amountText.trim().replace(",", "").toDoubleOrNull()?.takeIf { it > 0.0 }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
