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
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import kpt.core.data.devtools.DatabaseHealth
import kpt.core.data.devtools.FineractSignIn
import kpt.core.data.devtools.ServerOption
import kpt.core.designsystem.theme.KptTheme
import kotlin.test.Test

/**
 * The Developer tools body over its stateless overload — no Koin, no real database or network. Proves the
 * health card renders, the sign-in button gates on filled credentials, and the signed-in summary replaces
 * the form.
 */
@OptIn(ExperimentalTestApi::class)
class DeveloperToolsScreenUiTest {

    @Test
    fun theDatabaseHealthRowRenders() = runComposeUiTest {
        setContent {
            KptTheme {
                DeveloperToolsContent(
                    state = DeveloperToolsUiState(
                        health = DatabaseHealth(integrityOk = true, sizeBytes = 2L * 1024, schemaVersion = 10),
                    ),
                    onBackClick = {},
                    onAction = {},
                )
            }
        }
        onNodeWithTag(TestTags.DeveloperTools.SCREEN).assertIsDisplayed()
        onNodeWithTag(TestTags.DeveloperTools.DB_INTEGRITY).assertIsDisplayed()
    }

    @Test
    fun signInIsDisabledUntilBothCredentialsAreFilled() = runComposeUiTest {
        setContent {
            KptTheme {
                DeveloperToolsContent(
                    state = DeveloperToolsUiState(username = "mifos", password = ""),
                    onBackClick = {},
                    onAction = {},
                )
            }
        }
        onNodeWithTag(TestTags.DeveloperTools.SIGN_IN).assertIsNotEnabled()
    }

    @Test
    fun signInIsEnabledWhenBothCredentialsAreFilled() = runComposeUiTest {
        setContent {
            KptTheme {
                DeveloperToolsContent(
                    state = DeveloperToolsUiState(username = "mifos", password = "password"),
                    onBackClick = {},
                    onAction = {},
                )
            }
        }
        onNodeWithTag(TestTags.DeveloperTools.SIGN_IN).assertIsEnabled()
    }

    @Test
    fun theSignedInSummaryReplacesTheForm() = runComposeUiTest {
        setContent {
            KptTheme {
                DeveloperToolsContent(
                    state = DeveloperToolsUiState(
                        sandbox = FineractSignIn.SignedIn(
                            username = "mifos",
                            officeName = "Head Office",
                            officeCount = 3,
                        ),
                    ),
                    onBackClick = {},
                    onAction = {},
                )
            }
        }
        onNodeWithTag(TestTags.DeveloperTools.SANDBOX_RESULT).assertIsDisplayed()
        onNodeWithTag(TestTags.DeveloperTools.SIGN_OUT).assertIsDisplayed()
        onNodeWithTag(TestTags.DeveloperTools.USERNAME).assertDoesNotExist()
    }

    @Test
    fun theServerCardListsEachSwitchableServer() = runComposeUiTest {
        setContent {
            KptTheme {
                DeveloperToolsContent(
                    state = DeveloperToolsUiState(
                        servers = listOf(
                            ServerOption("main", "https://api.example.com/", active = true),
                            ServerOption("staging", "https://staging.example.com/", active = false),
                        ),
                    ),
                    onBackClick = {},
                    onAction = {},
                )
            }
        }
        onNodeWithTag(TestTags.DeveloperTools.serverRow("main")).assertIsDisplayed()
        onNodeWithTag(TestTags.DeveloperTools.serverRow("staging")).assertIsDisplayed()
    }
}
