/*
 * Copyright 2025 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.settings

import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import kotlinx.serialization.Serializable
import kpt.core.base.store.infra.DraftRecord
import kpt.core.base.ui.nav.composableWithPushTransitions

/** Route for the settings screen. */
@Serializable
data object SettingsRoute

/** Route for notification settings. */
@Serializable
data object NotificationRoute

/** Route for the sync-and-drafts screen — pending writes and saved drafts. */
@Serializable
data object SyncAndDraftsRoute

/** Route for the third-party licence notices. */
@Serializable
data object LicensesRoute

/**
 * Navigates to settings.
 *
 * @param navOptions optional nav options.
 */
fun NavController.navigateToSettings(navOptions: NavOptions? = null) = navigate(SettingsRoute, navOptions)

/**
 * Navigates to notification settings.
 *
 * @param navOptions optional nav options.
 */
fun NavController.navigateToNotification(navOptions: NavOptions? = null) = navigate(NotificationRoute, navOptions)

/**
 * Navigates to the sync-and-drafts screen.
 *
 * @param navOptions optional nav options.
 */
fun NavController.navigateToSyncAndDrafts(navOptions: NavOptions? = null) = navigate(SyncAndDraftsRoute, navOptions)

/**
 * The settings backbone destination. [settingsBody] is the fork-owned inner content (default supplied by
 * `cmp-navigation`'s `ForkBackboneRegistry.settingsBody`, which wires the back / sync-and-drafts / dev-menu
 * callbacks into the demo body); this template graph forwards the opaque body. (WS01 base-feature seam,
 * epic AC7 — mirrors the `home` shell/seam split.)
 */
fun NavGraphBuilder.settingsDestination(settingsBody: @Composable () -> Unit = {}) {
    composableWithPushTransitions<SettingsRoute> {
        settingsBody()
    }
}

/**
 * Registers the notification-settings destination.
 *
 * @param onBackClick invoked to leave the screen.
 */
fun NavGraphBuilder.notificationDestination(onBackClick: () -> Unit) {
    composableWithPushTransitions<NotificationRoute> {
        NotificationScreen(
            onBackClick = onBackClick,
        )
    }
}

/**
 * Registers the sync-and-drafts destination.
 *
 * @param onBackClick invoked to leave the screen.
 */
/**
 * [draftExtras] lets the app name its drafts and reopen their forms (`DraftRowExtras`): called once
 * per screen, it returns the per-row lookup. Default = the template's raw form-key rows.
 */
fun NavGraphBuilder.syncAndDraftsDestination(
    onBackClick: () -> Unit,
    draftExtras: @Composable () -> (DraftRecord) -> DraftRowExtras? = { { null } },
) {
    composableWithPushTransitions<SyncAndDraftsRoute> {
        SyncAndDraftsScreen(
            onBackClick = onBackClick,
            draftExtras = draftExtras,
        )
    }
}

/** Navigates to the third-party licence notices. */
/** Settings → Developer tools (debug builds only; reached from the dev menu). */
@Serializable
data object DeveloperToolsRoute

/** Opens Developer tools; the dev menu entry in `cmp-navigation` calls this on non-release builds. */
fun NavController.navigateToDeveloperTools(navOptions: NavOptions? = null) = navigate(DeveloperToolsRoute, navOptions)

/** Registers the Developer tools destination; [onBackClick] pops back to Settings. */
fun NavGraphBuilder.developerToolsDestination(onBackClick: () -> Unit) {
    composableWithPushTransitions<DeveloperToolsRoute> {
        DeveloperToolsScreen(onBackClick = onBackClick)
    }
}

/** Opens the third-party licence notices. */
fun NavController.navigateToLicenses(navOptions: NavOptions? = null) = navigate(LicensesRoute, navOptions)

/**
 * Registers the third-party licence notices destination.
 *
 * @param librariesJson loads the dependency list `cmp-navigation` exports at build time.
 * @param onBackClick invoked to leave the screen.
 */
fun NavGraphBuilder.licensesDestination(librariesJson: suspend () -> String, onBackClick: () -> Unit) {
    composableWithPushTransitions<LicensesRoute> {
        LicensesScreen(librariesJson = librariesJson, onBackClick = onBackClick)
    }
}
