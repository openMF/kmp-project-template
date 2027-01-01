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

package kpt.feature.subscriptions.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.navigation
import androidx.navigation.toRoute
import kotlinx.serialization.Serializable
import kpt.core.base.ui.nav.FeatureDestination
import kpt.core.base.ui.nav.composableWithPushTransitions
import kpt.core.base.ui.nav.popBackStackSafely
import kpt.feature.subscriptions.ui.AddOrEditSubscriptionScreen
import kpt.feature.subscriptions.ui.MarkPaidScreen
import kpt.feature.subscriptions.ui.SubscriptionDetailScreen
import kpt.feature.subscriptions.ui.SubscriptionsListScreen

/** Route for the entire Subscriptions graph — entry for [NavController.navigateToSubscriptions]. */
@Serializable
data object SubscriptionsGraphRoute

/** Bills & subscriptions list — the graph's start destination. */
@Serializable
data object SubscriptionsListRoute

/**
 * Route for one item's detail.
 *
 * @property subscriptionId the item to show.
 */
@Serializable
data class SubscriptionDetailRoute(val subscriptionId: String)

/**
 * Add-or-edit screen. `subscriptionId == null` means "create new"; non-null means "edit existing".
 *
 * @property subscriptionId the item to edit, or null when adding.
 */
@Serializable
data class SubscriptionAddEditRoute(val subscriptionId: String? = null)

/**
 * Mark an item paid.
 *
 * @property subscriptionId the item being paid.
 */
@Serializable
data class SubscriptionPayRoute(val subscriptionId: String)

/** Entry point — jump into the subscriptions graph (e.g. from the Money tab / Home). */
fun NavController.navigateToSubscriptions(navOptions: NavOptions? = null) {
    navigate(route = SubscriptionsGraphRoute, navOptions = navOptions)
}

/**
 * Wires the self-contained subscriptions graph into a parent [NavGraphBuilder]. `@FeatureDestination`:
 * the KSP aggregator registers it in the generated feature registry with zero app-shell edit.
 */
@FeatureDestination
fun NavGraphBuilder.subscriptionsGraph(navController: NavController) {
    navigation<SubscriptionsGraphRoute>(startDestination = SubscriptionsListRoute) {
        composableWithPushTransitions<SubscriptionsListRoute> {
            SubscriptionsListScreen(
                onBackClick = { navController.popBackStackSafely() },
                onAddClick = { navController.navigate(SubscriptionAddEditRoute()) },
                onItemClick = { id -> navController.navigate(SubscriptionDetailRoute(id)) },
            )
        }
        composableWithPushTransitions<SubscriptionDetailRoute> { entry ->
            val route = entry.toRoute<SubscriptionDetailRoute>()
            SubscriptionDetailScreen(
                subscriptionId = route.subscriptionId,
                onBackClick = { navController.popBackStackSafely() },
                onEditClick = { id -> navController.navigate(SubscriptionAddEditRoute(subscriptionId = id)) },
                onMarkPaidClick = { id -> navController.navigate(SubscriptionPayRoute(subscriptionId = id)) },
                onDeleted = { navController.popBackStackSafely() },
            )
        }
        composableWithPushTransitions<SubscriptionAddEditRoute> { entry ->
            val route = entry.toRoute<SubscriptionAddEditRoute>()
            AddOrEditSubscriptionScreen(
                subscriptionId = route.subscriptionId,
                onBackClick = { navController.popBackStackSafely() },
                onSaved = { navController.popBackStackSafely() },
            )
        }
        composableWithPushTransitions<SubscriptionPayRoute> { entry ->
            val route = entry.toRoute<SubscriptionPayRoute>()
            MarkPaidScreen(
                subscriptionId = route.subscriptionId,
                onBackClick = { navController.popBackStackSafely() },
                onSaved = { navController.popBackStackSafely() },
            )
        }
    }
}
