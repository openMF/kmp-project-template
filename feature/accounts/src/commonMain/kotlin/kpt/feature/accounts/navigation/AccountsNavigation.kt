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

package kpt.feature.accounts.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.navigation
import androidx.navigation.toRoute
import kotlinx.serialization.Serializable
import kpt.core.base.ui.nav.FeatureDestination
import kpt.core.base.ui.nav.composableWithPushTransitions
import kpt.core.base.ui.nav.popBackStackSafely
import kpt.feature.accounts.ui.AccountDetailScreen
import kpt.feature.accounts.ui.AccountsListScreen
import kpt.feature.accounts.ui.AddOrEditAccountScreen

/** Route for the entire Accounts graph — entry for [NavController.navigateToAccounts]. */
@Serializable
data object AccountsGraphRoute

/** Accounts list — the graph's start destination. */
@Serializable
data object AccountsListRoute

/**
 * Route for one account's detail.
 *
 * @property accountId the account to show.
 */
@Serializable
data class AccountDetailRoute(val accountId: String)

/**
 * Add-or-edit screen. `accountId == null` means "create new"; non-null means "edit existing".
 *
 * @property accountId the account to edit, or null when adding.
 */
@Serializable
data class AccountAddEditRoute(val accountId: String? = null)

/** Entry point — jump into the accounts graph (e.g. from the Home net-worth card or the Money tab). */
fun NavController.navigateToAccounts(navOptions: NavOptions? = null) {
    navigate(route = AccountsGraphRoute, navOptions = navOptions)
}

/**
 * Wires the self-contained accounts graph into a parent [NavGraphBuilder]. `@FeatureDestination`:
 * the KSP aggregator registers it in the generated feature registry with zero app-shell edit — the
 * annotate-and-done ergonomic, since accounts has no cross-feature navigation.
 */
@FeatureDestination
fun NavGraphBuilder.accountsGraph(navController: NavController) {
    navigation<AccountsGraphRoute>(startDestination = AccountsListRoute) {
        composableWithPushTransitions<AccountsListRoute> {
            AccountsListScreen(
                onBackClick = { navController.popBackStackSafely() },
                onAddAccountClick = { navController.navigate(AccountAddEditRoute()) },
                onAccountClick = { accountId -> navController.navigate(AccountDetailRoute(accountId)) },
            )
        }
        composableWithPushTransitions<AccountDetailRoute> { entry ->
            val route = entry.toRoute<AccountDetailRoute>()
            AccountDetailScreen(
                accountId = route.accountId,
                onBackClick = { navController.popBackStackSafely() },
                onEditClick = { accountId -> navController.navigate(AccountAddEditRoute(accountId = accountId)) },
                onDeleted = { navController.popBackStackSafely() },
            )
        }
        composableWithPushTransitions<AccountAddEditRoute> { entry ->
            val route = entry.toRoute<AccountAddEditRoute>()
            AddOrEditAccountScreen(
                accountId = route.accountId,
                onBackClick = { navController.popBackStackSafely() },
                onSaved = { navController.popBackStackSafely() },
            )
        }
    }
}
