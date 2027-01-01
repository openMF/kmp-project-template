/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.insights.ui

/**
 * Append-only test-tag registry for the insights feature (Money Toolkit F7). Consumed by per-screen
 * Compose UI tests + the Maestro flow. APPEND-ONLY (RULE-KMP-COMPOSE-UITEST-001 CU-5).
 */
object TestTags {

    /** Tags for `InsightsOverviewScreen`. */
    object Overview {
        /** The scrollable content list. */
        const val LIST: String = "insights_overview_list"

        /** The period segmented picker. */
        const val PERIOD: String = "insights_overview_period"

        /** The income/expense/net hero. */
        const val HERO: String = "insights_overview_hero"

        /** The top-categories drill-down card. */
        const val CATEGORIES: String = "insights_overview_categories"

        /** The net-worth trend drill-down card. */
        const val NETWORTH: String = "insights_overview_networth"

        /** The "Export report" button. */
        const val EXPORT: String = "insights_export"
    }

    /** Tags for `SpendingByCategoryScreen`. */
    object SpendingByCategory {
        /** Root scaffold. */
        const val SCAFFOLD: String = "spending_by_category_scaffold"

        /** The category rows list. */
        const val LIST: String = "spending_by_category_list"

        /** Per-row tag prefix. Full tag = `"${ROW}_${category.name}"`. */
        const val ROW: String = "spending_by_category_row"
    }

    /** Tags for `CashflowTrendScreen`. */
    object CashflowTrend {
        /** Root scaffold. */
        const val SCAFFOLD: String = "cashflow_trend_scaffold"

        /** The month rows list. */
        const val LIST: String = "cashflow_trend_list"

        /** Per-row tag prefix. Full tag = `"${ROW}_${yearMonth}"`. */
        const val ROW: String = "cashflow_trend_row"
    }

    /** Tags for `ReportExportScreen`. */
    object ReportExport {
        /** Root scaffold. */
        const val SCAFFOLD: String = "report_export_scaffold"

        /** The period dropdown. */
        const val PERIOD: String = "report_period"

        /** The include-sections checkbox group. */
        const val SECTIONS: String = "report_sections"

        /** The "Export & share" submit button. */
        const val SAVE: String = "report_export_save"
    }
}
