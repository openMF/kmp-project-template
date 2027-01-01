/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.accounts.ui

/**
 * Append-only test-tag registry for the accounts feature (Money Toolkit F1).
 *
 * Consumed by per-screen Compose UI tests in `feature/accounts/src/commonTest/` and by the
 * on-device Maestro flow. APPEND-ONLY (RULE-KMP-COMPOSE-UITEST-001 CU-5): removing or renaming a
 * string breaks the test-side compile reference; add new tags at the bottom.
 */
object TestTags {

    /** Tags for `AccountsListScreen`. */
    object AccountsList {
        /** The scrollable list hosting the account rows. */
        const val LIST: String = "accounts_list"

        /** Per-row tag prefix. Full tag = `"${ROW}_${account.id}"`. */
        const val ROW: String = "accounts_list_row"

        /** Extended FAB that opens the "Add account" screen. */
        const val FAB: String = "accounts_list_fab"

        /** The net-worth hero header. */
        const val NET_WORTH: String = "accounts_list_net_worth"

        /** Empty-state call-to-action ("Add your first account"). */
        const val EMPTY_CTA: String = "accounts_list_empty_cta"
    }

    /** Tags for `AccountDetailScreen`. */
    object AccountDetail {
        /** Root scaffold — always visible once composed. */
        const val SCAFFOLD: String = "account_detail_scaffold"

        /** "Update balance" action. */
        const val UPDATE_BALANCE: String = "account_detail_update_balance"

        /** Edit action in the top bar. */
        const val EDIT: String = "account_detail_edit"

        /** Delete action in the top bar. */
        const val DELETE: String = "account_detail_delete"

        /** Confirm button in the delete-account dialog. */
        const val DELETE_CONFIRM: String = "account_detail_delete_confirm"
    }

    /** Tags for `AddOrEditAccountScreen`. */
    object AddOrEditAccount {
        /** Root scaffold — always visible once composed. */
        const val SCAFFOLD: String = "account_form_scaffold"

        /** The name text field. */
        const val NAME: String = "account_form_name"

        /** The kind picker. */
        const val KIND: String = "account_form_kind"

        /** The currency text field. */
        const val CURRENCY: String = "account_form_currency"

        /** The balance text field. */
        const val BALANCE: String = "account_form_balance"

        /** The Save button. */
        const val SAVE: String = "account_form_save"
    }
}
