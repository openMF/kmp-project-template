/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.home.ui

/**
 * Test-tag registry for the home / bottom-nav dashboard.
 *
 * Consumed by:
 *  - `HomeScreen` via `Modifier.testTag(...)`.
 *  - Maestro on-device flow `maestro/screen-state/tab-switch.yaml` — references
 *    the `home_dashboard_scroll` string constant directly.
 */
object TestTags {

    /** Tags for `HomeScreen` (the bottom-nav home dashboard). */
    object Home {
        /**
         * Root [Scaffold] surface of `HomeScreen` — always rendered regardless
         * of dashboard loading state. Stable target for Compose UI tests.
         */
        const val SCREEN: String = "home.screen"

        /** The vertically-scrollable dashboard `Column`. */
        const val DASHBOARD_SCROLL: String = "home_dashboard_scroll"

        /** The net-worth headline hero (accounts slot, F1). Tap target → onNavigateToAccounts. */
        const val NET_WORTH_CARD: String = "home_net_worth_card"

        /** The responsive `KptGrid` of tool tiles under the Tools header (1 / 2 / 3 per row by window width). */
        const val TOOLS_GRID: String = "home_tools_grid"

        /** The rates card's setup notice when the build has no FRED key — shown instead of a retryable error. */
        const val RATES_FRED_KEY_MISSING: String = "home_rates_fred_key_missing"
    }
}
