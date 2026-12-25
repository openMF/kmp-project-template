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

/**
 * Append-only test-tag registry for the settings feature.
 * Consumed by Compose UI tests in `feature/settings/src/commonTest/`.
 * APPEND-ONLY contract (RULE-KMP-COMPOSE-UITEST-001 CU-5).
 */
object TestTags {

    /** Tags for [SettingsScreen]. */
    object Settings {
        /** Root scaffold — always rendered regardless of dialog state. */
        const val SCREEN: String = "settings_screen"

        /** The Privacy row that opens [PrivacySheet]. */
        const val PRIVACY_ROW: String = "settings_privacy_row"

        /** The Licenses row that opens [LicensesScreen]. */
        const val LICENSES_ROW: String = "settings_licenses_row"

        /** The App lock row that opens the app-lock settings (cmp-navigation). */
        const val APP_LOCK_ROW: String = "settings_app_lock_row"
    }

    /** Tags for [LicensesScreen]. */
    object Licenses {
        /** Root scaffold of the third-party licences list. */
        const val SCREEN: String = "licenses_screen"
    }

    /** Tags for [PrivacySheet]. */
    object Privacy {
        /** The bottom sheet itself. */
        const val SHEET: String = "privacy_sheet"

        /** The usage-analytics consent switch row. */
        const val ANALYTICS_SWITCH: String = "privacy_analytics_switch"

        /** The crash-reporting consent switch row. */
        const val CRASH_REPORTS_SWITCH: String = "privacy_crash_reports_switch"

        /** The device-security notice (rooted device, attached debugger) — only when something was found. */
        const val INTEGRITY_NOTICE: String = "privacy_integrity_notice"

        /** Opens the OS app settings (system-intents showcase). */
        const val SYSTEM_SETTINGS: String = "privacy_system_settings"

        /** The link that opens the privacy policy in the in-app browser. */
        const val POLICY_LINK: String = "privacy_policy_link"
    }

    /** Tags for [NotificationScreen]. */
    object Notification {
        /** Root scaffold — always rendered regardless of content state. */
        const val SCREEN: String = "notification_screen"
    }

    /** Settings → Developer tools (debug builds): database maintenance + Fineract sandbox sign-in. */
    object DeveloperTools {
        /** Root scaffold. */
        const val SCREEN: String = "developer_tools_screen"

        /** The integrity row of the database card. */
        const val DB_INTEGRITY: String = "developer_tools_db_integrity"

        /** Re-read the database pragmas. */
        const val DB_CHECK: String = "developer_tools_db_check"

        /** `PRAGMA optimize` + WAL checkpoint. */
        const val DB_OPTIMIZE: String = "developer_tools_db_optimize"

        /** Sandbox username field. */
        const val USERNAME: String = "developer_tools_sandbox_username"

        /** Sandbox password field. */
        const val PASSWORD: String = "developer_tools_sandbox_password"

        /** Sign in to the sandbox. */
        const val SIGN_IN: String = "developer_tools_sandbox_sign_in"

        /** Clear the stored sandbox credential. */
        const val SIGN_OUT: String = "developer_tools_sandbox_sign_out"

        /** The sign-in outcome text (signed-in summary or the rejection). */
        const val SANDBOX_RESULT: String = "developer_tools_sandbox_result"

        /** Reset the runtime server override back to the declared main. */
        const val SERVER_RESET: String = "developer_tools_server_reset"

        /** One server row, keyed by its config id. */
        fun serverRow(id: String): String = "developer_tools_server_$id"
    }

    /** Tags for [SyncAndDraftsScreen]. */
    object SyncAndDrafts {
        /** Root scaffold — always rendered regardless of content state. */
        const val SCREEN: String = "sync_and_drafts_screen"

        /** The manual "Prune expired" button (rendered only when there is content). */
        const val PRUNE: String = "sync_and_drafts_prune"

        /** A draft row's "Open" button, which resumes the draft in its form. */
        const val OPEN: String = "sync_and_drafts_open"
    }
}
