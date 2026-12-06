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

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.mikepenz.aboutlibraries.entity.Library
import com.mikepenz.aboutlibraries.ui.compose.m3.LibrariesContainer
import com.mikepenz.aboutlibraries.ui.compose.produceLibraries
import com.mikepenz.aboutlibraries.ui.compose.variant.LibraryActionKind
import kpt.core.ui.scaffold.KptScaffold
import kpt.feature.settings.generated.resources.Res
import kpt.feature.settings.generated.resources.feature_settings_licenses
import org.jetbrains.compose.resources.stringResource

/**
 * Third-party licence notices: every library the app ships, with its copyright and licence text.
 * This screen is how the app carries the notices its Apache-2.0 / MIT / BSD dependencies ask for.
 * The settings row that opens it is optional (`SettingsBody#onLicensesClick`); a fork that hides the
 * row publishes its notices some other way.
 *
 * [librariesJson] loads the list `cmp-navigation` exports at build time (`exportLibraryDefinitions`).
 * It is passed in because that file lives in the module that sees the whole dependency graph, which
 * a feature module does not.
 *
 * "View license" shows the licence text bundled in that file, so the terms are readable offline. A
 * licence exported without text (name and URL only) still opens its URL.
 */
@OptIn(ExperimentalMaterial3Api::class) // the state-hoisted LibrariesContainer takes a SheetState
@Composable
internal fun LicensesScreen(
    librariesJson: suspend () -> String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val libraries by produceLibraries { librariesJson() }
    KptScaffold(
        title = stringResource(Res.string.feature_settings_licenses),
        onNavigationIconClick = onBackClick,
        modifier = modifier.testTag(TestTags.Licenses.SCREEN),
    ) {
        var licenseDialog by remember { mutableStateOf<Library?>(null) }
        LibrariesContainer(
            libraries = libraries,
            dialogLibrary = licenseDialog,
            sheetLibrary = null,
            onDialogLibraryChange = { licenseDialog = it },
            onSheetLibraryChange = {},
            modifier = Modifier.fillMaxSize(),
            onActionClick = { library, kind ->
                val bundled = kind == LibraryActionKind.License &&
                    library.licenses.any { !it.licenseContent.isNullOrBlank() }
                if (bundled) licenseDialog = library
                bundled
            },
        )
    }
}
