/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.settings

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import kpt.core.designsystem.theme.KptTheme
import kpt.feature.settings.demo.SettingsBody
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * Compose Multiplatform UI test for the settings inner body [SettingsBody] (the fork-owned seam
 * rendered by `cmp-navigation`'s `ForkBackboneRegistry.settingsBody` inside the template `SettingsScreen`
 * shell).
 *
 * It is a pure-UI body — all dialog state is managed internally; no ViewModel is needed. The test
 * renders it directly inside [KptTheme] with no-op callbacks and asserts the always-present root
 * scaffold node identified by [TestTags.Settings.SCREEN].
 */
@OptIn(ExperimentalTestApi::class)
class SettingsScreenUiTest {

    @Test
    fun screenIsDisplayed() = runComposeUiTest {
        setContent {
            KptTheme {
                // In production cmp-navigation's ForkBackboneRegistry.settingsBody supplies this body.
                SettingsBody(
                    onBackClick = {},
                    onSyncAndDraftsClick = {},
                )
            }
        }
        onNodeWithTag(TestTags.Settings.SCREEN).assertIsDisplayed()
    }

    // The Licenses row appears when the caller wires it, and opens the third-party notices.
    @Test
    fun licensesRowOpensLicenses() = runComposeUiTest {
        var opened = false
        setContent {
            KptTheme {
                SettingsBody(
                    onBackClick = {},
                    onSyncAndDraftsClick = {},
                    onLicensesClick = { opened = true },
                )
            }
        }
        onNodeWithTag(TestTags.Settings.LICENSES_ROW).performClick()
        assertTrue(opened)
    }
}
