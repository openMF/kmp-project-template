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

/**
 * Append-only test-tag registry for the transactions feature (Money Toolkit F2).
 *
 * Consumed by per-screen Compose UI tests in `feature/transactions/src/commonTest/` and by the
 * on-device Maestro flow. APPEND-ONLY (RULE-KMP-COMPOSE-UITEST-001 CU-5): removing or renaming a
 * string breaks the test-side compile reference; add new tags at the bottom.
 */
object TestTags {

    /** Tags for `TransactionsListScreen`. */
    object TransactionsList {
        /** The scrollable list hosting the day-grouped transaction rows. */
        const val LIST: String = "transactions_list"

        /** Per-row tag prefix. Full tag = `"${ROW}_${transaction.id}"`. */
        const val ROW: String = "transactions_list_row"

        /** Extended FAB that opens the "Add transaction" screen. */
        const val FAB: String = "transactions_list_fab"

        /** The month-summary hero header (income / expense / net). */
        const val SUMMARY: String = "transactions_list_summary"

        /** The filter-chip row (all / income / expense). */
        const val FILTERS: String = "transactions_list_filters"

        /** Top-bar action that opens the budgets overview. */
        const val BUDGETS_ACTION: String = "transactions_list_budgets_action"

        /** Empty-state call-to-action ("Add your first transaction"). */
        const val EMPTY_CTA: String = "transactions_list_empty_cta"
    }

    /** Tags for `TransactionDetailScreen`. */
    object TransactionDetail {
        /** Root scaffold — always visible once composed. */
        const val SCAFFOLD: String = "transaction_detail_scaffold"

        /** Edit action in the top bar. */
        const val EDIT: String = "transaction_detail_edit"

        /** Delete action in the top bar. */
        const val DELETE: String = "transaction_detail_delete"

        /** Confirm button in the delete-transaction dialog. */
        const val DELETE_CONFIRM: String = "transaction_detail_delete_confirm"
    }

    /** Tags for `AddOrEditTransactionScreen`. */
    object AddOrEditTransaction {
        /** Root scaffold — always visible once composed. */
        const val SCAFFOLD: String = "transaction_form_scaffold"

        /** The income/expense segmented toggle. */
        const val TYPE: String = "transaction_form_type"

        /** The amount text field. */
        const val AMOUNT: String = "transaction_form_amount"

        /** The category picker. */
        const val CATEGORY: String = "transaction_form_category"

        /** The optional account picker. */
        const val ACCOUNT: String = "transaction_form_account"

        /** The date field. */
        const val DATE: String = "transaction_form_date"

        /** The note field. */
        const val NOTE: String = "transaction_form_note"

        /** The Save button. */
        const val SAVE: String = "transaction_form_save"
    }

    /** Tags for `BudgetsScreen`. */
    object Budgets {
        /** The scrollable list hosting the category budget cards. */
        const val LIST: String = "budgets_list"

        /** Per-row tag prefix. Full tag = `"${ROW}_${category}"`. */
        const val ROW: String = "budgets_row"

        /** Extended FAB that opens the "Set budget" screen. */
        const val FAB: String = "budgets_fab"

        /** The budget-summary hero header (total budgeted vs spent). */
        const val SUMMARY: String = "budgets_summary"

        /** Empty-state call-to-action ("Set your first budget"). */
        const val EMPTY_CTA: String = "budgets_empty_cta"
    }

    /** Tags for `EditBudgetScreen`. */
    object EditBudget {
        /** Root scaffold — always visible once composed. */
        const val SCAFFOLD: String = "budget_form_scaffold"

        /** The category picker. */
        const val CATEGORY: String = "budget_form_category"

        /** The monthly-limit amount field. */
        const val AMOUNT: String = "budget_form_amount"

        /** The Save button. */
        const val SAVE: String = "budget_form_save"
    }
}
