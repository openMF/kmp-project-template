/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.transactions.ui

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
import kpt.core.data.ledger.BudgetRepository
import kpt.core.model.ledger.Budget
import kpt.core.model.ledger.TransactionCategory
import kpt.core.model.ledger.currentYearMonth

/**
 * ViewModel for `EditBudgetScreen` — the INPUT/FORM shape (set or edit a category's monthly budget).
 *
 * Form fields are Compose snapshot state ([category], [amountText]). When [categoryName] is non-null
 * the category is pre-selected and LOCKED (edit mode) and the current limit hydrates once from the
 * month's budgets. [saveSubmit] upserts the budget for (category, current month) via
 * [BudgetRepository.upsertBudget], which reuses an existing row's id so the unique index holds.
 */
class EditBudgetViewModel(
    private val budgetRepository: BudgetRepository,
    categoryName: String?,
) : BaseViewModel<Unit, Nothing, Nothing>(Unit) {

    private val yearMonth: String = currentYearMonth()

    /** True when editing an existing category's budget (category locked), false when setting new. */
    val isEditMode: Boolean = categoryName != null

    /** The selected category (pre-filled + locked in edit mode). */
    var category by mutableStateOf(resolveCategory(categoryName))
        private set

    /** The monthly-limit amount as the user typed it (parsed on save). */
    var amountText by mutableStateOf("")
        private set

    /** Write side — its `state` is the SubmitState the Save button + screen surface. */
    val saveSubmit: SubmitHandler<Unit> = viewModelScope.submitHandler()

    init {
        if (isEditMode) {
            viewModelScope.launch {
                val settled = budgetRepository.budgetsForMonth(yearMonth, viewModelScope).state
                    .firstOrNull { it !is ScreenState.Loading }
                val rows = (settled as? ScreenState.Content<List<Budget>>)?.data.orEmpty()
                rows.firstOrNull { it.category == category }?.let { amountText = formatAmountInput(it.amountLimit) }
            }
        }
    }

    /** Update the selected category (ignored in edit mode — the category is locked). */
    fun onCategoryChange(value: TransactionCategory) {
        if (!isEditMode) category = value
    }

    /** Update the amount field. */
    fun onAmountChange(value: String) {
        amountText = value
    }

    /** The form is submittable: the amount parses to a positive number. */
    val canSave: Boolean get() = parseAmount() != null

    /** Validate and upsert the budget for (category, current month). */
    fun save() {
        val amount = parseAmount() ?: return
        saveSubmit.submit {
            budgetRepository.upsertBudget(category, yearMonth, amount)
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
        /** Parse a route category name back to its enum, defaulting to FOOD when absent/unknown. */
        fun resolveCategory(name: String?): TransactionCategory =
            name?.let { runCatching { TransactionCategory.valueOf(it) }.getOrNull() } ?: TransactionCategory.FOOD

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
