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
import androidx.compose.material3.LinearProgressIndicator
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
import kpt.core.base.designsystem.component.HeroCard
import kpt.core.base.ui.screen.ScreenContent
import kpt.core.designsystem.chart.DonutSlice
import kpt.core.designsystem.chart.KptDonutChart
import kpt.core.designsystem.component.MoneyText
import kpt.core.designsystem.component.MoneyTone
import kpt.core.designsystem.theme.spacing
import kpt.core.model.insights.CategorySpend
import kpt.core.model.insights.InsightsPeriod
import kpt.feature.insights.generated.resources.Res
import kpt.feature.insights.generated.resources.screens_insights_category_back_cd
import kpt.feature.insights.generated.resources.screens_insights_category_empty
import kpt.feature.insights.generated.resources.screens_insights_category_title
import kpt.feature.insights.generated.resources.screens_insights_category_total_label
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/**
 * Spending-by-category drill-down: a donut of the period's expense split and a sorted row list
 * (category, amount, % of total, mini bar). Built to the Stitch `spending-by-category` frame.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpendingByCategoryScreen(
    period: InsightsPeriod,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SpendingByCategoryViewModel = koinViewModel { parametersOf(period) },
) {
    val sp = MaterialTheme.spacing

    Scaffold(
        modifier = modifier.testTag(TestTags.SpendingByCategory.SCAFFOLD),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(Res.string.screens_insights_category_title),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.screens_insights_category_back_cd),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        ScreenContent(
            stream = viewModel.breakdown,
            modifier = Modifier.fillMaxSize().padding(padding),
        ) { breakdown, _ ->
            if (breakdown.categories.isEmpty()) {
                Text(
                    text = stringResource(Res.string.screens_insights_category_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = sp.lg, vertical = sp.xl),
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize()
                        .padding(horizontal = sp.lg)
                        .testTag(TestTags.SpendingByCategory.LIST),
                    contentPadding = PaddingValues(top = sp.sm, bottom = sp.xxl),
                    verticalArrangement = Arrangement.spacedBy(sp.md),
                ) {
                    item(key = "donut") {
                        DonutHeader(categories = breakdown.categories, total = breakdown.total)
                    }
                    items(items = breakdown.categories, key = { it.category.name }) { row ->
                        CategoryRow(
                            row = row,
                            modifier = Modifier.testTag("${TestTags.SpendingByCategory.ROW}_${row.category.name}"),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DonutHeader(categories: List<CategorySpend>, total: Double) {
    val sp = MaterialTheme.spacing
    HeroCard {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(sp.sm),
        ) {
            KptDonutChart(
                slices = categories.map { DonutSlice(label = categoryLabel(it.category), value = it.amount.toFloat()) },
                modifier = Modifier.height(180.dp),
            )
            Text(
                text = stringResource(Res.string.screens_insights_category_total_label),
                style = MaterialTheme.typography.labelMedium,
            )
            MoneyText(
                text = formatMoney(total),
                tone = MoneyTone.Neutral,
                style = MaterialTheme.typography.headlineSmall,
                weight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun CategoryRow(row: CategorySpend, modifier: Modifier = Modifier) {
    val sp = MaterialTheme.spacing
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(sp.xs)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = categoryLabel(row.category),
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(sp.sm), verticalAlignment = Alignment.CenterVertically) {
                MoneyText(
                    text = formatMoney(row.amount),
                    tone = MoneyTone.Neutral,
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = formatPercent(row.fractionOfTotal),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        LinearProgressIndicator(
            progress = { row.fractionOfTotal.toFloat() },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
