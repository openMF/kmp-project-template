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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kpt.core.base.designsystem.component.AppCard
import kpt.core.base.designsystem.component.HeroCard
import kpt.core.base.ui.screen.ScreenContent
import kpt.core.designsystem.chart.BarDatum
import kpt.core.designsystem.chart.KptBarChart
import kpt.core.designsystem.component.MoneyText
import kpt.core.designsystem.component.MoneyTone
import kpt.core.designsystem.theme.spacing
import kpt.core.model.insights.CashflowMonth
import kpt.core.model.insights.InsightsPeriod
import kpt.feature.insights.generated.resources.Res
import kpt.feature.insights.generated.resources.screens_insights_cashflow_back_cd
import kpt.feature.insights.generated.resources.screens_insights_cashflow_empty
import kpt.feature.insights.generated.resources.screens_insights_cashflow_expense
import kpt.feature.insights.generated.resources.screens_insights_cashflow_income
import kpt.feature.insights.generated.resources.screens_insights_cashflow_net
import kpt.feature.insights.generated.resources.screens_insights_cashflow_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import kotlin.math.abs

/**
 * Cash-flow drill-down: per-month net bars (tinted by sign) over the period, with month rows showing
 * income / expense / net below. Built to the Stitch `cashflow-trend` frame.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CashflowTrendScreen(
    period: InsightsPeriod,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CashflowTrendViewModel = koinViewModel { parametersOf(period) },
) {
    val sp = MaterialTheme.spacing

    Scaffold(
        modifier = modifier.testTag(TestTags.CashflowTrend.SCAFFOLD),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(Res.string.screens_insights_cashflow_title),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.screens_insights_cashflow_back_cd),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        ScreenContent(
            stream = viewModel.series,
            modifier = Modifier.fillMaxSize().padding(padding),
        ) { series, _ ->
            if (series.months.isEmpty()) {
                Text(
                    text = stringResource(Res.string.screens_insights_cashflow_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = sp.lg, vertical = sp.xl),
                )
            } else {
                val positive = MaterialTheme.colorScheme.primary
                val negative = MaterialTheme.colorScheme.error
                val bars = series.months.map { month ->
                    BarDatum(
                        label = shortMonth(month.yearMonth),
                        value = abs(month.net).toFloat(),
                        color = if (month.net >= 0.0) positive else negative,
                    )
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize()
                        .padding(horizontal = sp.lg)
                        .testTag(TestTags.CashflowTrend.LIST),
                    contentPadding = PaddingValues(top = sp.sm, bottom = sp.xxl),
                    verticalArrangement = Arrangement.spacedBy(sp.md),
                ) {
                    item(key = "chart") {
                        HeroCard {
                            KptBarChart(data = bars, modifier = Modifier.fillMaxWidth().height(180.dp))
                        }
                    }
                    items(items = series.months, key = { it.yearMonth }) { month ->
                        MonthRow(
                            month = month,
                            modifier = Modifier.testTag("${TestTags.CashflowTrend.ROW}_${month.yearMonth}"),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthRow(month: CashflowMonth, modifier: Modifier = Modifier) {
    val sp = MaterialTheme.spacing
    AppCard(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = formatYearMonth(month.yearMonth),
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
            )
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(sp.xs)) {
                LabeledMoney(
                    label = stringResource(Res.string.screens_insights_cashflow_income),
                    text = formatMoney(month.income),
                    tone = MoneyTone.Positive,
                )
                LabeledMoney(
                    label = stringResource(Res.string.screens_insights_cashflow_expense),
                    text = formatMoney(month.expense),
                    tone = MoneyTone.Negative,
                )
                LabeledMoney(
                    label = stringResource(Res.string.screens_insights_cashflow_net),
                    text = formatSignedMoney(month.net),
                    tone = if (month.net >= 0.0) MoneyTone.Positive else MoneyTone.Negative,
                )
            }
        }
    }
}

@Composable
private fun LabeledMoney(label: String, text: String, tone: MoneyTone) {
    val sp = MaterialTheme.spacing
    Row(horizontalArrangement = Arrangement.spacedBy(sp.sm), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        MoneyText(text = text, tone = tone, style = MaterialTheme.typography.bodyMedium)
    }
}
