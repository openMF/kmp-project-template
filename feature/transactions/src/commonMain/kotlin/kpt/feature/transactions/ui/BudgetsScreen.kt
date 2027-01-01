/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.transactions.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Category
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kpt.core.base.designsystem.component.HeroCard
import kpt.core.base.ui.screen.DefaultEmptyContent
import kpt.core.base.ui.screen.LocalScreenStateDefaults
import kpt.core.base.ui.screen.ScreenContent
import kpt.core.base.ui.screen.ScreenStateCta
import kpt.core.base.ui.screen.ScreenStateVisual
import kpt.core.designsystem.theme.spacing
import kpt.core.model.ledger.BudgetSummary
import kpt.feature.transactions.generated.resources.Res
import kpt.feature.transactions.generated.resources.screens_budgets_back_cd
import kpt.feature.transactions.generated.resources.screens_budgets_new_fab_text
import kpt.feature.transactions.generated.resources.screens_budgets_spent_label
import kpt.feature.transactions.generated.resources.screens_budgets_summary_remaining
import kpt.feature.transactions.generated.resources.screens_budgets_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel as retainedKoinViewModel

/**
 * The budgets overview: a budget-summary hero (total spent vs budgeted) above per-category
 * spend-vs-limit cards, each with a progress bar tinted over-budget. A "Set budget" FAB opens the
 * editor; tapping a card edits that category's monthly limit.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetsScreen(
    onBackClick: () -> Unit,
    onSetBudgetClick: () -> Unit,
    onBudgetClick: (categoryName: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BudgetsViewModel = retainedKoinViewModel(),
) {
    val sp = MaterialTheme.spacing
    val rows by viewModel.categorySpend.collectAsStateWithLifecycle()
    val summary by viewModel.summary.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(Res.string.screens_budgets_title),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.screens_budgets_back_cd),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onSetBudgetClick,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text(stringResource(Res.string.screens_budgets_new_fab_text)) },
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.testTag(TestTags.Budgets.FAB),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        ScreenContent(
            stream = viewModel.budgets,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            empty = {
                DefaultEmptyContent(
                    config = LocalScreenStateDefaults.current.empty.copy(
                        visual = ScreenStateVisual.Vector(Icons.Filled.Category),
                        cta = ScreenStateCta(
                            label = stringResource(Res.string.screens_budgets_new_fab_text),
                            onClick = onSetBudgetClick,
                        ),
                    ),
                )
            },
        ) { _, _ ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = sp.lg)
                    .testTag(TestTags.Budgets.LIST),
                contentPadding = PaddingValues(top = sp.sm, bottom = sp.xxl),
                verticalArrangement = Arrangement.spacedBy(sp.md),
            ) {
                item(key = "summary") { BudgetSummaryHero(summary) }
                items(items = rows, key = { it.category.name }) { spend ->
                    CategorySpendCard(
                        spend = spend,
                        onClick = { onBudgetClick(spend.category.name) },
                        modifier = Modifier.testTag("${TestTags.Budgets.ROW}_${spend.category.name}"),
                    )
                }
            }
        }
    }
}

@Composable
private fun BudgetSummaryHero(summary: BudgetSummary) {
    val sp = MaterialTheme.spacing
    HeroCard(modifier = Modifier.testTag(TestTags.Budgets.SUMMARY)) {
        Column(verticalArrangement = Arrangement.spacedBy(sp.sm)) {
            Text(
                text = stringResource(Res.string.screens_budgets_spent_label),
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                text = "${formatMoney(summary.totalSpent)} / ${formatMoney(summary.totalBudgeted)}",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            )
            LinearProgressIndicator(
                progress = { summary.progress.coerceIn(0.0, 1.0).toFloat() },
                modifier = Modifier.fillMaxWidth().height(8.dp),
                color = MaterialTheme.colorScheme.onPrimary,
                trackColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.3f),
            )
            Text(
                text = stringResource(Res.string.screens_budgets_summary_remaining, formatMoney(summary.remaining)),
                style = MaterialTheme.typography.labelMedium,
            )
        }
    }
}
