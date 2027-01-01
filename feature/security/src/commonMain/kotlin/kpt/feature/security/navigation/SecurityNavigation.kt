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

package kpt.feature.security.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.navigation
import kotlinx.serialization.Serializable
import kpt.core.base.ui.nav.FeatureDestination
import kpt.core.base.ui.nav.composableWithPushTransitions
import kpt.core.base.ui.nav.popBackStackSafely
import kpt.feature.applock.navigateToSecurity
import kpt.feature.security.ui.AddDocumentScreen
import kpt.feature.security.ui.DocumentVaultScreen
import kpt.feature.security.ui.SecurityHomeScreen

/** Route for the entire Security graph — entry for [NavController.navigateToSecurityCenter]. */
@Serializable
data object SecurityGraphRoute

/** The security home — the graph's start destination. */
@Serializable
data object SecurityHomeRoute

/** The document vault list. */
@Serializable
data object DocumentVaultRoute

/** Add a document to the vault. */
@Serializable
data object DocumentAddRoute

/** Entry point — jump into the security graph (e.g. from the Money tab / Home). */
fun NavController.navigateToSecurityCenter(navOptions: NavOptions? = null) {
    navigate(route = SecurityGraphRoute, navOptions = navOptions)
}

/**
 * Wires the self-contained security graph into a parent [NavGraphBuilder]. `@FeatureDestination`:
 * the KSP aggregator registers it with zero app-shell edit. The app-lock row delegates to the EXISTING
 * app-lock feature ([navigateToSecurity]) rather than duplicating the passcode / biometric setup (F9).
 */
@FeatureDestination
fun NavGraphBuilder.securityCenterGraph(navController: NavController) {
    navigation<SecurityGraphRoute>(startDestination = SecurityHomeRoute) {
        composableWithPushTransitions<SecurityHomeRoute> {
            SecurityHomeScreen(
                onBackClick = { navController.popBackStackSafely() },
                onAppLockClick = { navController.navigateToSecurity() },
                onVaultClick = { navController.navigate(DocumentVaultRoute) },
            )
        }
        composableWithPushTransitions<DocumentVaultRoute> {
            DocumentVaultScreen(
                onBackClick = { navController.popBackStackSafely() },
                onAddClick = { navController.navigate(DocumentAddRoute) },
            )
        }
        composableWithPushTransitions<DocumentAddRoute> {
            AddDocumentScreen(
                onBackClick = { navController.popBackStackSafely() },
                onSaved = { navController.popBackStackSafely() },
            )
        }
    }
}
