/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.investments.ui

/**
 * Append-only test-tag registry for the investments feature (Money Toolkit F6). Consumed by
 * per-screen Compose UI tests + the Maestro flow. APPEND-ONLY (RULE-KMP-COMPOSE-UITEST-001 CU-5).
 */
object TestTags {

    /** Tags for `PortfolioListScreen`. */
    object PortfolioList {
        /** The scrollable list of holding cards. */
        const val LIST: String = "portfolio_list"

        /** Per-row tag prefix. Full tag = `"${ROW}_${holding.id}"`. */
        const val ROW: String = "portfolio_list_row"

        /** Extended FAB that opens the "Add holding" screen. */
        const val FAB: String = "portfolio_list_fab"

        /** The portfolio-value hero header. */
        const val HERO: String = "portfolio_list_hero"

        /** The watchlist strip + its add control. */
        const val WATCHLIST: String = "portfolio_list_watchlist"

        /** The watchlist "add symbol" control. */
        const val WATCHLIST_ADD: String = "portfolio_list_watchlist_add"
    }

    /** Tags for `HoldingDetailScreen`. */
    object HoldingDetail {
        /** Root scaffold — always visible once composed. */
        const val SCAFFOLD: String = "holding_detail_scaffold"

        /** Edit action in the top bar. */
        const val EDIT: String = "holding_detail_edit"

        /** Delete action in the top bar. */
        const val DELETE: String = "holding_detail_delete"

        /** Confirm button in the delete dialog. */
        const val DELETE_CONFIRM: String = "holding_detail_delete_confirm"
    }

    /** Tags for `AddOrEditHoldingScreen`. */
    object AddOrEditHolding {
        /** Root scaffold. */
        const val SCAFFOLD: String = "holding_form_scaffold"

        /** The symbol field. */
        const val SYMBOL: String = "holding_form_symbol"

        /** The quantity field. */
        const val QUANTITY: String = "holding_form_quantity"

        /** The cost-basis field. */
        const val COST: String = "holding_form_cost"

        /** The Save button. */
        const val SAVE: String = "holding_form_save"
    }

    /** Tags for `AddWatchSymbolScreen`. */
    object AddWatchSymbol {
        /** Root scaffold. */
        const val SCAFFOLD: String = "watchlist_form_scaffold"

        /** The symbol-search field. */
        const val SYMBOL: String = "watchlist_form_symbol"

        /** The Add button. */
        const val SAVE: String = "watchlist_form_save"
    }
}
