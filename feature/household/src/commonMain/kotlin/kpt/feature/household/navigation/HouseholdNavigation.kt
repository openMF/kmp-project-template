/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
@file:Suppress("MatchingDeclarationName")

package kpt.feature.household.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.navigation
import kotlinx.serialization.Serializable
import kpt.core.base.ui.nav.FeatureDestination
import kpt.core.base.ui.nav.composableWithPushTransitions
import kpt.core.base.ui.nav.popBackStackSafely
import kpt.feature.household.ui.AddSharedExpenseScreen
import kpt.feature.household.ui.HouseholdHomeScreen
import kpt.feature.household.ui.MemberInviteScreen
import kpt.feature.household.ui.SyncSettingsScreen

/** Route for the entire Household graph — entry for [NavController.navigateToHousehold]. */
@Serializable
data object HouseholdGraphRoute

/** The household home — the graph's start destination. */
@Serializable
data object HouseholdHomeRoute

/** Add a shared expense. */
@Serializable
data object SharedExpenseAddRoute

/** Invite a member (shareable code). */
@Serializable
data object MemberInviteRoute

/** Cloud-sync settings + conflict resolution. */
@Serializable
data object SyncSettingsRoute

/** Entry point — jump into the household graph (e.g. from the Money tab / Home). */
fun NavController.navigateToHousehold(navOptions: NavOptions? = null) {
    navigate(route = HouseholdGraphRoute, navOptions = navOptions)
}

/**
 * Wires the self-contained household graph into a parent [NavGraphBuilder]. `@FeatureDestination`:
 * the KSP aggregator registers it in the generated feature registry with zero app-shell edit.
 */
@FeatureDestination
fun NavGraphBuilder.householdGraph(navController: NavController) {
    navigation<HouseholdGraphRoute>(startDestination = HouseholdHomeRoute) {
        composableWithPushTransitions<HouseholdHomeRoute> {
            HouseholdHomeScreen(
                onBackClick = { navController.popBackStackSafely() },
                onAddExpenseClick = { navController.navigate(SharedExpenseAddRoute) },
                onInviteClick = { navController.navigate(MemberInviteRoute) },
                onSyncClick = { navController.navigate(SyncSettingsRoute) },
            )
        }
        composableWithPushTransitions<SharedExpenseAddRoute> {
            AddSharedExpenseScreen(
                onBackClick = { navController.popBackStackSafely() },
                onSaved = { navController.popBackStackSafely() },
            )
        }
        composableWithPushTransitions<MemberInviteRoute> {
            MemberInviteScreen(onBackClick = { navController.popBackStackSafely() })
        }
        composableWithPushTransitions<SyncSettingsRoute> {
            SyncSettingsScreen(onBackClick = { navController.popBackStackSafely() })
        }
    }
}
