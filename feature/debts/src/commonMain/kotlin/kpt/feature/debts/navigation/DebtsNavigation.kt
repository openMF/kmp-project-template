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

package kpt.feature.debts.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.navigation
import androidx.navigation.toRoute
import kotlinx.serialization.Serializable
import kpt.core.base.ui.nav.FeatureDestination
import kpt.core.base.ui.nav.composableWithPushTransitions
import kpt.core.base.ui.nav.popBackStackSafely
import kpt.feature.debts.ui.AddOrEditDebtScreen
import kpt.feature.debts.ui.AddPaymentScreen
import kpt.feature.debts.ui.DebtDetailScreen
import kpt.feature.debts.ui.DebtsListScreen

/** Route for the entire Debts graph — entry for [NavController.navigateToDebts]. */
@Serializable
data object DebtsGraphRoute

/** Debts list — the graph's start destination. */
@Serializable
data object DebtsListRoute

/**
 * Route for one debt's detail.
 *
 * @property debtId the debt to show.
 */
@Serializable
data class DebtDetailRoute(val debtId: String)

/**
 * Add-or-edit screen. `debtId == null` means "create new"; non-null means "edit existing".
 *
 * @property debtId the debt to edit, or null when adding.
 */
@Serializable
data class DebtAddEditRoute(val debtId: String? = null)

/**
 * Log a payment toward a debt.
 *
 * @property debtId the debt being paid down.
 */
@Serializable
data class PaymentAddRoute(val debtId: String)

/** Entry point — jump into the debts graph (e.g. from the Money tab / Home). */
fun NavController.navigateToDebts(navOptions: NavOptions? = null) {
    navigate(route = DebtsGraphRoute, navOptions = navOptions)
}

/**
 * Wires the self-contained debts graph into a parent [NavGraphBuilder]. `@FeatureDestination`: the
 * KSP aggregator registers it in the generated feature registry with zero app-shell edit.
 */
@FeatureDestination
fun NavGraphBuilder.debtsGraph(navController: NavController) {
    navigation<DebtsGraphRoute>(startDestination = DebtsListRoute) {
        composableWithPushTransitions<DebtsListRoute> {
            DebtsListScreen(
                onBackClick = { navController.popBackStackSafely() },
                onAddDebtClick = { navController.navigate(DebtAddEditRoute()) },
                onDebtClick = { id -> navController.navigate(DebtDetailRoute(id)) },
            )
        }
        composableWithPushTransitions<DebtDetailRoute> { entry ->
            val route = entry.toRoute<DebtDetailRoute>()
            DebtDetailScreen(
                debtId = route.debtId,
                onBackClick = { navController.popBackStackSafely() },
                onEditClick = { id -> navController.navigate(DebtAddEditRoute(debtId = id)) },
                onAddPaymentClick = { id -> navController.navigate(PaymentAddRoute(debtId = id)) },
                onDeleted = { navController.popBackStackSafely() },
            )
        }
        composableWithPushTransitions<DebtAddEditRoute> { entry ->
            val route = entry.toRoute<DebtAddEditRoute>()
            AddOrEditDebtScreen(
                debtId = route.debtId,
                onBackClick = { navController.popBackStackSafely() },
                onSaved = { navController.popBackStackSafely() },
            )
        }
        composableWithPushTransitions<PaymentAddRoute> { entry ->
            val route = entry.toRoute<PaymentAddRoute>()
            AddPaymentScreen(
                debtId = route.debtId,
                onBackClick = { navController.popBackStackSafely() },
                onSaved = { navController.popBackStackSafely() },
            )
        }
    }
}
