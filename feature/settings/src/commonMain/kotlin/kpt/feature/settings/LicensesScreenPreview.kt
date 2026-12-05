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

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import kpt.core.designsystem.theme.KptTheme

/*
 * The licences screen in its two states: before the exported list has any entry, and with one.
 * The JSON is the shape `exportLibraryDefinitions` writes into
 * `cmp-navigation/.../files/aboutlibraries.json`, cut to a single library. Literals are PREVIEW
 * FIXTURE DATA, never reachable from the running app.
 */

@Preview
@Composable
internal fun LicensesScreenEmptyPreview() {
    KptTheme {
        LicensesScreen(librariesJson = { EMPTY_LIBRARIES }, onBackClick = {})
    }
}

@Preview
@Composable
internal fun LicensesScreenPreview() {
    KptTheme {
        LicensesScreen(librariesJson = { ONE_LIBRARY }, onBackClick = {})
    }
}

private const val EMPTY_LIBRARIES = """{"libraries":[],"licenses":{}}"""

private const val ONE_LIBRARY = """
{
  "libraries": [
    {
      "uniqueId": "io.coil-kt.coil3:coil",
      "artifactVersion": "3.6.3",
      "name": "coil",
      "description": "An image loading library for Android and Compose Multiplatform.",
      "website": "https://github.com/coil-kt/coil",
      "developers": [{ "name": "Coil Contributors" }],
      "licenses": ["Apache-2.0"]
    }
  ],
  "licenses": {
    "Apache-2.0": {
      "name": "Apache License 2.0",
      "url": "https://spdx.org/licenses/Apache-2.0.html",
      "content": "Apache License\nVersion 2.0, January 2004",
      "hash": "Apache-2.0"
    }
  }
}
"""
