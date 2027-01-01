/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
plugins {
    alias(libs.plugins.cmp.feature.convention)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.common)
            implementation(projects.core.ui)
            implementation(projects.core.data)
            implementation(projects.core.model)
            implementation(projects.core.store)

            implementation(libs.jb.compose.ui)
            implementation(libs.jb.compose.material3)
            implementation(libs.jb.compose.foundation)
            implementation(libs.jb.compose.materialIconsExtended)
            // compose-resources — stringResource()-based UI copy (i18n) per RULE-IMPL-NO-HARDCODED-STRING-001.
            implementation(libs.jb.compose.componentsResources)

            // koinNavViewModel() for NavBackStackEntry-scoped VM acquisition (aliased retainedKoinViewModel).
            implementation(libs.koin.compose.navigation)
        }

        commonTest.dependencies {
            implementation(libs.turbine)
        }
    }
}

// Compose-resources class generator — exposes `Res.string.*` under
// `kpt.feature.transactions.generated.resources` (matches the source imports).
compose.resources {
    publicResClass = true
    generateResClass = always
    packageOfResClass = "kpt.feature.transactions.generated.resources"
}
