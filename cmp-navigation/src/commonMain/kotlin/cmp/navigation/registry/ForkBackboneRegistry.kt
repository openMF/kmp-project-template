/*
 * Copyright 2025 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package cmp.navigation.registry

import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import cmp.navigation.generated.resources.Res
import kotlinx.coroutines.launch
import kpt.core.base.platform.review.AppReviewManager
import kpt.core.base.ui.nav.popBackStackSafely
import kpt.core.datastore.prefs.AppReviewPromptStore
import kpt.core.platform.config.AppReviewConfig
import kpt.feature.accounts.navigation.navigateToAccounts
import kpt.feature.applock.navigateToSecurity
import kpt.feature.applock.securityDestination
import kpt.feature.bills.navigation.navigateToBills
import kpt.feature.calculators.navigation.navigateToAffordability
import kpt.feature.calculators.navigation.navigateToAmortization
import kpt.feature.calculators.navigation.navigateToLoanCalcWizard
import kpt.feature.calculators.navigation.navigateToLoanComparison
import kpt.feature.crypto.navigation.navigateToCrypto
import kpt.feature.currencyrates.navigation.navigateToCurrencyRates
import kpt.feature.currencyrates.navigation.navigateToRateHistory
import kpt.feature.debts.navigation.navigateToDebts
import kpt.feature.emicalculator.navigation.navigateToEmiCalculator
import kpt.feature.goals.navigation.navigateToGoals
import kpt.feature.home.demo.HomeDashboard
import kpt.feature.home.demo.ToolsNav
import kpt.feature.household.navigation.navigateToHousehold
import kpt.feature.insights.navigation.navigateToInsights
import kpt.feature.investments.navigation.navigateToInvestments
import kpt.feature.loans.navigation.navigateToLoans
import kpt.feature.macro.navigation.navigateToMacroGraph
import kpt.feature.profile.demo.ProfileDemoBody
import kpt.feature.rates.navigation.navigateToRates
import kpt.feature.security.navigation.navigateToSecurityCenter
import kpt.feature.settings.demo.SettingsBody
import kpt.feature.settings.developerToolsDestination
import kpt.feature.settings.licensesDestination
import kpt.feature.settings.navigateToLicenses
import kpt.feature.settings.navigateToSettings
import kpt.feature.settings.navigateToSyncAndDrafts
import kpt.feature.settings.notificationDestination
import kpt.feature.settings.settingsDestination
import kpt.feature.settings.syncAndDraftsDestination
import kpt.feature.subscriptions.navigation.navigateToSubscriptions
import kpt.feature.transactions.navigation.navigateToTransactions
import org.koin.compose.koinInject

/**
 * ForkBackboneRegistry — the FORK-OWNED white-label seam for the app **backbone** (the home-tab body and,
 * as forks grow, backbone module overrides).
 *
 * It is the home-body twin of [ForkFeatureRegistry] (which owns feature routes + DI). The template shell —
 * `feature/home`'s `HomeScreen` (top bar + settings) and the `cmp-navigation` navbar graph — carries ZERO
 * demo imports and simply renders whatever body this seam provides. A fork swaps its dashboard by editing
 * THIS ONE file, never the template shell. Ownership: `owner: fork` in customization-surface.yaml, so a
 * template sync full-copies the shell while this file (and its body) survives.
 *
 * S5 heal (epic pure-white-label-store5-network, T7): the 12 hardcoded `navigateToX` demo lambdas used to
 * thread through FIVE template layers (AuthenticatedNavigation → navbarGraph → navbarScreen → homeGraph →
 * HomeScreen) just to reach the fork-owned [HomeDashboard]. They now live here, in one fork-owned place —
 * the shell only forwards an opaque `homeBody`.
 */
object ForkBackboneRegistry {
    /**
     * The home tab's body. `HomeScreen` renders this inside its framework-owned Scaffold. The template
     * default is the demo Money-Toolkit dashboard wired to its feature destinations; `customizer --clean`
     * strips the fenced block below, leaving `{ }` — an empty backbone body for the fork to fill.
     */
    val homeBody: @Composable (NavController) -> Unit = { navController ->
        // showcase:begin — default demo dashboard body. Replace with your fork's home content.
        HomeDashboard(
            onNavigateToAccounts = { navController.navigateToAccounts() },
            onNavigateToLoans = { navController.navigateToLoans() },
            onNavigateToBills = { navController.navigateToBills() },
            onNavigateToRates = { navController.navigateToRates() },
            onNavigateToExchangeRates = { navController.navigateToCurrencyRates() },
            toolsNav = ToolsNav(
                onNavigateToTransactions = { navController.navigateToTransactions() },
                onNavigateToGoals = { navController.navigateToGoals() },
                onNavigateToDebts = { navController.navigateToDebts() },
                onNavigateToSubscriptions = { navController.navigateToSubscriptions() },
                onNavigateToInvestments = { navController.navigateToInvestments() },
                onNavigateToInsights = { navController.navigateToInsights() },
                onNavigateToHousehold = { navController.navigateToHousehold() },
                onNavigateToSecurityCenter = { navController.navigateToSecurityCenter() },
                onNavigateToEmi = { navController.navigateToEmiCalculator() },
                onNavigateToAffordability = { navController.navigateToAffordability() },
                onNavigateToAmortization = { navController.navigateToAmortization() },
                onNavigateToLoanComparison = { navController.navigateToLoanComparison() },
                onNavigateToLoanCalcWizard = { navController.navigateToLoanCalcWizard() },
                onNavigateToExchangeRates = { navController.navigateToCurrencyRates() },
                onNavigateToRateHistory = { navController.navigateToRateHistory() },
                onNavigateToMacro = { navController.navigateToMacroGraph() },
                onNavigateToCrypto = { navController.navigateToCrypto() },
            ),
        )
        // showcase:end
    }

    /**
     * The settings tab's INNER content. The template-owned `SettingsScreen` shell (via
     * `settingsDestination`) forwards this opaque seam; the fork owns this body. It wires the
     * back / sync-and-drafts / dev-menu callbacks into the demo [SettingsBody], so the
     * merge-owned shell carries no `kpt.feature.settings.*` content wiring. `customizer --clean`
     * strips the fenced block, leaving `{ }` for the fork to fill (mirrors `homeBody`). WS01 / AC7.
     */
    val settingsBody: @Composable (NavController) -> Unit = { navController ->
        // showcase:begin — default demo settings body. Replace with your fork's settings content.
        val reviewManager = koinInject<AppReviewManager>()
        val promptStore = koinInject<AppReviewPromptStore>()
        val scope = rememberCoroutineScope()
        SettingsBody(
            onBackClick = { navController.popBackStackSafely() },
            onSyncAndDraftsClick = { navController.navigateToSyncAndDrafts() },
            onLicensesClick = { navController.navigateToLicenses() },
            onAppLockClick = { navController.navigateToSecurity() },
            devMenuEntries = ForkShowcaseRegistry.devSettingsEntries(navController),
            // Null hides the "Rate this app" row. Two independent reasons to hide it: the fork
            // switched the feature off in app-profile, or this target can reach no review at all
            // (no native flow AND no configured store listing) — where a row would be a dead button.
            //
            // `promptForReview()` and NOT `AppReviewConfig.shouldPromptForReview(...)`: the
            // thresholds gate a prompt the APP decides to raise. This one the user asked for by
            // tapping, and refusing it because they are a day short of `min_days_since_install`
            // would be exactly that dead button. The native flow is OS-throttled either way.
            onRateAppClick = if (AppReviewConfig.ENABLED && reviewManager.canRequestReview) {
                {
                    scope.launch {
                        reviewManager.promptForReview()
                        // Starts the cooldown for the AUTOMATIC prompt too. Without this the two
                        // paths do not know about each other: someone who rates from here could be
                        // asked again unprompted on the next launch — the exact repetition the
                        // cooldown exists to prevent.
                        promptStore.recordPromptShown()
                    }
                }
            } else {
                null
            },
        )
        // showcase:end
    }

    /**
     * The profile tab's INNER content. `ProfileScreen` (the template shell) forwards this opaque
     * seam so the shell carries no `kpt.feature.profile.*` content imports; the fork owns this body.
     * `customizer --clean` strips the fenced block, leaving `{ }` for the fork to fill (mirrors
     * `homeBody`). WS01 / AC7.
     */
    val profileBody: @Composable (NavController) -> Unit = { _ ->
        // showcase:begin — default demo profile body. Replace with your fork's profile content.
        ProfileDemoBody()
        // showcase:end
    }

    /**
     * Route the authenticated navbar to the Settings backbone. Kept here so the
     * merge-owned `AuthenticatedNavigation.kt` shell carries no `kpt.feature.*`
     * imports (mirrors the `homeBody` seam pattern).
     */
    val navigateToSettings: (NavController) -> Unit = { it.navigateToSettings() }

    /**
     * Backbone (framework) nav destinations — settings, notification, sync-and-drafts.
     * The showcase dev entries hang off the generic `devMenuEntries` slot from
     * [ForkShowcaseRegistry.devSettingsEntries]; a `--clean` fork drops to `emptyList()`
     * and the Settings dev menu hides.
     */
    val backboneDestinations: NavGraphBuilder.(NavController) -> Unit = { navController ->
        notificationDestination(onBackClick = { navController.popBackStackSafely() })
        syncAndDraftsDestination(onBackClick = { navController.popBackStackSafely() })
        // Debug-only Developer tools (raw-SQL maintenance + Fineract sandbox); the dev menu is its only door.
        developerToolsDestination(onBackClick = { navController.popBackStackSafely() })
        securityDestination(onBackClick = { navController.popBackStackSafely() })
        // Third-party licence notices. The list is exported into this module's resources on every build
        // (cmp-navigation/build.gradle.kts → exportLibraryDefinitions); keep this destination reachable.
        licensesDestination(
            librariesJson = { Res.readBytes("files/aboutlibraries.json").decodeToString() },
            onBackClick = { navController.popBackStackSafely() },
        )
        // Settings inner content flows through the fork-owned `settingsBody` seam (WS01 / AC7); the
        // template `settingsDestination` shell forwards this opaque body, carrying no demo wiring.
        settingsDestination(settingsBody = { ForkBackboneRegistry.settingsBody(navController) })
    }
}
