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
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import kpt.core.designsystem.theme.KptTheme
import kotlin.test.Test

/** [LicensesScreen] lists what the exported dependency file names — the notice the app must carry. */
@OptIn(ExperimentalTestApi::class)
class LicensesScreenUiTest {

    @Test
    fun listsEachLibraryFromTheExportedFile() = runComposeUiTest {
        setContent {
            KptTheme {
                LicensesScreen(librariesJson = { EXPORT }, onBackClick = {})
            }
        }
        waitUntil { onAllNodesWithText("Sample Library").fetchSemanticsNodes().isNotEmpty() }
        onNodeWithText("Sample Library").assertIsDisplayed()
        onNodeWithText("Apache License 2.0").assertIsDisplayed()
    }

    @Test
    fun viewLicenseShowsTheBundledTextInApp() = runComposeUiTest {
        setContent {
            KptTheme {
                LicensesScreen(librariesJson = { EXPORT }, onBackClick = {})
            }
        }
        waitUntil { onAllNodesWithText("Sample Library").fetchSemanticsNodes().isNotEmpty() }
        onNodeWithText("Sample Library").performClick()
        onNodeWithText("View license").performClick()
        onNodeWithText("Sample licence terms.").assertIsDisplayed()
    }

    private companion object {
        // The shape `exportLibraryDefinitions` writes, cut down to one library.
        const val EXPORT = """
            {
              "libraries": [
                {
                  "uniqueId": "org.sample:library",
                  "artifactVersion": "1.0.0",
                  "name": "Sample Library",
                  "developers": [{ "name": "Sample Authors" }],
                  "licenses": ["Apache-2.0"]
                }
              ],
              "licenses": {
                "Apache-2.0": { "name": "Apache License 2.0", "url": "https://spdx.org/licenses/Apache-2.0.html", "hash": "Apache-2.0", "content": "Sample licence terms." }
              }
            }
        """
    }
}
