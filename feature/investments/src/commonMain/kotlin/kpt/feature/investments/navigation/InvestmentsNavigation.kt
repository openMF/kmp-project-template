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

package kpt.feature.investments.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.navigation
import androidx.navigation.toRoute
import kotlinx.serialization.Serializable
import kpt.core.base.ui.nav.FeatureDestination
import kpt.core.base.ui.nav.composableWithPushTransitions
import kpt.core.base.ui.nav.popBackStackSafely
import kpt.feature.investments.ui.AddOrEditHoldingScreen
import kpt.feature.investments.ui.AddWatchSymbolScreen
import kpt.feature.investments.ui.HoldingDetailScreen
import kpt.feature.investments.ui.PortfolioListScreen

/** Route for the entire Investments graph — entry for [NavController.navigateToInvestments]. */
@Serializable
data object InvestmentsGraphRoute

/** Portfolio list — the graph's start destination. */
@Serializable
data object PortfolioListRoute

/**
 * Route for one holding's detail.
 *
 * @property holdingId the holding to show.
 */
@Serializable
data class HoldingDetailRoute(val holdingId: String)

/**
 * Add-or-edit screen. `holdingId == null` means "create new"; non-null means "edit existing".
 *
 * @property holdingId the holding to edit, or null when adding.
 */
@Serializable
data class HoldingAddEditRoute(val holdingId: String? = null)

/** Add a symbol to the watchlist. */
@Serializable
data object WatchlistAddRoute

/** Entry point — jump into the investments graph (e.g. from the Money tab / Home). */
fun NavController.navigateToInvestments(navOptions: NavOptions? = null) {
    navigate(route = InvestmentsGraphRoute, navOptions = navOptions)
}

/**
 * Wires the self-contained investments graph into a parent [NavGraphBuilder]. `@FeatureDestination`:
 * the KSP aggregator registers it in the generated feature registry with zero app-shell edit.
 */
@FeatureDestination
fun NavGraphBuilder.investmentsGraph(navController: NavController) {
    navigation<InvestmentsGraphRoute>(startDestination = PortfolioListRoute) {
        composableWithPushTransitions<PortfolioListRoute> {
            PortfolioListScreen(
                onBackClick = { navController.popBackStackSafely() },
                onAddHoldingClick = { navController.navigate(HoldingAddEditRoute()) },
                onHoldingClick = { id -> navController.navigate(HoldingDetailRoute(id)) },
                onAddWatchClick = { navController.navigate(WatchlistAddRoute) },
            )
        }
        composableWithPushTransitions<HoldingDetailRoute> { entry ->
            val route = entry.toRoute<HoldingDetailRoute>()
            HoldingDetailScreen(
                holdingId = route.holdingId,
                onBackClick = { navController.popBackStackSafely() },
                onEditClick = { id -> navController.navigate(HoldingAddEditRoute(holdingId = id)) },
                onDeleted = { navController.popBackStackSafely() },
            )
        }
        composableWithPushTransitions<HoldingAddEditRoute> { entry ->
            val route = entry.toRoute<HoldingAddEditRoute>()
            AddOrEditHoldingScreen(
                holdingId = route.holdingId,
                onBackClick = { navController.popBackStackSafely() },
                onSaved = { navController.popBackStackSafely() },
            )
        }
        composableWithPushTransitions<WatchlistAddRoute> {
            AddWatchSymbolScreen(
                onBackClick = { navController.popBackStackSafely() },
                onSaved = { navController.popBackStackSafely() },
            )
        }
    }
}
