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

package kpt.feature.debts.ui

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
import kpt.core.data.debts.DebtRepository
import kpt.core.data.money.AccountRepository
import kpt.core.model.debts.DebtPayment
import kpt.core.model.money.Account
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/**
 * ViewModel for `AddPaymentScreen` (INPUT/FORM). Records a payment toward a debt via
 * [DebtRepository.recordPayment], which reduces the debt balance and — when a source account is
 * chosen — debits it (the cross-feature seam). [accountOptions] lists the F1 accounts.
 */
class AddPaymentViewModel(
    private val debtRepository: DebtRepository,
    accountRepository: AccountRepository,
    private val debtId: String,
) : BaseViewModel<Unit, Nothing, Nothing>(Unit) {

    /** The amount as typed. */
    var amountText by mutableStateOf("")
        private set

    /** The optional source account id (null = unlinked). */
    var accountId by mutableStateOf<String?>(null)
        private set

    /** The F1 accounts available for the optional source-account picker. */
    val accountOptions: StateFlow<List<Account>> = accountRepository.accountsStream(viewModelScope).state
        .map { state -> (state as? ScreenState.Content<List<Account>>)?.data.orEmpty() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    /** Write side. */
    val saveSubmit: SubmitHandler<DebtPayment> = viewModelScope.submitHandler()

    /** Update the amount field. */
    fun onAmountChange(value: String) {
        amountText = value
    }

    /** Select (or clear) the optional source account. */
    fun onAccountChange(value: String?) {
        accountId = value
    }

    /** Submittable: the amount parses to a positive number. */
    val canSave: Boolean get() = parseAmount() != null

    /** Validate and record the payment, reducing the balance + debiting the linked account (seam). */
    fun save() {
        val amount = parseAmount() ?: return
        saveSubmit.submit {
            val now = Clock.System.now().toEpochMilliseconds()
            val payment = DebtPayment(
                id = Uuid.random().toString(),
                debtId = debtId,
                amount = amount,
                accountId = accountId,
                paidAtMs = now,
            )
            debtRepository.recordPayment(payment)
            payment
        }
    }

    /** Reset any terminal mutation state. */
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
