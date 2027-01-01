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

package kpt.feature.accounts.ui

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
import kpt.core.data.money.AccountRepository
import kpt.core.model.money.Account
import kpt.core.model.money.AccountKind
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/**
 * ViewModel for `AddOrEditAccountScreen` — the INPUT/FORM shape (add or edit an account).
 *
 * Form fields are Compose snapshot state ([name], [kind], [currency], [balanceText]). In edit mode
 * ([accountId] non-null) the form hydrates once from the account's settled read state. [saveSubmit]
 * is the write side (`SubmitHandler`): on save it upserts the account, and in add mode it also
 * writes the opening balance snapshot so the trend has a first point. All persistence is a local
 * Room commit (purely offline) — a fork swapping in a remote API replaces the repository calls.
 */
class EditAccountViewModel(
    private val repository: AccountRepository,
    private val accountId: String?,
) : BaseViewModel<Unit, Nothing, Nothing>(Unit) {

    /** True when editing an existing account, false when adding a new one. */
    val isEditMode: Boolean = accountId != null

    /** The account name. */
    var name by mutableStateOf("")
        private set

    /** The selected account kind. */
    var kind by mutableStateOf(AccountKind.BANK)
        private set

    /** The ISO-4217 currency code. */
    var currency by mutableStateOf("USD")
        private set

    /** The balance as the user typed it (parsed on save). */
    var balanceText by mutableStateOf("")
        private set

    private var existing: Account? = null

    /** Write side — its `state` is the SubmitState the Save button + screen surface. */
    val saveSubmit: SubmitHandler<Account> = viewModelScope.submitHandler()

    init {
        if (accountId != null) {
            viewModelScope.launch {
                val settled = repository.accountDetailStream(accountId, viewModelScope).state
                    .firstOrNull { it !is ScreenState.Loading }
                (settled as? ScreenState.Content<Account>)?.data?.let { account ->
                    existing = account
                    name = account.name
                    kind = account.kind
                    currency = account.currencyCode
                    balanceText = formatBalanceInput(account.currentBalance)
                }
            }
        }
    }

    /** Update the name field. */
    fun onNameChange(value: String) {
        name = value
    }

    /** Update the selected kind. */
    fun onKindChange(value: AccountKind) {
        kind = value
    }

    /** Update the currency field (upper-cased, ISO-4217 shape). */
    fun onCurrencyChange(value: String) {
        currency = value.uppercase().take(CURRENCY_MAX_LEN)
    }

    /** Update the balance field. */
    fun onBalanceChange(value: String) {
        balanceText = value
    }

    /** The form is submittable: a name is present and the balance parses to a number. */
    val canSave: Boolean get() = name.isNotBlank() && parseBalance() != null

    /** Validate and persist the account (and, in add mode, its opening balance snapshot). */
    fun save() {
        val balance = parseBalance() ?: return
        saveSubmit.submit {
            val now = Clock.System.now().toEpochMilliseconds()
            val current = existing
            val account = Account(
                id = current?.id ?: Uuid.random().toString(),
                name = name.trim(),
                kind = kind,
                currencyCode = currency.trim().ifBlank { DEFAULT_CURRENCY },
                currentBalance = balance,
                createdAtMs = current?.createdAtMs ?: now,
                updatedAtMs = now,
            )
            repository.upsert(account)
            if (current == null) {
                // Add mode: seed the opening balance so the net-worth / detail trend has a first point.
                repository.recordBalance(account.id, balance, now)
            }
            account
        }
    }

    /** Dismiss any terminal mutation state (Submitted / Failed) → resets to Idle. */
    fun dismissSaveResult() {
        saveSubmit.reset()
    }

    override fun handleAction(action: Nothing) = Unit

    private fun parseBalance(): Double? = balanceText.trim().replace(",", "").toDoubleOrNull()

    private companion object {
        const val DEFAULT_CURRENCY = "USD"
        const val CURRENCY_MAX_LEN = 3

        /** Render a balance for the editable field: no decimals when round, two otherwise. */
        fun formatBalanceInput(value: Double): String {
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
