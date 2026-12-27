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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kpt.core.base.designsystem.component.AppCard
import kpt.core.base.store.screen.ScreenState
import kpt.core.base.store.submit.SubmitState
import kpt.core.base.ui.screen.ScreenContent
import kpt.core.designsystem.chart.KptSparkline
import kpt.core.designsystem.component.MoneyText
import kpt.core.designsystem.component.MoneyTone
import kpt.core.designsystem.theme.spacing
import kpt.core.model.investments.Holding
import kpt.core.model.investments.Quote
import kpt.core.model.investments.positionValueOf
import kpt.feature.investments.generated.resources.Res
import kpt.feature.investments.generated.resources.screens_investments_detail_back_cd
import kpt.feature.investments.generated.resources.screens_investments_detail_cost_basis
import kpt.feature.investments.generated.resources.screens_investments_detail_delete_cancel
import kpt.feature.investments.generated.resources.screens_investments_detail_delete_cd
import kpt.feature.investments.generated.resources.screens_investments_detail_delete_confirm
import kpt.feature.investments.generated.resources.screens_investments_detail_delete_message
import kpt.feature.investments.generated.resources.screens_investments_detail_delete_title
import kpt.feature.investments.generated.resources.screens_investments_detail_edit_cd
import kpt.feature.investments.generated.resources.screens_investments_detail_market_value
import kpt.feature.investments.generated.resources.screens_investments_detail_price
import kpt.feature.investments.generated.resources.screens_investments_detail_quantity
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/**
 * One holding in detail: a value hero (market value, gain/loss ±%, live price + day change), a
 * simple price line, cost basis + quantity, and edit / delete. Built to the Stitch frame.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HoldingDetailScreen(
    holdingId: String,
    onBackClick: () -> Unit,
    onEditClick: (holdingId: String) -> Unit,
    onDeleted: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HoldingDetailViewModel = koinViewModel(key = holdingId) { parametersOf(holdingId) },
) {
    val quote by viewModel.quote.collectAsStateWithLifecycle()
    val deleteState by viewModel.deleteSubmit.state.collectAsStateWithLifecycle()
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(deleteState) {
        if (deleteState is SubmitState.Submitted<*>) onDeleted()
    }

    Scaffold(
        modifier = modifier.testTag(TestTags.HoldingDetail.SCAFFOLD),
        topBar = {
            TopAppBar(
                title = { HoldingDetailTitle(viewModel) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.screens_investments_detail_back_cd),
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { onEditClick(holdingId) },
                        modifier = Modifier.testTag(TestTags.HoldingDetail.EDIT),
                    ) {
                        Icon(Icons.Filled.Edit, stringResource(Res.string.screens_investments_detail_edit_cd))
                    }
                    IconButton(
                        onClick = { showDeleteDialog = true },
                        modifier = Modifier.testTag(TestTags.HoldingDetail.DELETE),
                    ) {
                        Icon(Icons.Filled.Delete, stringResource(Res.string.screens_investments_detail_delete_cd))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        ScreenContent(
            stream = viewModel.holding,
            modifier = Modifier.fillMaxSize().padding(padding),
        ) { ui, _ ->
            val position = positionValueOf(ui.holding, quote)
            val sp = MaterialTheme.spacing
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = sp.lg),
                contentPadding = PaddingValues(top = sp.sm, bottom = sp.xxl),
                verticalArrangement = Arrangement.spacedBy(sp.lg),
            ) {
                item(key = "hero") {
                    ValueHero(
                        marketValue = position.marketValue,
                        gainLoss = position.gainLoss,
                        gainLossPercent = position.gainLossPercent,
                        quote = quote,
                    )
                }
                item(key = "chart") { PriceLine(quote) }
                item(key = "basis") { BasisCard(ui.holding) }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(stringResource(Res.string.screens_investments_detail_delete_title)) },
            text = { Text(stringResource(Res.string.screens_investments_detail_delete_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        viewModel.delete()
                    },
                    modifier = Modifier.testTag(TestTags.HoldingDetail.DELETE_CONFIRM),
                ) {
                    Text(stringResource(Res.string.screens_investments_detail_delete_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(stringResource(Res.string.screens_investments_detail_delete_cancel))
                }
            },
        )
    }
}

@Composable
private fun HoldingDetailTitle(viewModel: HoldingDetailViewModel) {
    val state by viewModel.holding.state.collectAsStateWithLifecycle(initialValue = ScreenState.Loading)
    val symbol = (state as? ScreenState.Content<HoldingDetailUiState>)?.data?.holding?.symbol
    Text(
        text = symbol?.uppercase().orEmpty(),
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
    )
}

@Composable
private fun ValueHero(marketValue: Double, gainLoss: Double, gainLossPercent: Double, quote: Quote?) {
    val sp = MaterialTheme.spacing
    AppCard(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(sp.sm)) {
            Text(
                text = stringResource(Res.string.screens_investments_detail_market_value),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            MoneyText(
                text = if (quote != null) formatMoney(marketValue) else "—",
                tone = MoneyTone.Neutral,
                style = MaterialTheme.typography.headlineLarge,
                weight = FontWeight.Bold,
            )
            if (quote != null) {
                val gl = "${formatSignedMoney(gainLoss)} (${formatSignedPercent(gainLossPercent)})"
                MoneyText(text = gl, tone = toneFor(gainLoss), style = MaterialTheme.typography.bodyMedium)
                val priceText = stringResource(
                    Res.string.screens_investments_detail_price,
                    formatMoney(quote.price),
                    formatSignedPercent(quote.dayChangePercent / 100.0),
                )
                Text(
                    text = priceText,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun PriceLine(quote: Quote?) {
    if (quote == null) return
    // A two-point line from yesterday's close (derived from the day change) to the live price.
    val fraction = quote.dayChangePercent / 100.0
    val prevClose = if (fraction <= -1.0) quote.price else quote.price / (1 + fraction)
    KptSparkline(
        values = listOf(prevClose, quote.price),
        modifier = Modifier.fillMaxWidth().height(64.dp),
        color = if (quote.dayChangePercent >= 0.0) {
            MaterialTheme.colorScheme.tertiary
        } else {
            MaterialTheme.colorScheme.error
        },
    )
}

@Composable
private fun BasisCard(holding: Holding) {
    val sp = MaterialTheme.spacing
    AppCard(containerColor = MaterialTheme.colorScheme.surface) {
        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(sp.sm)) {
            BasisRow(
                label = stringResource(Res.string.screens_investments_detail_quantity),
                value = holding.quantity.toString(),
            )
            BasisRow(
                label = stringResource(Res.string.screens_investments_detail_cost_basis),
                value = formatMoney(holding.costBasisPerUnit),
            )
        }
    }
}

@Composable
private fun BasisRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(text = value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
    }
}
