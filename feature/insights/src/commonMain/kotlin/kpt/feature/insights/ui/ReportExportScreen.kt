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

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kpt.core.base.designsystem.component.AppCard
import kpt.core.base.store.submit.SubmitState
import kpt.core.base.ui.submit.SubmitButton
import kpt.core.designsystem.component.MoneyText
import kpt.core.designsystem.component.MoneyTone
import kpt.core.designsystem.theme.spacing
import kpt.core.model.insights.InsightsOverview
import kpt.core.model.insights.InsightsPeriod
import kpt.feature.insights.generated.resources.Res
import kpt.feature.insights.generated.resources.screens_insights_hero_expense
import kpt.feature.insights.generated.resources.screens_insights_hero_income
import kpt.feature.insights.generated.resources.screens_insights_hero_net
import kpt.feature.insights.generated.resources.screens_insights_report_cancel_cd
import kpt.feature.insights.generated.resources.screens_insights_report_empty
import kpt.feature.insights.generated.resources.screens_insights_report_export
import kpt.feature.insights.generated.resources.screens_insights_report_period_label
import kpt.feature.insights.generated.resources.screens_insights_report_preview_title
import kpt.feature.insights.generated.resources.screens_insights_report_section_cashflow
import kpt.feature.insights.generated.resources.screens_insights_report_section_categories
import kpt.feature.insights.generated.resources.screens_insights_report_section_networth
import kpt.feature.insights.generated.resources.screens_insights_report_section_summary
import kpt.feature.insights.generated.resources.screens_insights_report_sections_label
import kpt.feature.insights.generated.resources.screens_insights_report_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/**
 * Report export (the one write-ish surface): pick a period + sections, preview the summary, then share
 * a plain-text report via the platform share sheet. On a successful share the screen pops. Built to the
 * Stitch `report-export` frame.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportExportScreen(
    period: InsightsPeriod,
    onBackClick: () -> Unit,
    onExported: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ReportExportViewModel = koinViewModel { parametersOf(period) },
) {
    val sp = MaterialTheme.spacing
    val selectedPeriod by viewModel.period.collectAsStateWithLifecycle()
    val overview by viewModel.overview.collectAsStateWithLifecycle()
    val submitState by viewModel.exportSubmit.state.collectAsStateWithLifecycle()

    androidx.compose.runtime.LaunchedEffect(submitState) {
        if (submitState is SubmitState.Submitted<*>) onExported()
    }

    androidx.compose.material3.Scaffold(
        modifier = modifier.testTag(TestTags.ReportExport.SCAFFOLD),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(Res.string.screens_insights_report_title),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Filled.Close, stringResource(Res.string.screens_insights_report_cancel_cd))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize()
                .padding(padding)
                .padding(horizontal = sp.lg, vertical = sp.md)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(sp.lg),
        ) {
            PeriodDropdown(
                selected = selectedPeriod,
                onSelect = viewModel::onPeriodChange,
            )
            SectionChecks(
                sections = viewModel.sections,
                onToggle = viewModel::onToggleSection,
            )
            PreviewCard(overview = overview)
            SubmitButton(
                state = submitState,
                onClick = viewModel::export,
                enabled = viewModel.canExport,
                modifier = Modifier.fillMaxWidth().testTag(TestTags.ReportExport.SAVE),
            ) {
                Text(stringResource(Res.string.screens_insights_report_export))
            }
        }
    }
}

@Composable
private fun PeriodDropdown(
    selected: InsightsPeriod,
    onSelect: (InsightsPeriod) -> Unit,
) {
    val sp = MaterialTheme.spacing
    var expanded by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(sp.xs)) {
        Text(
            text = stringResource(Res.string.screens_insights_report_period_label),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Box {
            OutlinedButton(
                onClick = { expanded = true },
                modifier = Modifier.fillMaxWidth().testTag(TestTags.ReportExport.PERIOD),
            ) {
                Text(stringResource(periodLabelRes(selected)), modifier = Modifier.weight(1f))
                Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                InsightsPeriod.entries.forEach { p ->
                    DropdownMenuItem(
                        text = { Text(stringResource(periodLabelRes(p))) },
                        onClick = {
                            onSelect(p)
                            expanded = false
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionChecks(
    sections: ReportSections,
    onToggle: (ReportSection) -> Unit,
) {
    val sp = MaterialTheme.spacing
    Column(
        modifier = Modifier.fillMaxWidth().testTag(TestTags.ReportExport.SECTIONS),
        verticalArrangement = Arrangement.spacedBy(sp.xs),
    ) {
        Text(
            text = stringResource(Res.string.screens_insights_report_sections_label),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        CheckRow(
            checked = sections.summary,
            label = stringResource(Res.string.screens_insights_report_section_summary),
            onToggle = { onToggle(ReportSection.SUMMARY) },
        )
        CheckRow(
            checked = sections.categories,
            label = stringResource(Res.string.screens_insights_report_section_categories),
            onToggle = { onToggle(ReportSection.CATEGORIES) },
        )
        CheckRow(
            checked = sections.cashflow,
            label = stringResource(Res.string.screens_insights_report_section_cashflow),
            onToggle = { onToggle(ReportSection.CASHFLOW) },
        )
        CheckRow(
            checked = sections.netWorth,
            label = stringResource(Res.string.screens_insights_report_section_networth),
            onToggle = { onToggle(ReportSection.NET_WORTH) },
        )
    }
}

@Composable
private fun CheckRow(checked: Boolean, label: String, onToggle: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onToggle),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = checked, onCheckedChange = { onToggle() })
        Text(text = label, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun PreviewCard(overview: InsightsOverview?) {
    val sp = MaterialTheme.spacing
    AppCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(sp.sm)) {
            Text(
                text = stringResource(Res.string.screens_insights_report_preview_title),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            )
            if (overview == null) {
                Text(
                    text = stringResource(Res.string.screens_insights_report_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                PreviewLine(
                    label = stringResource(Res.string.screens_insights_hero_income),
                    text = formatMoney(overview.summary.income),
                    tone = MoneyTone.Positive,
                )
                PreviewLine(
                    label = stringResource(Res.string.screens_insights_hero_expense),
                    text = formatMoney(overview.summary.expense),
                    tone = MoneyTone.Negative,
                )
                PreviewLine(
                    label = stringResource(Res.string.screens_insights_hero_net),
                    text = formatSignedMoney(overview.summary.net),
                    tone = if (overview.summary.net >= 0.0) MoneyTone.Positive else MoneyTone.Negative,
                )
            }
        }
    }
}

@Composable
private fun PreviewLine(label: String, text: String, tone: MoneyTone) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
        MoneyText(text = text, tone = tone, style = MaterialTheme.typography.bodyMedium)
    }
}
