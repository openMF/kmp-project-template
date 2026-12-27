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

package kpt.feature.subscriptions.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kpt.core.base.store.screen.ScreenState
import kpt.core.base.store.submit.SubmitHandler
import kpt.core.base.store.submit.submitHandler
import kpt.core.base.ui.viewmodel.BaseViewModel
import kpt.core.data.money.AccountRepository
import kpt.core.data.subscriptions.SubscriptionRepository
import kpt.core.model.money.Account
import kpt.core.model.subscriptions.Subscription
import kpt.core.model.subscriptions.SubscriptionPayment
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/**
 * ViewModel for `MarkPaidScreen` (INPUT/FORM). Records a payment toward a subscription via
 * [SubscriptionRepository.markPaid], which advances the item's next-due date and — when a source
 * account is chosen — debits it (the cross-feature seam). The amount is prefilled from the item;
 * [accountOptions] lists the F1 accounts.
 */
class MarkPaidViewModel(
    private val subscriptionRepository: SubscriptionRepository,
    accountRepository: AccountRepository,
    private val subscriptionId: String,
) : BaseViewModel<Unit, Nothing, Nothing>(Unit) {

    /** The amount as typed (prefilled from the item's charge once it loads). */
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
    val saveSubmit: SubmitHandler<SubscriptionPayment> = viewModelScope.submitHandler()

    init {
        viewModelScope.launch {
            val settled = subscriptionRepository.subscriptionDetail(subscriptionId, viewModelScope).state
                .firstOrNull { it !is ScreenState.Loading }
            (settled as? ScreenState.Content<Subscription>)?.data?.let { item ->
                // Prefill only if the user hasn't started typing.
                if (amountText.isBlank()) amountText = formatAmountInput(item.amount)
            }
        }
    }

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

    /** Validate and record the payment, advancing the next-due date + debiting the account (seam). */
    fun save() {
        val amount = parseAmount() ?: return
        saveSubmit.submit {
            val now = Clock.System.now().toEpochMilliseconds()
            val payment = SubscriptionPayment(
                id = Uuid.random().toString(),
                subscriptionId = subscriptionId,
                amount = amount,
                accountId = accountId,
                paidAtMs = now,
            )
            subscriptionRepository.markPaid(payment)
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
