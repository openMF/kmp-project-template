/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.debts.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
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
import kpt.core.model.debts.PayoffStrategy
import kpt.core.model.debts.debtPayoffOf
import kpt.core.model.debts.orderByStrategy
import kpt.feature.debts.generated.resources.Res
import kpt.feature.debts.generated.resources.screens_debts_list_back_cd
import kpt.feature.debts.generated.resources.screens_debts_list_new_fab_text
import kpt.feature.debts.generated.resources.screens_debts_list_strategy_avalanche
import kpt.feature.debts.generated.resources.screens_debts_list_strategy_snowball
import kpt.feature.debts.generated.resources.screens_debts_list_title
import kpt.feature.debts.generated.resources.screens_debts_list_total_owed_label
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel as retainedKoinViewModel

/**
 * The debts list: a total-owed hero, an Avalanche/Snowball strategy toggle that reorders the cards,
 * and a debt card per debt (kind chip, balance, APR, payoff bar). An "Add debt" FAB; tap → detail.
 * Built to the Stitch frame `screens/debts/stitch/content.html`.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DebtsListScreen(
    onBackClick: () -> Unit,
    onAddDebtClick: () -> Unit,
    onDebtClick: (debtId: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DebtsListViewModel = retainedKoinViewModel(),
) {
    val sp = MaterialTheme.spacing
    val totalOwed by viewModel.totalOwed.collectAsStateWithLifecycle()
    val strategy = viewModel.strategy

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(Res.string.screens_debts_list_title),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.screens_debts_list_back_cd),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddDebtClick,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text(stringResource(Res.string.screens_debts_list_new_fab_text)) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag(TestTags.DebtsList.FAB),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        ScreenContent(
            stream = viewModel.debts,
            modifier = Modifier.fillMaxSize().padding(padding),
            empty = {
                DefaultEmptyContent(
                    config = LocalScreenStateDefaults.current.empty.copy(
                        visual = ScreenStateVisual.Vector(Icons.Filled.CreditCard),
                        cta = ScreenStateCta(
                            label = stringResource(Res.string.screens_debts_list_new_fab_text),
                            onClick = onAddDebtClick,
                        ),
                    ),
                )
            },
        ) { ui, _ ->
            val now = viewModel.nowMs()
            val ordered = orderByStrategy(ui.debts, strategy)
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = sp.lg).testTag(TestTags.DebtsList.LIST),
                contentPadding = PaddingValues(top = sp.sm, bottom = sp.xxl),
                verticalArrangement = Arrangement.spacedBy(sp.md),
            ) {
                item(key = "hero") { TotalOwedHero(totalOwed) }
                item(key = "strategy") {
                    StrategyToggle(selected = strategy, onSelect = viewModel::onStrategyChange)
                }
                items(items = ordered, key = { it.id }) { debt ->
                    DebtCard(
                        payoff = debtPayoffOf(debt, now),
                        onClick = { onDebtClick(debt.id) },
                        modifier = Modifier.testTag("${TestTags.DebtsList.ROW}_${debt.id}"),
                    )
                }
            }
        }
    }
}

@Composable
private fun TotalOwedHero(totalOwed: Double) {
    val sp = MaterialTheme.spacing
    HeroCard(modifier = Modifier.testTag(TestTags.DebtsList.HERO)) {
        Column(verticalArrangement = Arrangement.spacedBy(sp.xs)) {
            Text(
                text = stringResource(Res.string.screens_debts_list_total_owed_label),
                style = MaterialTheme.typography.bodyMedium,
            )
            MoneyText(
                text = formatMoney(totalOwed),
                tone = MoneyTone.Neutral,
                style = MaterialTheme.typography.headlineLarge,
                weight = FontWeight.Bold,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StrategyToggle(selected: PayoffStrategy, onSelect: (PayoffStrategy) -> Unit) {
    SingleChoiceSegmentedButtonRow(
        modifier = Modifier.fillMaxWidth().testTag(TestTags.DebtsList.STRATEGY),
    ) {
        SegmentedButton(
            selected = selected == PayoffStrategy.AVALANCHE,
            onClick = { onSelect(PayoffStrategy.AVALANCHE) },
            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
        ) { Text(stringResource(Res.string.screens_debts_list_strategy_avalanche)) }
        SegmentedButton(
            selected = selected == PayoffStrategy.SNOWBALL,
            onClick = { onSelect(PayoffStrategy.SNOWBALL) },
            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
        ) { Text(stringResource(Res.string.screens_debts_list_strategy_snowball)) }
    }
}
