/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.accounts.ui

import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kpt.core.base.designsystem.component.HeroCard
import kpt.core.base.ui.screen.ScreenContent
import kpt.core.designsystem.theme.spacing
import kpt.feature.accounts.generated.resources.Res
import kpt.feature.accounts.generated.resources.screens_accounts_list_accounts_label
import kpt.feature.accounts.generated.resources.screens_accounts_list_assets_label
import kpt.feature.accounts.generated.resources.screens_accounts_list_back_cd
import kpt.feature.accounts.generated.resources.screens_accounts_list_count_plural
import kpt.feature.accounts.generated.resources.screens_accounts_list_count_single
import kpt.feature.accounts.generated.resources.screens_accounts_list_freshness_fresh
import kpt.feature.accounts.generated.resources.screens_accounts_list_liabilities_label
import kpt.feature.accounts.generated.resources.screens_accounts_list_networth_label
import kpt.feature.accounts.generated.resources.screens_accounts_list_new_fab_text
import kpt.feature.accounts.generated.resources.screens_accounts_list_section_title
import kpt.feature.accounts.generated.resources.screens_accounts_list_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel as retainedKoinViewModel

/**
 * The accounts list: a net-worth hero (assets minus liabilities + a trend sparkline) above the
 * user's accounts, grouped-by-kind order, with an "Add account" FAB. The list is read-only — a row
 * tap navigates to detail, and all mutation lives on the detail / add-edit screens.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountsListScreen(
    onBackClick: () -> Unit,
    onAddAccountClick: () -> Unit,
    onAccountClick: (accountId: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AccountsListViewModel = retainedKoinViewModel(),
) {
    val sp = MaterialTheme.spacing
    val trend by viewModel.netWorthTrend.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(Res.string.screens_accounts_list_title),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.screens_accounts_list_back_cd),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddAccountClick,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text(stringResource(Res.string.screens_accounts_list_new_fab_text)) },
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.testTag(TestTags.AccountsList.FAB),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        ScreenContent(
            stream = viewModel.accounts,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) { ui, _ ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = sp.lg)
                    .testTag(TestTags.AccountsList.LIST),
                contentPadding = PaddingValues(top = sp.sm, bottom = sp.xxl),
                verticalArrangement = Arrangement.spacedBy(sp.md),
            ) {
                item(key = "net_worth") {
                    NetWorthHero(ui = ui, trend = trend)
                }
                item(key = "section") {
                    SectionHeader(count = ui.accounts.size)
                }
                items(items = ui.accounts, key = { it.id }) { account ->
                    AccountRowCard(
                        account = account,
                        onClick = { onAccountClick(account.id) },
                        modifier = Modifier.testTag("${TestTags.AccountsList.ROW}_${account.id}"),
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(count: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(Res.string.screens_accounts_list_section_title),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = accountCountText(count),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun accountCountText(count: Int): String = stringResource(
    if (count == 1) Res.string.screens_accounts_list_count_single else Res.string.screens_accounts_list_count_plural,
    count,
)

@Composable
internal fun NetWorthHero(ui: AccountsListUiState, trend: List<Double>) {
    val sp = MaterialTheme.spacing
    HeroCard(modifier = Modifier.testTag(TestTags.AccountsList.NET_WORTH)) {
        Column(verticalArrangement = Arrangement.spacedBy(sp.sm)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(sp.sm)) {
                Text(
                    text = stringResource(Res.string.screens_accounts_list_networth_label),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = stringResource(Res.string.screens_accounts_list_freshness_fresh),
                    style = MaterialTheme.typography.labelSmall,
                )
            }
            Text(
                text = formatMoney(ui.netWorth),
                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(sp.xl),
            ) {
                HeroStat(
                    label = stringResource(Res.string.screens_accounts_list_assets_label),
                    value = formatMoney(ui.totalAssets),
                )
                HeroStat(
                    label = stringResource(Res.string.screens_accounts_list_liabilities_label),
                    value = formatMoney(ui.totalLiabilities),
                )
                HeroStat(
                    label = stringResource(Res.string.screens_accounts_list_accounts_label),
                    value = ui.accounts.size.toString(),
                )
            }
            if (trend.size >= 2) {
                Sparkline(
                    points = trend,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp),
                )
            }
        }
    }
}

@Composable
private fun HeroStat(label: String, value: String) {
    Column {
        Text(text = label, style = MaterialTheme.typography.labelSmall)
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
        )
    }
}

/** A minimal trend sparkline (`designsystem/chart` SparklineGeometry): a polyline over the points. */
@Composable
internal fun Sparkline(points: List<Double>, modifier: Modifier = Modifier) {
    val lineColor = MaterialTheme.colorScheme.onPrimary
    Canvas(modifier = modifier) {
        if (points.size < 2) return@Canvas
        val min = points.min()
        val max = points.max()
        val range = (max - min).takeIf { it != 0.0 } ?: 1.0
        val stepX = size.width / (points.size - 1)
        val path = Path()
        points.forEachIndexed { index, value ->
            val x = stepX * index
            val y = size.height - ((value - min) / range * size.height).toFloat()
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(path = path, color = lineColor, style = Stroke(width = 3f))
        val lastX = stepX * (points.size - 1)
        val lastY = size.height - ((points.last() - min) / range * size.height).toFloat()
        drawCircle(color = lineColor, radius = 4f, center = Offset(lastX, lastY))
    }
}
