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

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kpt.core.base.designsystem.component.HeroCard
import kpt.core.base.ui.screen.ScreenContent
import kpt.core.designsystem.component.MoneyText
import kpt.core.designsystem.component.MoneyTone
import kpt.core.designsystem.theme.spacing
import kpt.core.model.investments.PortfolioSummary
import kpt.core.model.investments.Quote
import kpt.core.model.investments.WatchSymbol
import kpt.core.model.investments.portfolioSummaryOf
import kpt.core.model.investments.positionValueOf
import kpt.feature.investments.generated.resources.Res
import kpt.feature.investments.generated.resources.screens_investments_list_add_watch
import kpt.feature.investments.generated.resources.screens_investments_list_back_cd
import kpt.feature.investments.generated.resources.screens_investments_list_empty_cta
import kpt.feature.investments.generated.resources.screens_investments_list_new_fab_text
import kpt.feature.investments.generated.resources.screens_investments_list_stale
import kpt.feature.investments.generated.resources.screens_investments_list_title
import kpt.feature.investments.generated.resources.screens_investments_list_today
import kpt.feature.investments.generated.resources.screens_investments_list_total_label
import kpt.feature.investments.generated.resources.screens_investments_list_watchlist_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel as retainedKoinViewModel

/**
 * The portfolio list: a value hero (total value, total gain/loss, today's change, staleness note),
 * holding cards folded from holdings × live quotes, and a watchlist strip. An "Add holding" FAB; tap
 * a card → detail. Built to the Stitch frame `screens/investments/stitch/content.html`.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PortfolioListScreen(
    onBackClick: () -> Unit,
    onAddHoldingClick: () -> Unit,
    onHoldingClick: (holdingId: String) -> Unit,
    onAddWatchClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PortfolioListViewModel = retainedKoinViewModel(),
) {
    val sp = MaterialTheme.spacing
    val quotes by viewModel.quotes.collectAsStateWithLifecycle()
    val watchlist by viewModel.watchlist.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(Res.string.screens_investments_list_title),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.screens_investments_list_back_cd),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddHoldingClick,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text(stringResource(Res.string.screens_investments_list_new_fab_text)) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag(TestTags.PortfolioList.FAB),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        ScreenContent(
            stream = viewModel.holdings,
            modifier = Modifier.fillMaxSize().padding(padding),
        ) { ui, _ ->
            val positions = ui.holdings.map { positionValueOf(it, quotes[it.symbol]) }
            val summary = portfolioSummaryOf(positions)
            val asOf = quotes.values.minOfOrNull { it.asOfMs }
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = sp.lg).testTag(TestTags.PortfolioList.LIST),
                contentPadding = PaddingValues(top = sp.sm, bottom = sp.xxl),
                verticalArrangement = Arrangement.spacedBy(sp.md),
            ) {
                item(key = "hero") { PortfolioHero(summary = summary, asOfMs = asOf) }
                item(key = "watchlist") {
                    WatchlistStrip(watchlist = watchlist, quotes = quotes, onAddClick = onAddWatchClick)
                }
                if (ui.holdings.isEmpty()) {
                    item(key = "empty") {
                        Text(
                            text = stringResource(Res.string.screens_investments_list_empty_cta),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.fillMaxWidth().padding(vertical = sp.lg),
                        )
                    }
                } else {
                    items(items = positions, key = { it.holding.id }) { position ->
                        HoldingCard(
                            position = position,
                            onClick = { onHoldingClick(position.holding.id) },
                            modifier = Modifier.testTag("${TestTags.PortfolioList.ROW}_${position.holding.id}"),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PortfolioHero(summary: PortfolioSummary, asOfMs: Long?) {
    val sp = MaterialTheme.spacing
    HeroCard(modifier = Modifier.testTag(TestTags.PortfolioList.HERO)) {
        Column(verticalArrangement = Arrangement.spacedBy(sp.xs)) {
            Text(
                text = stringResource(Res.string.screens_investments_list_total_label),
                style = MaterialTheme.typography.bodyMedium,
            )
            MoneyText(
                text = formatMoney(summary.totalValue),
                tone = MoneyTone.Neutral,
                style = MaterialTheme.typography.headlineLarge,
                weight = FontWeight.Bold,
            )
            val gainMoney = formatSignedMoney(summary.totalGainLoss)
            val gainPct = formatSignedPercent(summary.totalGainLossPercent)
            MoneyText(
                text = "$gainMoney ($gainPct)",
                tone = toneFor(summary.totalGainLoss),
                style = MaterialTheme.typography.bodyMedium,
            )
            val todayText = stringResource(
                Res.string.screens_investments_list_today,
                formatSignedMoney(summary.todayChange),
            )
            MoneyText(
                text = todayText,
                tone = toneFor(summary.todayChange),
                style = MaterialTheme.typography.labelMedium,
            )
            if (asOfMs != null) {
                Text(
                    text = stringResource(Res.string.screens_investments_list_stale, formatAsOf(asOfMs)),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun WatchlistStrip(
    watchlist: List<WatchSymbol>,
    quotes: Map<String, Quote>,
    onAddClick: () -> Unit,
) {
    val sp = MaterialTheme.spacing
    Column(
        modifier = Modifier.fillMaxWidth().testTag(TestTags.PortfolioList.WATCHLIST),
        verticalArrangement = Arrangement.spacedBy(sp.xs),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(Res.string.screens_investments_list_watchlist_title),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            TextButton(onClick = onAddClick, modifier = Modifier.testTag(TestTags.PortfolioList.WATCHLIST_ADD)) {
                Text(stringResource(Res.string.screens_investments_list_add_watch))
            }
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(sp.sm)) {
            items(items = watchlist, key = { it.id }) { w ->
                WatchChip(symbol = w.symbol, quote = quotes[w.symbol])
            }
        }
    }
}

@Composable
private fun WatchChip(symbol: String, quote: Quote?) {
    val sp = MaterialTheme.spacing
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = sp.md, vertical = sp.sm),
            verticalArrangement = Arrangement.spacedBy(sp.xs),
        ) {
            Text(
                text = symbol.uppercase(),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            )
            if (quote != null) {
                MoneyText(
                    text = formatMoney(quote.price),
                    tone = MoneyTone.Neutral,
                    style = MaterialTheme.typography.labelMedium,
                )
                MoneyText(
                    text = formatSignedPercent(quote.dayChangePercent / 100.0),
                    tone = toneFor(quote.dayChangePercent),
                    style = MaterialTheme.typography.labelSmall,
                )
            } else {
                Text(
                    text = "—",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
