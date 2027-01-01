/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.goals.ui

/**
 * Append-only test-tag registry for the goals feature (Money Toolkit F3).
 *
 * Consumed by per-screen Compose UI tests in `feature/goals/src/commonTest/` and by the on-device
 * Maestro flow. APPEND-ONLY (RULE-KMP-COMPOSE-UITEST-001 CU-5): removing or renaming a string breaks
 * the test-side compile reference; add new tags at the bottom.
 */
object TestTags {

    /** Tags for `GoalsListScreen`. */
    object GoalsList {
        /** The scrollable list hosting the goal cards. */
        const val LIST: String = "goals_list"

        /** Per-row tag prefix. Full tag = `"${ROW}_${goal.id}"`. */
        const val ROW: String = "goals_list_row"

        /** Extended FAB that opens the "Add goal" screen. */
        const val FAB: String = "goals_list_fab"

        /** The total-saved hero header. */
        const val HERO: String = "goals_list_hero"

        /** Empty-state call-to-action ("Set your first goal"). */
        const val EMPTY_CTA: String = "goals_list_empty_cta"
    }

    /** Tags for `GoalDetailScreen`. */
    object GoalDetail {
        /** Root scaffold — always visible once composed. */
        const val SCAFFOLD: String = "goal_detail_scaffold"

        /** Edit action in the top bar. */
        const val EDIT: String = "goal_detail_edit"

        /** Delete action in the top bar. */
        const val DELETE: String = "goal_detail_delete"

        /** Confirm button in the delete-goal dialog. */
        const val DELETE_CONFIRM: String = "goal_detail_delete_confirm"

        /** The "Add contribution" primary button. */
        const val ADD_CONTRIBUTION: String = "goal_detail_add_contribution"
    }

    /** Tags for `AddOrEditGoalScreen`. */
    object AddOrEditGoal {
        /** Root scaffold — always visible once composed. */
        const val SCAFFOLD: String = "goal_form_scaffold"

        /** The goal-name field. */
        const val NAME: String = "goal_form_name"

        /** The target-amount field. */
        const val TARGET: String = "goal_form_target"

        /** The optional target-date field. */
        const val DATE: String = "goal_form_date"

        /** The Save button. */
        const val SAVE: String = "goal_form_save"
    }

    /** Tags for `AddContributionScreen`. */
    object AddContribution {
        /** Root scaffold — always visible once composed. */
        const val SCAFFOLD: String = "contribution_form_scaffold"

        /** The amount field. */
        const val AMOUNT: String = "contribution_form_amount"

        /** The optional account picker. */
        const val ACCOUNT: String = "contribution_form_account"

        /** The Add button. */
        const val SAVE: String = "contribution_form_save"
    }
}
