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

package kpt.feature.investments.ui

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
import kpt.core.data.investments.HoldingRepository
import kpt.core.model.investments.Holding
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/**
 * ViewModel for `AddOrEditHoldingScreen` (INPUT/FORM). Fields are Compose snapshot state. In edit
 * mode the form hydrates once from the holding. [symbol] is the price-feed id (lower-cased); the
 * display name is derived from it on add. [saveSubmit] upserts via the repository.
 */
class EditHoldingViewModel(
    private val holdingRepository: HoldingRepository,
    private val holdingId: String?,
) : BaseViewModel<Unit, Nothing, Nothing>(Unit) {

    /** True when editing an existing holding. */
    val isEditMode: Boolean = holdingId != null

    /** Symbol (price-feed id) as typed. */
    var symbolText by mutableStateOf("")
        private set

    /** Quantity as typed. */
    var quantityText by mutableStateOf("")
        private set

    /** Cost basis per unit as typed. */
    var costText by mutableStateOf("")
        private set

    private var existing: Holding? = null

    /** Write side. */
    val saveSubmit: SubmitHandler<Holding> = viewModelScope.submitHandler()

    init {
        if (holdingId != null) {
            viewModelScope.launch {
                val settled = holdingRepository.holdingDetail(holdingId, viewModelScope).state
                    .firstOrNull { it !is ScreenState.Loading }
                (settled as? ScreenState.Content<Holding>)?.data?.let { h ->
                    existing = h
                    symbolText = h.symbol
                    quantityText = formatNumberInput(h.quantity)
                    costText = formatNumberInput(h.costBasisPerUnit)
                }
            }
        }
    }

    /** Update the symbol field. */
    fun onSymbolChange(value: String) {
        symbolText = value
    }

    /** Update the quantity field. */
    fun onQuantityChange(value: String) {
        quantityText = value
    }

    /** Update the cost-basis field. */
    fun onCostChange(value: String) {
        costText = value
    }

    /** Submittable: a non-blank symbol, a positive quantity, and a non-negative cost basis. */
    val canSave: Boolean
        get() = symbolText.isNotBlank() && parseQuantity() != null && parseCost() != null

    /** Validate and persist the holding. */
    fun save() {
        val quantity = parseQuantity()
        val cost = parseCost()
        val symbol = symbolText.trim().lowercase()
        if (symbol.isEmpty() || quantity == null || cost == null) return
        saveSubmit.submit {
            val now = Clock.System.now().toEpochMilliseconds()
            val current = existing
            val holding = Holding(
                id = current?.id ?: Uuid.random().toString(),
                symbol = symbol,
                name = current?.name ?: symbol.replaceFirstChar { it.uppercase() },
                quantity = quantity,
                costBasisPerUnit = cost,
                purchaseDateMs = current?.purchaseDateMs ?: now,
                createdAtMs = current?.createdAtMs ?: now,
                updatedAtMs = now,
            )
            holdingRepository.upsert(holding)
            holding
        }
    }

    /** Reset any terminal mutation state. */
    fun dismissSaveResult() {
        saveSubmit.reset()
    }

    override fun handleAction(action: Nothing) = Unit

    private fun parseQuantity(): Double? =
        quantityText.trim().replace(",", "").toDoubleOrNull()?.takeIf { it > 0.0 }

    private fun parseCost(): Double? =
        costText.trim().replace(",", "").toDoubleOrNull()?.takeIf { it >= 0.0 }

    private companion object {
        fun formatNumberInput(value: Double): String {
            val whole = value.toLong()
            return if (value == whole.toDouble()) {
                whole.toString()
            } else {
                value.toString()
            }
        }
    }
}
