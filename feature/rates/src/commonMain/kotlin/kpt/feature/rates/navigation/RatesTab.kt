/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.rates.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.ui.graphics.vector.ImageVector
import kpt.core.ui.navigation.FeatureTab
import kpt.core.ui.navigation.NavigationItem
import kpt.feature.rates.generated.resources.Res
import kpt.feature.rates.generated.resources.screens_rates_tab_label
import org.jetbrains.compose.resources.StringResource

/**
 * The B7 Interest Rates tab — the template's showcase of `@FeatureTab`: a feature declares its own
 * bottom-nav tab HERE and `:cmp-navigation:generateFeatureTabs` folds it into `ForkTabRegistry.extraTabs`;
 * no file in the app shell is edited. `remove-showcase.sh` deletes this module and the tab goes with it.
 *
 * [inlineTab] is `false`: tapping it pushes [RatesGraphRoute] on the OUTER graph (full-screen, bar
 * hidden, back returns to the previous tab). That is the variant that needs NO inner-NavHost
 * registration — the graph is already on the signed-in graph via `@FeatureDestination` on
 * [ratesGraph]. An inline tab (the default) would additionally register its top screen in
 * `ForkTabRegistry.extraInlineTabDestinations`.
 *
 * Routes are the type-safe objects' serial names — exactly what `navigate(route: String)` resolves.
 */
@FeatureTab
object RatesTab : NavigationItem {
    override val selectedIcon: ImageVector
        get() = Icons.AutoMirrored.Filled.TrendingUp
    override val icon: ImageVector
        get() = Icons.AutoMirrored.Filled.TrendingUp
    override val labelRes: StringResource
        get() = Res.string.screens_rates_tab_label
    override val contentDescriptionRes: StringResource
        get() = Res.string.screens_rates_tab_label
    override val graphRoute: String
        get() = RatesGraphRoute.serializer().descriptor.serialName
    override val startDestinationRoute: String
        get() = RatesGraphRoute.serializer().descriptor.serialName
    override val testTag: String
        get() = "RatesTab"
    override val inlineTab: Boolean
        get() = false
}
