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
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import kpt.core.designsystem.component.MoneyText
import kpt.core.designsystem.component.MoneyTone
import kpt.core.designsystem.theme.spacing
import kpt.core.model.debts.DebtPayment
import kpt.core.model.debts.debtPayoffOf
import kpt.feature.debts.generated.resources.Res
import kpt.feature.debts.generated.resources.screens_debts_detail_add_payment
import kpt.feature.debts.generated.resources.screens_debts_detail_back_cd
import kpt.feature.debts.generated.resources.screens_debts_detail_balance_remaining
import kpt.feature.debts.generated.resources.screens_debts_detail_delete_cancel
import kpt.feature.debts.generated.resources.screens_debts_detail_delete_cd
import kpt.feature.debts.generated.resources.screens_debts_detail_delete_confirm
import kpt.feature.debts.generated.resources.screens_debts_detail_delete_message
import kpt.feature.debts.generated.resources.screens_debts_detail_delete_title
import kpt.feature.debts.generated.resources.screens_debts_detail_edit_cd
import kpt.feature.debts.generated.resources.screens_debts_detail_payments_title
import kpt.feature.debts.generated.resources.screens_debts_detail_percent_paid
import kpt.feature.debts.generated.resources.screens_debts_detail_projected
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/**
 * One debt in detail: a payoff hero (balance remaining, APR, progress, projected payoff), the
 * payment history, edit / delete, and a full-width "Log payment". Built to the Stitch frame
 * `screens/debts/stitch/goal-detail.content`-equivalent (`debt-detail`).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DebtDetailScreen(
    debtId: String,
    onBackClick: () -> Unit,
    onEditClick: (debtId: String) -> Unit,
    onAddPaymentClick: (debtId: String) -> Unit,
    onDeleted: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DebtDetailViewModel = koinViewModel(key = debtId) { parametersOf(debtId) },
) {
    val sp = MaterialTheme.spacing
    val payments by viewModel.payments.collectAsStateWithLifecycle()
    val deleteState by viewModel.deleteSubmit.state.collectAsStateWithLifecycle()
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(deleteState) {
        if (deleteState is SubmitState.Submitted<*>) onDeleted()
    }

    Scaffold(
        modifier = modifier.testTag(TestTags.DebtDetail.SCAFFOLD),
        topBar = {
            TopAppBar(
                title = { DebtDetailTitle(viewModel) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.screens_debts_detail_back_cd),
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { onEditClick(debtId) },
                        modifier = Modifier.testTag(TestTags.DebtDetail.EDIT),
                    ) {
                        Icon(Icons.Filled.Edit, stringResource(Res.string.screens_debts_detail_edit_cd))
                    }
                    IconButton(
                        onClick = { showDeleteDialog = true },
                        modifier = Modifier.testTag(TestTags.DebtDetail.DELETE),
                    ) {
                        Icon(Icons.Filled.Delete, stringResource(Res.string.screens_debts_detail_delete_cd))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        ScreenContent(
            stream = viewModel.debt,
            modifier = Modifier.fillMaxSize().padding(padding),
        ) { ui, _ ->
            val payoff = debtPayoffOf(ui.debt, viewModel.nowMs())
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = sp.lg),
                contentPadding = PaddingValues(top = sp.sm, bottom = sp.xxl),
                verticalArrangement = Arrangement.spacedBy(sp.lg),
            ) {
                item(key = "hero") {
                    PayoffHero(
                        balance = ui.debt.balance,
                        apr = ui.debt.apr,
                        fraction = payoff.progress.toFloat(),
                        isPaidOff = payoff.isPaidOff,
                        projectedMs = payoff.projectedPayoffMs,
                    )
                }
                item(key = "add") {
                    Button(
                        onClick = { onAddPaymentClick(debtId) },
                        modifier = Modifier.fillMaxWidth().testTag(TestTags.DebtDetail.ADD_PAYMENT),
                    ) {
                        Text(stringResource(Res.string.screens_debts_detail_add_payment))
                    }
                }
                item(key = "payments_title") {
                    Text(
                        text = stringResource(Res.string.screens_debts_detail_payments_title),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    )
                }
                item(key = "payments") { PaymentsCard(payments) }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(stringResource(Res.string.screens_debts_detail_delete_title)) },
            text = { Text(stringResource(Res.string.screens_debts_detail_delete_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        viewModel.delete()
                    },
                    modifier = Modifier.testTag(TestTags.DebtDetail.DELETE_CONFIRM),
                ) {
                    Text(stringResource(Res.string.screens_debts_detail_delete_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(stringResource(Res.string.screens_debts_detail_delete_cancel))
                }
            },
        )
    }
}

@Composable
private fun DebtDetailTitle(viewModel: DebtDetailViewModel) {
    val state by viewModel.debt.state.collectAsStateWithLifecycle(initialValue = ScreenState.Loading)
    val name = (state as? ScreenState.Content<DebtDetailUiState>)?.data?.debt?.name
    Text(
        text = name.orEmpty(),
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
    )
}

@Composable
private fun PayoffHero(balance: Double, apr: Double, fraction: Float, isPaidOff: Boolean, projectedMs: Long?) {
    val sp = MaterialTheme.spacing
    AppCard(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(sp.md)) {
            Row(verticalAlignment = Alignment.Top) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(sp.xs)) {
                    MoneyText(
                        text = formatMoney(balance),
                        tone = MoneyTone.Neutral,
                        style = MaterialTheme.typography.headlineLarge,
                        weight = FontWeight.Bold,
                    )
                    Text(
                        text = stringResource(Res.string.screens_debts_detail_balance_remaining),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    text = formatApr(apr),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            LinearProgressIndicator(
                progress = { fraction },
                modifier = Modifier.fillMaxWidth().height(10.dp),
                color = if (isPaidOff) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = stringResource(Res.string.screens_debts_detail_percent_paid, (fraction * 100).toInt()),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                if (projectedMs != null) {
                    val projectedLabel = stringResource(
                        Res.string.screens_debts_detail_projected,
                        formatShortMonthYear(projectedMs),
                    )
                    Text(
                        text = projectedLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun PaymentsCard(payments: List<DebtPayment>) {
    val sp = MaterialTheme.spacing
    AppCard(
        containerColor = MaterialTheme.colorScheme.surface,
        contentPadding = PaddingValues(0.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            payments.forEachIndexed { index, p ->
                if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = sp.md, vertical = sp.md),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MoneyText(
                        text = formatMoney(p.amount),
                        tone = MoneyTone.Neutral,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = formatDayLabel(p.paidAtMs),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
