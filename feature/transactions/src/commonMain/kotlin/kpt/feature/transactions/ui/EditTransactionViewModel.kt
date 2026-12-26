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

package kpt.feature.transactions.ui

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
import kpt.core.data.ledger.TransactionRepository
import kpt.core.data.money.AccountRepository
import kpt.core.model.ledger.Transaction
import kpt.core.model.ledger.TransactionCategory
import kpt.core.model.ledger.TransactionType
import kpt.core.model.money.Account
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/**
 * ViewModel for `AddOrEditTransactionScreen` — the INPUT/FORM shape (add or edit a transaction).
 *
 * Form fields are Compose snapshot state ([type], [amountText], [category], [accountId], [note]). In
 * edit mode ([transactionId] non-null) the form hydrates once from the transaction's settled read
 * state. [accountOptions] lists the F1 accounts for the optional account picker. [saveSubmit] is the
 * write side (`SubmitHandler`): on save it upserts the transaction via
 * [TransactionRepository.upsert] with `adjustLinkedAccount = true`, so a linked account's balance
 * moves by the signed amount (an edit reverses the prior effect first) — the cross-feature seam.
 */
class EditTransactionViewModel(
    private val transactionRepository: TransactionRepository,
    accountRepository: AccountRepository,
    private val transactionId: String?,
) : BaseViewModel<Unit, Nothing, Nothing>(Unit) {

    /** True when editing an existing transaction, false when adding a new one. */
    val isEditMode: Boolean = transactionId != null

    /** Income or expense. */
    var type by mutableStateOf(TransactionType.EXPENSE)
        private set

    /** The amount as the user typed it (parsed on save; always a positive magnitude). */
    var amountText by mutableStateOf("")
        private set

    /** The selected category. */
    var category by mutableStateOf(TransactionCategory.FOOD)
        private set

    /** The optional linked account id (null = unlinked). */
    var accountId by mutableStateOf<String?>(null)
        private set

    /** The free-text note. */
    var note by mutableStateOf("")
        private set

    private var existing: Transaction? = null
    private var occurredAtMs: Long = Clock.System.now().toEpochMilliseconds()

    /** The F1 accounts available for the optional account picker. */
    val accountOptions: StateFlow<List<Account>> = accountRepository.accountsStream(viewModelScope).state
        .map { state -> (state as? ScreenState.Content<List<Account>>)?.data.orEmpty() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    /** Write side — its `state` is the SubmitState the Save button + screen surface. */
    val saveSubmit: SubmitHandler<Transaction> = viewModelScope.submitHandler()

    init {
        if (transactionId != null) {
            viewModelScope.launch {
                val settled = transactionRepository.transactionDetail(transactionId, viewModelScope).state
                    .firstOrNull { it !is ScreenState.Loading }
                (settled as? ScreenState.Content<Transaction>)?.data?.let { txn ->
                    existing = txn
                    type = txn.type
                    amountText = formatAmountInput(txn.amount)
                    category = txn.category
                    accountId = txn.accountId
                    note = txn.note.orEmpty()
                    occurredAtMs = txn.occurredAtMs
                }
            }
        }
    }

    /** Toggle income/expense. */
    fun onTypeChange(value: TransactionType) {
        type = value
    }

    /** Update the amount field. */
    fun onAmountChange(value: String) {
        amountText = value
    }

    /** Update the selected category. */
    fun onCategoryChange(value: TransactionCategory) {
        category = value
    }

    /** Select (or clear, with null) the optional linked account. */
    fun onAccountChange(value: String?) {
        accountId = value
    }

    /** Update the note field. */
    fun onNoteChange(value: String) {
        note = value
    }

    /** The form is submittable: the amount parses to a positive number. */
    val canSave: Boolean get() = parseAmount() != null

    /** Validate and persist the transaction, adjusting the linked account balance (the seam). */
    fun save() {
        val amount = parseAmount() ?: return
        saveSubmit.submit {
            val now = Clock.System.now().toEpochMilliseconds()
            val current = existing
            val txn = Transaction(
                id = current?.id ?: Uuid.random().toString(),
                type = type,
                amount = amount,
                category = category,
                accountId = accountId,
                note = note.trim().ifBlank { null },
                occurredAtMs = occurredAtMs,
                createdAtMs = current?.createdAtMs ?: now,
                updatedAtMs = now,
            )
            transactionRepository.upsert(txn, adjustLinkedAccount = true)
            txn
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

        /** Render an amount for the editable field: no decimals when round, two otherwise. */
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
