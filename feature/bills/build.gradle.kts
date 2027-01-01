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
            implementation(projects.core.domain)
            implementation(projects.core.ui)
            implementation(projects.core.data)
            implementation(projects.core.model)
            implementation(projects.core.store)
            // sync provides WorkScheduler + NotificationContent — the cross-platform (worker-kmp +
            // KMPNotifier) infra the bill-reminder gateway schedules through.
            implementation(projects.core.sync)

            implementation(libs.jb.compose.ui)
            implementation(libs.jb.compose.material3)
            implementation(libs.jb.compose.foundation)
            implementation(libs.jb.compose.materialIconsExtended)
            // compose-resources — for stringResource()-based UI copy (i18n) per
            // RULE-IMPL-NO-HARDCODED-STRING-001 (W2 of store5-superbrain-v2).
            implementation(libs.jb.compose.componentsResources)

            implementation(libs.kotlinx.datetime)
            // ToastDispatcher: the batch mark-paid outcome is a one-shot ViewModel event the screen
            // localizes and dispatches; the shell's KptToastHost renders it. CAPABILITIES.yaml#toast.
            implementation(libs.cmp.toast)
        }

        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.turbine)
        }
    }
}

// Compose-resources class generator config — exposes `Res.string.*` under
// `kpt.feature.bills.generated.resources` for the i18n backfill
// (RULE-IMPL-NO-HARDCODED-STRING-001 / W2 store5-superbrain-v2).
compose.resources {
    publicResClass = true
    generateResClass = always
    packageOfResClass = "kpt.feature.bills.generated.resources"
}
