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

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kpt.core.base.store.screen.ScreenState
import kpt.core.base.store.submit.SubmitHandler
import kpt.core.base.store.submit.submitHandler
import kpt.core.base.ui.util.ShareUtils
import kpt.core.base.ui.viewmodel.BaseViewModel
import kpt.core.data.insights.InsightsRepository
import kpt.core.model.insights.CashflowSeries
import kpt.core.model.insights.InsightsOverview
import kpt.core.model.insights.InsightsPeriod

/**
 * ViewModel for `ReportExportScreen` (the one write-ish surface of F7). Builds a plain-text period
 * report from the live projections and hands it to the platform share sheet ([ShareUtils.shareText]) —
 * there is no DB write. [period] is user-selectable here (a dropdown), re-folding [overview] and
 * [cashflow]; the four [ReportSections] toggles pick which blocks the exported report carries.
 */
class ReportExportViewModel(
    insightsRepository: InsightsRepository,
    initialPeriod: InsightsPeriod,
) : BaseViewModel<Unit, Nothing, Nothing>(Unit) {

    private val periodFlow = MutableStateFlow(initialPeriod)

    /** The period the report covers (the dropdown). */
    val period: StateFlow<InsightsPeriod> = periodFlow.asStateFlow()

    /** Which sections the exported report includes. */
    var sections by mutableStateOf(ReportSections())
        private set

    // Eagerly (not WhileSubscribed): the export reads the latest snapshot via `.value`, so it must be
    // kept current even when the preview is not currently being collected by the UI.
    /** Live overview snapshot for the selected period — the on-screen preview + the export source. */
    val overview: StateFlow<InsightsOverview?> =
        insightsRepository.overview(periodFlow, viewModelScope).state
            .map { (it as? ScreenState.Content<InsightsOverview>)?.data }
            .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    /** Live cash-flow snapshot for the selected period — the report's cash-flow section. */
    val cashflow: StateFlow<CashflowSeries?> =
        insightsRepository.cashflow(periodFlow, viewModelScope).state
            .map { (it as? ScreenState.Content<CashflowSeries>)?.data }
            .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    /** The export (share) submit state. */
    val exportSubmit: SubmitHandler<Unit> = viewModelScope.submitHandler()

    /** Change the report period. */
    fun onPeriodChange(value: InsightsPeriod) {
        periodFlow.value = value
    }

    /** Toggle one of the include-sections flags. */
    fun onToggleSection(section: ReportSection) {
        sections = when (section) {
            ReportSection.SUMMARY -> sections.copy(summary = !sections.summary)
            ReportSection.CATEGORIES -> sections.copy(categories = !sections.categories)
            ReportSection.CASHFLOW -> sections.copy(cashflow = !sections.cashflow)
            ReportSection.NET_WORTH -> sections.copy(netWorth = !sections.netWorth)
        }
    }

    /** Exportable when the data is loaded and at least one section is selected. */
    val canExport: Boolean get() = overview.value != null && sections.any

    /** Build the text report and hand it to the platform share sheet. */
    fun export() {
        val snapshot = overview.value ?: return
        if (!sections.any) return
        val report = buildReport(snapshot, cashflow.value, sections)
        exportSubmit.submit { ShareUtils.shareText(report) }
    }

    /** Reset the terminal submit state (after a share completes or fails). */
    fun dismissExportResult() {
        exportSubmit.reset()
    }

    override fun handleAction(action: Nothing) = Unit

    private fun buildReport(
        overview: InsightsOverview,
        cashflow: CashflowSeries?,
        sections: ReportSections,
    ): String = buildString {
        appendLine("Money Toolkit — ${periodName(overview.period)} report")
        appendLine()
        if (sections.summary) {
            appendLine("Summary")
            appendLine("  Income:  ${formatMoney(overview.summary.income)}")
            appendLine("  Expense: ${formatMoney(overview.summary.expense)}")
            appendLine("  Net:     ${formatSignedMoney(overview.summary.net)}")
            appendLine()
        }
        if (sections.categories && overview.topCategories.categories.isNotEmpty()) {
            appendLine("Top spending categories")
            overview.topCategories.categories.forEach { row ->
                val share = formatPercent(row.fractionOfTotal)
                appendLine("  ${categoryLabel(row.category)}: ${formatMoney(row.amount)} ($share)")
            }
            appendLine()
        }
        if (sections.cashflow && cashflow != null && cashflow.months.isNotEmpty()) {
            appendLine("Cash flow by month")
            cashflow.months.forEach { month ->
                appendLine("  ${formatYearMonth(month.yearMonth)}: ${formatSignedMoney(month.net)} net")
            }
            appendLine()
        }
        if (sections.netWorth && overview.netWorthPoints.isNotEmpty()) {
            val first = overview.netWorthPoints.first()
            val last = overview.netWorthPoints.last()
            appendLine("Net worth")
            appendLine("  ${formatMoney(first)} → ${formatMoney(last)} (${formatSignedMoney(last - first)})")
        }
    }.trimEnd()

    private fun periodName(period: InsightsPeriod): String = when (period) {
        InsightsPeriod.THIS_MONTH -> "This month"
        InsightsPeriod.THREE_MONTHS -> "3-month"
        InsightsPeriod.SIX_MONTHS -> "6-month"
        InsightsPeriod.YEAR -> "12-month"
    }
}

/** Which blocks an exported report includes; all on by default. */
data class ReportSections(
    /** Income / expense / net block. */
    val summary: Boolean = true,
    /** Top spending categories block. */
    val categories: Boolean = true,
    /** Per-month cash-flow block. */
    val cashflow: Boolean = true,
    /** Net-worth trend block. */
    val netWorth: Boolean = true,
) {
    /** True when at least one section is selected. */
    val any: Boolean get() = summary || categories || cashflow || netWorth
}

/** The toggleable report sections, for [ReportExportViewModel.onToggleSection]. */
enum class ReportSection {
    /** Income / expense / net block. */
    SUMMARY,

    /** Top spending categories block. */
    CATEGORIES,

    /** Per-month cash-flow block. */
    CASHFLOW,

    /** Net-worth trend block. */
    NET_WORTH,
}
