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
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kpt.core.base.store.screen.ScreenState
import kpt.core.base.store.submit.SubmitHandler
import kpt.core.base.store.submit.submitHandler
import kpt.core.base.ui.viewmodel.BaseViewModel
import kpt.core.data.debts.DebtRepository
import kpt.core.model.debts.Debt
import kpt.core.model.debts.DebtKind
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/**
 * ViewModel for `AddOrEditDebtScreen` (INPUT/FORM). Fields are Compose snapshot state. In edit mode
 * the form hydrates once from the debt; on add, `originalBalance` is set to the entered balance (on
 * edit it is preserved so payoff progress stays truthful). [saveSubmit] upserts via the repository.
 */
class EditDebtViewModel(
    private val debtRepository: DebtRepository,
    private val debtId: String?,
) : BaseViewModel<Unit, Nothing, Nothing>(Unit) {

    /** True when editing an existing debt. */
    val isEditMode: Boolean = debtId != null

    /** Debt name. */
    var nameText by mutableStateOf("")
        private set

    /** Loan or credit card. */
    var kind by mutableStateOf(DebtKind.LOAN)
        private set

    /** Current balance as typed. */
    var balanceText by mutableStateOf("")
        private set

    /** APR percent as typed. */
    var aprText by mutableStateOf("")
        private set

    /** Minimum payment as typed. */
    var minPaymentText by mutableStateOf("")
        private set

    /** Optional due day-of-month as typed. */
    var dueDayText by mutableStateOf("")
        private set

    private var existing: Debt? = null

    /** Write side. */
    val saveSubmit: SubmitHandler<Debt> = viewModelScope.submitHandler()

    init {
        if (debtId != null) {
            viewModelScope.launch {
                val settled = debtRepository.debtDetail(debtId, viewModelScope).state
                    .firstOrNull { it !is ScreenState.Loading }
                (settled as? ScreenState.Content<Debt>)?.data?.let { d ->
                    existing = d
                    nameText = d.name
                    kind = d.kind
                    balanceText = formatAmountInput(d.balance)
                    aprText = if (d.apr == d.apr.toLong().toDouble()) d.apr.toLong().toString() else d.apr.toString()
                    minPaymentText = formatAmountInput(d.minimumPayment)
                    dueDayText = d.dueDayOfMonth?.toString().orEmpty()
                }
            }
        }
    }

    /** Update the name field. */
    fun onNameChange(value: String) {
        nameText = value
    }

    /** Toggle loan / credit card. */
    fun onKindChange(value: DebtKind) {
        kind = value
    }

    /** Update the balance field. */
    fun onBalanceChange(value: String) {
        balanceText = value
    }

    /** Update the APR field. */
    fun onAprChange(value: String) {
        aprText = value
    }

    /** Update the minimum-payment field. */
    fun onMinPaymentChange(value: String) {
        minPaymentText = value
    }

    /** Update the optional due-day field. */
    fun onDueDayChange(value: String) {
        dueDayText = value
    }

    /** Submittable: a non-blank name, a positive balance, a non-negative APR and a positive minimum. */
    val canSave: Boolean
        get() = nameText.isNotBlank() && parseBalance() != null && parseApr() != null && parseMin() != null

    /** Validate and persist the debt. */
    fun save() {
        val balance = parseBalance()
        val apr = parseApr()
        val min = parseMin()
        val name = nameText.trim()
        if (name.isEmpty()) return
        if (balance == null || apr == null || min == null) return
        saveSubmit.submit {
            val now = Clock.System.now().toEpochMilliseconds()
            val current = existing
            val debt = Debt(
                id = current?.id ?: Uuid.random().toString(),
                name = name,
                kind = kind,
                // On edit keep the historical starting principal; on add, it equals the entered balance.
                originalBalance = current?.originalBalance ?: balance,
                balance = balance,
                apr = apr,
                minimumPayment = min,
                dueDayOfMonth = dueDayText.trim().toIntOrNull()?.takeIf { it in 1..31 },
                createdAtMs = current?.createdAtMs ?: now,
                updatedAtMs = now,
            )
            debtRepository.upsert(debt)
            debt
        }
    }

    /** Reset any terminal mutation state. */
    fun dismissSaveResult() {
        saveSubmit.reset()
    }

    override fun handleAction(action: Nothing) = Unit

    private fun parseBalance(): Double? =
        balanceText.trim().replace(",", "").toDoubleOrNull()?.takeIf { it > 0.0 }

    private fun parseApr(): Double? =
        aprText.trim().replace(",", "").toDoubleOrNull()?.takeIf { it >= 0.0 }

    private fun parseMin(): Double? =
        minPaymentText.trim().replace(",", "").toDoubleOrNull()?.takeIf { it > 0.0 }

    private companion object {
        fun formatAmountInput(value: Double): String {
            val whole = value.toLong()
            return if (value == whole.toDouble()) {
                whole.toString()
            } else {
                val cents = kotlin.math.round(kotlin.math.abs(value - whole) * 100).toLong()
                "$whole.${cents.toString().padStart(2, '0')}"
            }
        }
    }
}
