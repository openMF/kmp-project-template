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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kpt.core.base.designsystem.component.HeroCard
import kpt.core.base.ui.screen.DefaultEmptyContent
import kpt.core.base.ui.screen.LocalScreenStateDefaults
import kpt.core.base.ui.screen.ScreenContent
import kpt.core.base.ui.screen.ScreenStateCta
import kpt.core.base.ui.screen.ScreenStateVisual
import kpt.core.designsystem.component.MoneyText
import kpt.core.designsystem.component.MoneyTone
import kpt.core.designsystem.theme.spacing
import kpt.core.model.ledger.TransactionType
import kpt.feature.transactions.generated.resources.Res
import kpt.feature.transactions.generated.resources.screens_transactions_list_back_cd
import kpt.feature.transactions.generated.resources.screens_transactions_list_budgets_action
import kpt.feature.transactions.generated.resources.screens_transactions_list_expense_label
import kpt.feature.transactions.generated.resources.screens_transactions_list_filter_all
import kpt.feature.transactions.generated.resources.screens_transactions_list_filter_expense
import kpt.feature.transactions.generated.resources.screens_transactions_list_filter_income
import kpt.feature.transactions.generated.resources.screens_transactions_list_income_label
import kpt.feature.transactions.generated.resources.screens_transactions_list_net_label
import kpt.feature.transactions.generated.resources.screens_transactions_list_new_fab_text
import kpt.feature.transactions.generated.resources.screens_transactions_list_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel as retainedKoinViewModel

/**
 * The transactions list: a month-summary hero (income / expense / net) above the month's
 * transactions, grouped by day with a per-day subtotal, income tinted positive and expense negative.
 * Filter chips narrow the list in-state; an "Add transaction" FAB and a "Budgets" top-bar action.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionsListScreen(
    onBackClick: () -> Unit,
    onAddTransactionClick: () -> Unit,
    onTransactionClick: (transactionId: String) -> Unit,
    onBudgetsClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TransactionsListViewModel = retainedKoinViewModel(),
) {
    val sp = MaterialTheme.spacing
    val summary by viewModel.monthSummary.collectAsStateWithLifecycle()
    val filter = viewModel.filter

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(Res.string.screens_transactions_list_title),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.screens_transactions_list_back_cd),
                        )
                    }
                },
                actions = {
                    TextButton(
                        onClick = onBudgetsClick,
                        modifier = Modifier.testTag(TestTags.TransactionsList.BUDGETS_ACTION),
                    ) {
                        Text(stringResource(Res.string.screens_transactions_list_budgets_action))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddTransactionClick,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text(stringResource(Res.string.screens_transactions_list_new_fab_text)) },
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.testTag(TestTags.TransactionsList.FAB),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        ScreenContent(
            stream = viewModel.transactions,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            empty = {
                DefaultEmptyContent(
                    config = LocalScreenStateDefaults.current.empty.copy(
                        visual = ScreenStateVisual.Vector(Icons.AutoMirrored.Filled.ReceiptLong),
                        cta = ScreenStateCta(
                            label = stringResource(Res.string.screens_transactions_list_new_fab_text),
                            onClick = onAddTransactionClick,
                        ),
                    ),
                )
            },
        ) { ui, _ ->
            val visible = ui.transactions.filter { txn ->
                when (filter) {
                    TransactionFilter.ALL -> true
                    TransactionFilter.INCOME -> txn.type == TransactionType.INCOME
                    TransactionFilter.EXPENSE -> txn.type == TransactionType.EXPENSE
                }
            }
            val days = visible.groupBy { formatDayLabel(it.occurredAtMs) }.entries.toList()
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = sp.lg)
                    .testTag(TestTags.TransactionsList.LIST),
                contentPadding = PaddingValues(top = sp.sm, bottom = sp.xxl),
                verticalArrangement = Arrangement.spacedBy(sp.md),
            ) {
                item(key = "summary") { MonthSummaryHero(summary.income, summary.expense, summary.net) }
                item(key = "filters") {
                    FilterChipRow(selected = filter, onSelect = viewModel::onFilterChange)
                }
                days.forEach { (dayLabel, dayTxns) ->
                    item(key = "day_$dayLabel") {
                        DayHeader(label = dayLabel, subtotal = dayTxns.sumOf { it.signedAmount })
                    }
                    items(items = dayTxns, key = { it.id }) { txn ->
                        TransactionRowCard(
                            transaction = txn,
                            onClick = { onTransactionClick(txn.id) },
                            modifier = Modifier.testTag("${TestTags.TransactionsList.ROW}_${txn.id}"),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthSummaryHero(income: Double, expense: Double, net: Double) {
    val sp = MaterialTheme.spacing
    HeroCard(modifier = Modifier.testTag(TestTags.TransactionsList.SUMMARY)) {
        Column(verticalArrangement = Arrangement.spacedBy(sp.sm)) {
            Text(
                text = stringResource(Res.string.screens_transactions_list_net_label),
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                text = formatSignedMoney(net),
                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(sp.xl)) {
                SummaryStat(stringResource(Res.string.screens_transactions_list_income_label), formatMoney(income))
                SummaryStat(stringResource(Res.string.screens_transactions_list_expense_label), formatMoney(expense))
            }
        }
    }
}

@Composable
private fun SummaryStat(label: String, value: String) {
    Column {
        Text(text = label, style = MaterialTheme.typography.labelSmall)
        Text(text = value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FilterChipRow(selected: TransactionFilter, onSelect: (TransactionFilter) -> Unit) {
    val sp = MaterialTheme.spacing
    Row(
        modifier = Modifier.fillMaxWidth().testTag(TestTags.TransactionsList.FILTERS),
        horizontalArrangement = Arrangement.spacedBy(sp.sm),
    ) {
        FilterChip(
            selected = selected == TransactionFilter.ALL,
            onClick = { onSelect(TransactionFilter.ALL) },
            label = { Text(stringResource(Res.string.screens_transactions_list_filter_all)) },
        )
        FilterChip(
            selected = selected == TransactionFilter.INCOME,
            onClick = { onSelect(TransactionFilter.INCOME) },
            label = { Text(stringResource(Res.string.screens_transactions_list_filter_income)) },
        )
        FilterChip(
            selected = selected == TransactionFilter.EXPENSE,
            onClick = { onSelect(TransactionFilter.EXPENSE) },
            label = { Text(stringResource(Res.string.screens_transactions_list_filter_expense)) },
        )
    }
}

@Composable
private fun DayHeader(label: String, subtotal: Double) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        MoneyText(
            text = formatSignedMoney(subtotal),
            tone = if (subtotal < 0) MoneyTone.Negative else MoneyTone.Positive,
            style = MaterialTheme.typography.labelMedium,
        )
    }
}
