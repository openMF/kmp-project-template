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

package kpt.feature.transactions.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.navigation
import androidx.navigation.toRoute
import kotlinx.serialization.Serializable
import kpt.core.base.ui.nav.FeatureDestination
import kpt.core.base.ui.nav.composableWithPushTransitions
import kpt.core.base.ui.nav.popBackStackSafely
import kpt.feature.transactions.ui.AddOrEditTransactionScreen
import kpt.feature.transactions.ui.BudgetsScreen
import kpt.feature.transactions.ui.EditBudgetScreen
import kpt.feature.transactions.ui.TransactionDetailScreen
import kpt.feature.transactions.ui.TransactionsListScreen

/** Route for the entire Transactions graph — entry for [NavController.navigateToTransactions]. */
@Serializable
data object TransactionsGraphRoute

/** Transactions list — the graph's start destination. */
@Serializable
data object TransactionsListRoute

/**
 * Route for one transaction's detail.
 *
 * @property transactionId the transaction to show.
 */
@Serializable
data class TransactionDetailRoute(val transactionId: String)

/**
 * Add-or-edit screen. `transactionId == null` means "create new"; non-null means "edit existing".
 *
 * @property transactionId the transaction to edit, or null when adding.
 */
@Serializable
data class TransactionAddEditRoute(val transactionId: String? = null)

/** Budgets overview — this month's per-category spend-vs-budget. */
@Serializable
data object BudgetsRoute

/**
 * Set-or-edit a category's monthly budget. `category == null` opens the picker for a new budget;
 * a [TransactionCategory][kpt.core.model.ledger.TransactionCategory] name pre-selects + locks it.
 *
 * @property category the category name to edit, or null when setting a new budget.
 */
@Serializable
data class BudgetEditRoute(val category: String? = null)

/** Entry point — jump into the transactions graph (e.g. from the Money tab). */
fun NavController.navigateToTransactions(navOptions: NavOptions? = null) {
    navigate(route = TransactionsGraphRoute, navOptions = navOptions)
}

/**
 * Wires the self-contained transactions graph into a parent [NavGraphBuilder]. `@FeatureDestination`:
 * the KSP aggregator registers it in the generated feature registry with zero app-shell edit — the
 * annotate-and-done ergonomic. The budgets overview lives in the same graph (reached from the list's
 * top-bar action), so the whole Transactions & budgets feature is one navigation unit.
 */
@FeatureDestination
fun NavGraphBuilder.transactionsGraph(navController: NavController) {
    navigation<TransactionsGraphRoute>(startDestination = TransactionsListRoute) {
        composableWithPushTransitions<TransactionsListRoute> {
            TransactionsListScreen(
                onBackClick = { navController.popBackStackSafely() },
                onAddTransactionClick = { navController.navigate(TransactionAddEditRoute()) },
                onTransactionClick = { id -> navController.navigate(TransactionDetailRoute(id)) },
                onBudgetsClick = { navController.navigate(BudgetsRoute) },
            )
        }
        composableWithPushTransitions<TransactionDetailRoute> { entry ->
            val route = entry.toRoute<TransactionDetailRoute>()
            TransactionDetailScreen(
                transactionId = route.transactionId,
                onBackClick = { navController.popBackStackSafely() },
                onEditClick = { id -> navController.navigate(TransactionAddEditRoute(transactionId = id)) },
                onDeleted = { navController.popBackStackSafely() },
            )
        }
        composableWithPushTransitions<TransactionAddEditRoute> { entry ->
            val route = entry.toRoute<TransactionAddEditRoute>()
            AddOrEditTransactionScreen(
                transactionId = route.transactionId,
                onBackClick = { navController.popBackStackSafely() },
                onSaved = { navController.popBackStackSafely() },
            )
        }
        composableWithPushTransitions<BudgetsRoute> {
            BudgetsScreen(
                onBackClick = { navController.popBackStackSafely() },
                onSetBudgetClick = { navController.navigate(BudgetEditRoute()) },
                onBudgetClick = { category -> navController.navigate(BudgetEditRoute(category = category)) },
            )
        }
        composableWithPushTransitions<BudgetEditRoute> { entry ->
            val route = entry.toRoute<BudgetEditRoute>()
            EditBudgetScreen(
                categoryName = route.category,
                onBackClick = { navController.popBackStackSafely() },
                onSaved = { navController.popBackStackSafely() },
            )
        }
    }
}
