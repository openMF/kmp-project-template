/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.security.ui

/**
 * Append-only test-tag registry for the security feature (Money Toolkit F9). Consumed by per-screen
 * Compose UI tests + the Maestro flow. APPEND-ONLY (RULE-KMP-COMPOSE-UITEST-001 CU-5).
 */
object TestTags {

    /** Tags for `SecurityHomeScreen`. */
    object Home {
        /** Root scaffold. */
        const val SCAFFOLD: String = "security_home_scaffold"

        /** The app-lock row (opens the existing app-lock setup). */
        const val APP_LOCK: String = "security_app_lock"

        /** The analytics-consent switch. */
        const val ANALYTICS: String = "security_analytics"

        /** The document-vault entry card. */
        const val VAULT: String = "security_vault_link"

        /** The data-export action. */
        const val EXPORT: String = "security_export"

        /** The wipe-all-data action. */
        const val WIPE: String = "security_wipe"

        /** Confirm button in the wipe dialog. */
        const val WIPE_CONFIRM: String = "security_wipe_confirm"
    }

    /** Tags for `DocumentVaultScreen`. */
    object Vault {
        /** Root scaffold. */
        const val SCAFFOLD: String = "document_vault_scaffold"

        /** The document list. */
        const val LIST: String = "document_vault_list"

        /** Per-row tag prefix. Full tag = `"${ROW}_${doc.id}"`. */
        const val ROW: String = "vault_row"

        /** The add-document FAB. */
        const val FAB: String = "vault_fab"
    }

    /** Tags for `AddDocumentScreen`. */
    object AddDocument {
        /** Root scaffold. */
        const val SCAFFOLD: String = "add_document_scaffold"

        /** The pick-file button (demo). */
        const val PICK: String = "document_pick"

        /** The title field. */
        const val TITLE: String = "document_title"

        /** The type segmented toggle. */
        const val TYPE: String = "document_type"

        /** The Save button. */
        const val SAVE: String = "document_save"
    }
}
