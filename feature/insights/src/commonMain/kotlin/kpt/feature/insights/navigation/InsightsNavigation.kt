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

package kpt.feature.insights.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.navigation
import androidx.navigation.toRoute
import kotlinx.serialization.Serializable
import kpt.core.base.ui.nav.FeatureDestination
import kpt.core.base.ui.nav.composableWithPushTransitions
import kpt.core.base.ui.nav.popBackStackSafely
import kpt.core.model.insights.InsightsPeriod
import kpt.feature.insights.ui.CashflowTrendScreen
import kpt.feature.insights.ui.InsightsOverviewScreen
import kpt.feature.insights.ui.ReportExportScreen
import kpt.feature.insights.ui.SpendingByCategoryScreen

/** Route for the entire Insights graph — entry for [NavController.navigateToInsights]. */
@Serializable
data object InsightsGraphRoute

/** The analytics overview — the graph's start destination. */
@Serializable
data object InsightsOverviewRoute

/**
 * Spending-by-category drill-down, scoped to a period.
 *
 * @property period the analytics period the overview was showing when the user drilled in.
 */
@Serializable
data class SpendingByCategoryRoute(val period: InsightsPeriod)

/**
 * Cash-flow drill-down, scoped to a period.
 *
 * @property period the analytics period carried from the overview.
 */
@Serializable
data class CashflowTrendRoute(val period: InsightsPeriod)

/**
 * Report export, pre-selected to a period.
 *
 * @property period the analytics period carried from the overview.
 */
@Serializable
data class ReportExportRoute(val period: InsightsPeriod)

/** Entry point — jump into the insights graph (e.g. from the Money tab / Home). */
fun NavController.navigateToInsights(navOptions: NavOptions? = null) {
    navigate(route = InsightsGraphRoute, navOptions = navOptions)
}

/**
 * Wires the self-contained insights graph into a parent [NavGraphBuilder]. `@FeatureDestination`:
 * the KSP aggregator registers it in the generated feature registry with zero app-shell edit.
 */
@FeatureDestination
fun NavGraphBuilder.insightsGraph(navController: NavController) {
    navigation<InsightsGraphRoute>(startDestination = InsightsOverviewRoute) {
        composableWithPushTransitions<InsightsOverviewRoute> {
            InsightsOverviewScreen(
                onBackClick = { navController.popBackStackSafely() },
                onCategoriesClick = { period -> navController.navigate(SpendingByCategoryRoute(period)) },
                onNetWorthClick = { period -> navController.navigate(CashflowTrendRoute(period)) },
                onExportClick = { period -> navController.navigate(ReportExportRoute(period)) },
            )
        }
        composableWithPushTransitions<SpendingByCategoryRoute> { entry ->
            val route = entry.toRoute<SpendingByCategoryRoute>()
            SpendingByCategoryScreen(
                period = route.period,
                onBackClick = { navController.popBackStackSafely() },
            )
        }
        composableWithPushTransitions<CashflowTrendRoute> { entry ->
            val route = entry.toRoute<CashflowTrendRoute>()
            CashflowTrendScreen(
                period = route.period,
                onBackClick = { navController.popBackStackSafely() },
            )
        }
        composableWithPushTransitions<ReportExportRoute> { entry ->
            val route = entry.toRoute<ReportExportRoute>()
            ReportExportScreen(
                period = route.period,
                onBackClick = { navController.popBackStackSafely() },
                onExported = { navController.popBackStackSafely() },
            )
        }
    }
}
