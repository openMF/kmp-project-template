/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.debts.ui

/**
 * Append-only test-tag registry for the debts feature (Money Toolkit F4). Consumed by per-screen
 * Compose UI tests + the Maestro flow. APPEND-ONLY (RULE-KMP-COMPOSE-UITEST-001 CU-5).
 */
object TestTags {

    /** Tags for `DebtsListScreen`. */
    object DebtsList {
        /** The scrollable list of debt cards. */
        const val LIST: String = "debts_list"

        /** Per-row tag prefix. Full tag = `"${ROW}_${debt.id}"`. */
        const val ROW: String = "debts_list_row"

        /** Extended FAB that opens the "Add debt" screen. */
        const val FAB: String = "debts_list_fab"

        /** The total-owed hero header. */
        const val HERO: String = "debts_list_hero"

        /** The avalanche/snowball strategy toggle. */
        const val STRATEGY: String = "debts_list_strategy"

        /** Empty-state call-to-action. */
        const val EMPTY_CTA: String = "debts_list_empty_cta"
    }

    /** Tags for `DebtDetailScreen`. */
    object DebtDetail {
        /** Root scaffold — always visible once composed. */
        const val SCAFFOLD: String = "debt_detail_scaffold"

        /** Edit action in the top bar. */
        const val EDIT: String = "debt_detail_edit"

        /** Delete action in the top bar. */
        const val DELETE: String = "debt_detail_delete"

        /** Confirm button in the delete dialog. */
        const val DELETE_CONFIRM: String = "debt_detail_delete_confirm"

        /** The "Log payment" primary button. */
        const val ADD_PAYMENT: String = "debt_detail_add_payment"
    }

    /** Tags for `AddOrEditDebtScreen`. */
    object AddOrEditDebt {
        /** Root scaffold. */
        const val SCAFFOLD: String = "debt_form_scaffold"

        /** The debt-name field. */
        const val NAME: String = "debt_form_name"

        /** The loan/credit-card toggle. */
        const val KIND: String = "debt_form_kind"

        /** The current-balance field. */
        const val BALANCE: String = "debt_form_balance"

        /** The APR field. */
        const val APR: String = "debt_form_apr"

        /** The minimum-payment field. */
        const val MIN_PAYMENT: String = "debt_form_min"

        /** The Save button. */
        const val SAVE: String = "debt_form_save"
    }

    /** Tags for `AddPaymentScreen`. */
    object AddPayment {
        /** Root scaffold. */
        const val SCAFFOLD: String = "payment_form_scaffold"

        /** The amount field. */
        const val AMOUNT: String = "payment_form_amount"

        /** The optional account picker. */
        const val ACCOUNT: String = "payment_form_account"

        /** The Add button. */
        const val SAVE: String = "payment_form_save"
    }
}
