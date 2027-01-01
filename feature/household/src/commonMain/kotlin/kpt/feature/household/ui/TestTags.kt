/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.household.ui

/**
 * Append-only test-tag registry for the household feature (Money Toolkit F8). Consumed by per-screen
 * Compose UI tests + the Maestro flow. APPEND-ONLY (RULE-KMP-COMPOSE-UITEST-001 CU-5).
 */
object TestTags {

    /** Tags for `HouseholdHomeScreen`. */
    object Home {
        /** Root scaffold. */
        const val SCAFFOLD: String = "household_home_scaffold"

        /** The scrollable content list. */
        const val LIST: String = "household_home_list"

        /** The sync-status chip (opens sync settings). */
        const val SYNC_CHIP: String = "household_home_sync_chip"

        /** The "Add shared expense" FAB. */
        const val FAB: String = "household_home_fab"

        /** The "Invite member" button. */
        const val INVITE: String = "household_invite"

        /** The "Create household" button (empty state). */
        const val CREATE: String = "household_home_create"
    }

    /** Tags for `AddSharedExpenseScreen`. */
    object AddSharedExpense {
        /** Root scaffold. */
        const val SCAFFOLD: String = "shared_expense_scaffold"

        /** The amount field. */
        const val AMOUNT: String = "shared_expense_amount"

        /** The description field. */
        const val DESCRIPTION: String = "shared_expense_description"

        /** The paid-by dropdown. */
        const val PAID_BY: String = "shared_expense_paidby"

        /** The split segmented toggle. */
        const val SPLIT: String = "shared_expense_split"

        /** The Save button. */
        const val SAVE: String = "shared_expense_save"
    }

    /** Tags for `MemberInviteScreen`. */
    object MemberInvite {
        /** Root scaffold. */
        const val SCAFFOLD: String = "member_invite_scaffold"

        /** The invite-code hero + share control. */
        const val CODE: String = "member_invite_code"

        /** The "add a member" control (demo join simulation). */
        const val ADD_MEMBER: String = "member_invite_add"
    }

    /** Tags for `SyncSettingsScreen`. */
    object SyncSettings {
        /** Root scaffold. */
        const val SCAFFOLD: String = "sync_settings_scaffold"

        /** The cloud-sync switch. */
        const val TOGGLE: String = "sync_toggle"

        /** The "Sync now" button. */
        const val SYNC_NOW: String = "sync_now"

        /** Per-conflict row tag prefix. Full tag = `"${CONFLICT}_${expenseId}"`. */
        const val CONFLICT: String = "sync_conflict"

        /** The "Done" button. */
        const val DONE: String = "sync_settings_done"
    }
}
