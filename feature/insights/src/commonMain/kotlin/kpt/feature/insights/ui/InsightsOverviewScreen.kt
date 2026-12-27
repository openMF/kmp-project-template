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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kpt.core.base.designsystem.component.AppCard
import kpt.core.base.designsystem.component.HeroCard
import kpt.core.base.ui.screen.ScreenContent
import kpt.core.designsystem.chart.KptSparkline
import kpt.core.designsystem.component.MoneyText
import kpt.core.designsystem.component.MoneyTone
import kpt.core.designsystem.theme.spacing
import kpt.core.model.insights.InsightsPeriod
import kpt.core.model.insights.PeriodSummary
import kpt.feature.insights.generated.resources.Res
import kpt.feature.insights.generated.resources.screens_insights_categories_subtitle
import kpt.feature.insights.generated.resources.screens_insights_categories_title
import kpt.feature.insights.generated.resources.screens_insights_export
import kpt.feature.insights.generated.resources.screens_insights_hero_expense
import kpt.feature.insights.generated.resources.screens_insights_hero_income
import kpt.feature.insights.generated.resources.screens_insights_hero_net
import kpt.feature.insights.generated.resources.screens_insights_networth_subtitle
import kpt.feature.insights.generated.resources.screens_insights_networth_title
import kpt.feature.insights.generated.resources.screens_insights_overview_back_cd
import kpt.feature.insights.generated.resources.screens_insights_overview_empty
import kpt.feature.insights.generated.resources.screens_insights_overview_title
import kpt.feature.insights.generated.resources.screens_insights_period_3m
import kpt.feature.insights.generated.resources.screens_insights_period_6m
import kpt.feature.insights.generated.resources.screens_insights_period_this_month
import kpt.feature.insights.generated.resources.screens_insights_period_year
import kpt.feature.insights.generated.resources.screens_insights_spending_trend_title
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel as retainedKoinViewModel

/**
 * The analytics overview: a period picker, an income/expense/net hero, a spending-trend sparkline, a
 * top-categories drill-down card and a net-worth drill-down card, with an "Export report" action. Every
 * card drills into a period-scoped detail. Built to the Stitch `insights-overview` frame.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InsightsOverviewScreen(
    onBackClick: () -> Unit,
    onCategoriesClick: (InsightsPeriod) -> Unit,
    onNetWorthClick: (InsightsPeriod) -> Unit,
    onExportClick: (InsightsPeriod) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: InsightsOverviewViewModel = retainedKoinViewModel(),
) {
    val sp = MaterialTheme.spacing
    val period by viewModel.period.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(Res.string.screens_insights_overview_title),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.screens_insights_overview_back_cd),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = sp.lg)) {
            PeriodPicker(
                selected = period,
                onSelect = viewModel::setPeriod,
                modifier = Modifier.fillMaxWidth().padding(vertical = sp.sm).testTag(TestTags.Overview.PERIOD),
            )
            ScreenContent(
                stream = viewModel.overview,
                modifier = Modifier.fillMaxSize(),
            ) { ui, _ ->
                val isEmpty = ui.summary.income == 0.0 &&
                    ui.summary.expense == 0.0 &&
                    ui.topCategories.categories.isEmpty()
                if (isEmpty) {
                    Text(
                        text = stringResource(Res.string.screens_insights_overview_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth().padding(vertical = sp.xl),
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().testTag(TestTags.Overview.LIST),
                        contentPadding = PaddingValues(bottom = sp.xxl),
                        verticalArrangement = Arrangement.spacedBy(sp.md),
                    ) {
                        item(key = "hero") { SummaryHero(summary = ui.summary) }
                        item(key = "trend") { SpendingTrendCard(values = ui.spendingTrend) }
                        item(key = "categories") {
                            DrillCard(
                                title = stringResource(Res.string.screens_insights_categories_title),
                                subtitle = stringResource(Res.string.screens_insights_categories_subtitle),
                                onClick = { onCategoriesClick(period) },
                                modifier = Modifier.testTag(TestTags.Overview.CATEGORIES),
                            )
                        }
                        item(key = "networth") {
                            DrillCard(
                                title = stringResource(Res.string.screens_insights_networth_title),
                                subtitle = stringResource(Res.string.screens_insights_networth_subtitle),
                                onClick = { onNetWorthClick(period) },
                                modifier = Modifier.testTag(TestTags.Overview.NETWORTH),
                            )
                        }
                        item(key = "export") {
                            Button(
                                onClick = { onExportClick(period) },
                                modifier = Modifier.fillMaxWidth().testTag(TestTags.Overview.EXPORT),
                            ) {
                                Text(stringResource(Res.string.screens_insights_export))
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PeriodPicker(
    selected: InsightsPeriod,
    onSelect: (InsightsPeriod) -> Unit,
    modifier: Modifier = Modifier,
) {
    val periods = InsightsPeriod.entries
    SingleChoiceSegmentedButtonRow(modifier = modifier) {
        periods.forEachIndexed { index, p ->
            SegmentedButton(
                selected = selected == p,
                onClick = { onSelect(p) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = periods.size),
            ) {
                Text(stringResource(periodLabelRes(p)))
            }
        }
    }
}

@Composable
private fun SummaryHero(summary: PeriodSummary) {
    val sp = MaterialTheme.spacing
    HeroCard(modifier = Modifier.testTag(TestTags.Overview.HERO)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            HeroStat(
                label = stringResource(Res.string.screens_insights_hero_income),
                value = formatMoney(summary.income),
                tone = MoneyTone.Positive,
            )
            HeroStat(
                label = stringResource(Res.string.screens_insights_hero_expense),
                value = formatMoney(summary.expense),
                tone = MoneyTone.Negative,
            )
            HeroStat(
                label = stringResource(Res.string.screens_insights_hero_net),
                value = formatSignedMoney(summary.net),
                tone = if (summary.net >= 0.0) MoneyTone.Positive else MoneyTone.Negative,
            )
        }
    }
}

@Composable
private fun HeroStat(label: String, value: String, tone: MoneyTone) {
    val sp = MaterialTheme.spacing
    Column(verticalArrangement = Arrangement.spacedBy(sp.xs)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
        )
        MoneyText(
            text = value,
            tone = tone,
            style = MaterialTheme.typography.titleMedium,
            weight = FontWeight.Bold,
        )
    }
}

@Composable
private fun SpendingTrendCard(values: List<Double>) {
    val sp = MaterialTheme.spacing
    AppCard {
        Column(verticalArrangement = Arrangement.spacedBy(sp.sm)) {
            Text(
                text = stringResource(Res.string.screens_insights_spending_trend_title),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            )
            KptSparkline(
                values = values,
                modifier = Modifier.fillMaxWidth().height(64.dp),
                markerAtEnd = true,
            )
        }
    }
}

@Composable
private fun DrillCard(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val sp = MaterialTheme.spacing
    AppCard(modifier = modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(sp.xs)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** The compose-resource string for a period's short picker label. */
internal fun periodLabelRes(period: InsightsPeriod): StringResource = when (period) {
    InsightsPeriod.THIS_MONTH -> Res.string.screens_insights_period_this_month
    InsightsPeriod.THREE_MONTHS -> Res.string.screens_insights_period_3m
    InsightsPeriod.SIX_MONTHS -> Res.string.screens_insights_period_6m
    InsightsPeriod.YEAR -> Res.string.screens_insights_period_year
}
