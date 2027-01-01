/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.subscriptions.ui

/**
 * Append-only test-tag registry for the subscriptions feature (Money Toolkit F5). Consumed by
 * per-screen Compose UI tests + the Maestro flow. APPEND-ONLY (RULE-KMP-COMPOSE-UITEST-001 CU-5).
 */
object TestTags {

    /** Tags for `SubscriptionsListScreen`. */
    object SubscriptionsList {
        /** The scrollable list of item cards. */
        const val LIST: String = "subscriptions_list"

        /** Per-row tag prefix. Full tag = `"${ROW}_${item.id}"`. */
        const val ROW: String = "subscriptions_list_row"

        /** Extended FAB that opens the "Add" screen. */
        const val FAB: String = "subscriptions_list_fab"

        /** The monthly-cost hero header. */
        const val HERO: String = "subscriptions_list_hero"
    }

    /** Tags for `SubscriptionDetailScreen`. */
    object SubscriptionDetail {
        /** Root scaffold — always visible once composed. */
        const val SCAFFOLD: String = "subscription_detail_scaffold"

        /** Edit action in the top bar. */
        const val EDIT: String = "subscription_detail_edit"

        /** Delete action in the top bar. */
        const val DELETE: String = "subscription_detail_delete"

        /** Confirm button in the delete dialog. */
        const val DELETE_CONFIRM: String = "subscription_detail_delete_confirm"

        /** The "Mark paid" primary button. */
        const val MARK_PAID: String = "subscription_detail_mark_paid"
    }

    /** Tags for `AddOrEditSubscriptionScreen`. */
    object AddOrEditSubscription {
        /** Root scaffold. */
        const val SCAFFOLD: String = "subscription_form_scaffold"

        /** The name field. */
        const val NAME: String = "subscription_form_name"

        /** The bill/subscription toggle. */
        const val KIND: String = "subscription_form_kind"

        /** The amount field. */
        const val AMOUNT: String = "subscription_form_amount"

        /** The weekly/monthly/yearly cadence toggle. */
        const val CADENCE: String = "subscription_form_cadence"

        /** The next-due date field. */
        const val DUE: String = "subscription_form_due"

        /** The Save button. */
        const val SAVE: String = "subscription_form_save"
    }

    /** Tags for `MarkPaidScreen`. */
    object MarkPaid {
        /** Root scaffold. */
        const val SCAFFOLD: String = "pay_form_scaffold"

        /** The amount field. */
        const val AMOUNT: String = "pay_form_amount"

        /** The optional account picker. */
        const val ACCOUNT: String = "pay_form_account"

        /** The Mark-paid button. */
        const val SAVE: String = "pay_form_save"
    }
}
