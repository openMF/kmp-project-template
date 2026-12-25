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
import kpt.core.base.store.screen.ScreenState
import kpt.core.data.security.DeviceIntegritySnapshot
import kpt.core.designsystem.theme.KptTheme
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * Tamper-detection showcase: the Privacy sheet shows the device-security notice only when the detector found
 * something, rendered over the stateless overload so no Koin, vault or platform detector is involved.
 */
@OptIn(ExperimentalTestApi::class)
class PrivacySheetUiTest {

    @Test
    fun aCompromisedDeviceShowsTheNotice() = runComposeUiTest {
        setContent {
            KptTheme {
                PrivacySheet(
                    settingsState = ScreenState.Loading,
                    onDismiss = {},
                    onRetry = {},
                    onChangeAnalyticsConsent = {},
                    onChangeCrashReportingConsent = {},
                    integrity = DeviceIntegritySnapshot(compromised = true, debuggerAttached = false),
                )
            }
        }
        onNodeWithTag(TestTags.Privacy.INTEGRITY_NOTICE).assertIsDisplayed()
    }

    @Test
    fun aCleanDeviceShowsNoNotice() = runComposeUiTest {
        setContent {
            KptTheme {
                PrivacySheet(
                    settingsState = ScreenState.Loading,
                    onDismiss = {},
                    onRetry = {},
                    onChangeAnalyticsConsent = {},
                    onChangeCrashReportingConsent = {},
                )
            }
        }
        onNodeWithTag(TestTags.Privacy.SHEET).assertIsDisplayed()
        onNodeWithTag(TestTags.Privacy.INTEGRITY_NOTICE).assertDoesNotExist()
    }

    @Test
    fun theSystemSettingsButtonFiresWhenWired() = runComposeUiTest {
        var opened = false
        setContent {
            KptTheme {
                PrivacySheet(
                    settingsState = ScreenState.Loading,
                    onDismiss = {},
                    onRetry = {},
                    onChangeAnalyticsConsent = {},
                    onChangeCrashReportingConsent = {},
                    onOpenSystemSettings = { opened = true },
                )
            }
        }
        onNodeWithTag(TestTags.Privacy.SYSTEM_SETTINGS).performClick()
        assertTrue(opened)
    }
}
