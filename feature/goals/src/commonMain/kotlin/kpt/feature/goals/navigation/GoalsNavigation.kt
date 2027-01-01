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

package kpt.feature.goals.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.navigation
import androidx.navigation.toRoute
import kotlinx.serialization.Serializable
import kpt.core.base.ui.nav.FeatureDestination
import kpt.core.base.ui.nav.composableWithPushTransitions
import kpt.core.base.ui.nav.popBackStackSafely
import kpt.feature.goals.ui.AddContributionScreen
import kpt.feature.goals.ui.AddOrEditGoalScreen
import kpt.feature.goals.ui.GoalDetailScreen
import kpt.feature.goals.ui.GoalsListScreen

/** Route for the entire Goals graph — entry for [NavController.navigateToGoals]. */
@Serializable
data object GoalsGraphRoute

/** Goals list — the graph's start destination. */
@Serializable
data object GoalsListRoute

/**
 * Route for one goal's detail.
 *
 * @property goalId the goal to show.
 */
@Serializable
data class GoalDetailRoute(val goalId: String)

/**
 * Add-or-edit screen. `goalId == null` means "create new"; non-null means "edit existing".
 *
 * @property goalId the goal to edit, or null when adding.
 */
@Serializable
data class GoalAddEditRoute(val goalId: String? = null)

/**
 * Log a contribution toward a goal.
 *
 * @property goalId the goal being contributed to.
 */
@Serializable
data class ContributionAddRoute(val goalId: String)

/** Entry point — jump into the goals graph (e.g. from the Money tab / Home). */
fun NavController.navigateToGoals(navOptions: NavOptions? = null) {
    navigate(route = GoalsGraphRoute, navOptions = navOptions)
}

/**
 * Wires the self-contained goals graph into a parent [NavGraphBuilder]. `@FeatureDestination`: the
 * KSP aggregator registers it in the generated feature registry with zero app-shell edit — the
 * annotate-and-done ergonomic.
 */
@FeatureDestination
fun NavGraphBuilder.goalsGraph(navController: NavController) {
    navigation<GoalsGraphRoute>(startDestination = GoalsListRoute) {
        composableWithPushTransitions<GoalsListRoute> {
            GoalsListScreen(
                onBackClick = { navController.popBackStackSafely() },
                onAddGoalClick = { navController.navigate(GoalAddEditRoute()) },
                onGoalClick = { id -> navController.navigate(GoalDetailRoute(id)) },
            )
        }
        composableWithPushTransitions<GoalDetailRoute> { entry ->
            val route = entry.toRoute<GoalDetailRoute>()
            GoalDetailScreen(
                goalId = route.goalId,
                onBackClick = { navController.popBackStackSafely() },
                onEditClick = { id -> navController.navigate(GoalAddEditRoute(goalId = id)) },
                onAddContributionClick = { id -> navController.navigate(ContributionAddRoute(goalId = id)) },
                onDeleted = { navController.popBackStackSafely() },
            )
        }
        composableWithPushTransitions<GoalAddEditRoute> { entry ->
            val route = entry.toRoute<GoalAddEditRoute>()
            AddOrEditGoalScreen(
                goalId = route.goalId,
                onBackClick = { navController.popBackStackSafely() },
                onSaved = { navController.popBackStackSafely() },
            )
        }
        composableWithPushTransitions<ContributionAddRoute> { entry ->
            val route = entry.toRoute<ContributionAddRoute>()
            AddContributionScreen(
                goalId = route.goalId,
                onBackClick = { navController.popBackStackSafely() },
                onSaved = { navController.popBackStackSafely() },
            )
        }
    }
}
