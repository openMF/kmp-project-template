/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.profile

/**
 * Append-only test-tag registry for the profile feature.
 * Consumed by Compose UI tests in `feature/profile/src/commonTest/`.
 * APPEND-ONLY contract (RULE-KMP-COMPOSE-UITEST-001 CU-5).
 */
object TestTags {

    /** Tags for [ProfileScreen]. */
    object Profile {
        /** Root scaffold — always rendered regardless of content state. */
        const val SCREEN: String = "profile_screen"

        /** The demo-account picker card — the toolkit's stand-in for sign-in. */
        const val DEMO_ACCOUNT_CARD: String = "profile_demo_account_card"

        /** One selectable demo account chip; suffixed with the account id. */
        const val DEMO_ACCOUNT_PREFIX: String = "profile_demo_account_"
    }
}
