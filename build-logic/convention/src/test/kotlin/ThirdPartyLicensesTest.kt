/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** AboutLibraries export → the committed `THIRD_PARTY_LICENSES.md` inventory. */
class ThirdPartyLicensesTest {

    private fun export(version: String = "1.0.0") = """
        {
          "libraries": [
            { "uniqueId": "org.zed:zed", "artifactVersion": "$version", "name": "Zed", "licenses": ["MIT"] },
            { "uniqueId": "org.alpha:alpha", "artifactVersion": "$version", "name": "Alpha | Core",
              "licenses": ["LGPL-2.1-or-later", "Apache-2.0"] }
          ],
          "licenses": {
            "MIT": { "name": "MIT License", "url": "https://spdx.org/licenses/MIT.html" },
            "Apache-2.0": { "name": "Apache License 2.0", "url": "https://spdx.org/licenses/Apache-2.0.html" },
            "LGPL-2.1-or-later": { "name": "LGPL 2.1 or later" }
          }
        }
    """

    @Test
    fun listsEveryLibraryWithItsLicenceSortedByArtifact() {
        val text = renderThirdPartyLicenses(export())
        assertTrue("## Libraries (2)" in text)
        assertTrue(text.indexOf("`org.alpha:alpha`") < text.indexOf("`org.zed:zed`"))
        assertTrue("| Zed | `org.zed:zed` | [MIT License](https://spdx.org/licenses/MIT.html) |" in text)
    }

    @Test
    fun dualLicensedLibraryReadsAsEitherAndCountsUnderBoth() {
        val text = renderThirdPartyLicenses(export())
        assertTrue("LGPL 2.1 or later or [Apache License 2.0](https://spdx.org/licenses/Apache-2.0.html)" in text)
        assertTrue("| LGPL 2.1 or later | 1 |" in text)
        assertTrue("| [Apache License 2.0](https://spdx.org/licenses/Apache-2.0.html) | 1 |" in text)
    }

    @Test
    fun aPipeInALibraryNameDoesNotBreakTheTable() {
        assertTrue("| Alpha \\| Core |" in renderThirdPartyLicenses(export()))
    }

    // A version bump alone must not move the committed file — only a library or licence change does.
    @Test
    fun versionIsNotPartOfTheInventory() {
        assertEquals(renderThirdPartyLicenses(export("1.0.0")), renderThirdPartyLicenses(export("2.0.0")))
        assertFalse("1.0.0" in renderThirdPartyLicenses(export()))
    }
}
