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
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kpt.core.base.store.screen.ScreenState
import kpt.core.base.store.submit.SubmitHandler
import kpt.core.base.store.submit.submitHandler
import kpt.core.base.ui.viewmodel.BaseViewModel
import kpt.core.data.subscriptions.SubscriptionRepository
import kpt.core.model.subscriptions.Cadence
import kpt.core.model.subscriptions.Subscription
import kpt.core.model.subscriptions.SubscriptionKind
import kpt.core.model.subscriptions.advanceDue
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/**
 * ViewModel for `AddOrEditSubscriptionScreen` (INPUT/FORM). Fields are Compose snapshot state. In
 * edit mode the form hydrates once from the item. The next-due date is an optional `YYYY-MM-DD`
 * string; when blank on add it defaults to one cadence period from now. [saveSubmit] upserts.
 */
class EditSubscriptionViewModel(
    private val subscriptionRepository: SubscriptionRepository,
    private val subscriptionId: String?,
) : BaseViewModel<Unit, Nothing, Nothing>(Unit) {

    /** True when editing an existing item. */
    val isEditMode: Boolean = subscriptionId != null

    /** Item name. */
    var nameText by mutableStateOf("")
        private set

    /** Bill or subscription. */
    var kind by mutableStateOf(SubscriptionKind.SUBSCRIPTION)
        private set

    /** Amount as typed. */
    var amountText by mutableStateOf("")
        private set

    /** Charge cadence. */
    var cadence by mutableStateOf(Cadence.MONTHLY)
        private set

    /** Next-due date as typed (`YYYY-MM-DD`, optional). */
    var dueText by mutableStateOf("")
        private set

    /** Optional free-text category as typed. */
    var categoryText by mutableStateOf("")
        private set

    private var existing: Subscription? = null

    /** Write side. */
    val saveSubmit: SubmitHandler<Subscription> = viewModelScope.submitHandler()

    init {
        if (subscriptionId != null) {
            viewModelScope.launch {
                val settled = subscriptionRepository.subscriptionDetail(subscriptionId, viewModelScope).state
                    .firstOrNull { it !is ScreenState.Loading }
                (settled as? ScreenState.Content<Subscription>)?.data?.let { s ->
                    existing = s
                    nameText = s.name
                    kind = s.kind
                    amountText = formatAmountInput(s.amount)
                    cadence = s.cadence
                    dueText = formatDueInput(s.nextDueMs)
                    categoryText = s.category.orEmpty()
                }
            }
        }
    }

    /** Update the name field. */
    fun onNameChange(value: String) {
        nameText = value
    }

    /** Toggle bill / subscription. */
    fun onKindChange(value: SubscriptionKind) {
        kind = value
    }

    /** Update the amount field. */
    fun onAmountChange(value: String) {
        amountText = value
    }

    /** Switch the cadence. */
    fun onCadenceChange(value: Cadence) {
        cadence = value
    }

    /** Update the next-due date field. */
    fun onDueChange(value: String) {
        dueText = value
    }

    /** Update the optional category field. */
    fun onCategoryChange(value: String) {
        categoryText = value
    }

    /**
     * Submittable: a non-blank name, a positive amount, and either a blank due date or one that
     * parses as `YYYY-MM-DD`.
     */
    val canSave: Boolean
        get() = nameText.isNotBlank() && parseAmount() != null &&
            (dueText.isBlank() || parseDueInput(dueText) != null)

    /** Validate and persist the item. */
    fun save() {
        val amount = parseAmount()
        val name = nameText.trim()
        val dueValid = dueText.isBlank() || parseDueInput(dueText) != null
        if (amount == null || name.isEmpty() || !dueValid) return
        saveSubmit.submit {
            val now = Clock.System.now().toEpochMilliseconds()
            val current = existing
            // A blank due date on add defaults to one cadence period from now; on edit it is kept.
            val nextDueMs = parseDueInput(dueText)
                ?: current?.nextDueMs
                ?: advanceDue(now, cadence)
            val item = Subscription(
                id = current?.id ?: Uuid.random().toString(),
                name = name,
                kind = kind,
                amount = amount,
                cadence = cadence,
                nextDueMs = nextDueMs,
                category = categoryText.trim().takeIf { it.isNotEmpty() },
                createdAtMs = current?.createdAtMs ?: now,
                updatedAtMs = now,
            )
            subscriptionRepository.upsert(item)
            item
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
