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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kpt.core.base.designsystem.component.AppCard
import kpt.core.base.designsystem.component.HeroCard
import kpt.core.base.store.screen.ScreenState
import kpt.core.base.ui.screen.ScreenContent
import kpt.core.designsystem.component.MoneyText
import kpt.core.designsystem.component.MoneyTone
import kpt.core.designsystem.component.StatusChip
import kpt.core.designsystem.component.StatusChipIntent
import kpt.core.designsystem.theme.spacing
import kpt.core.model.money.Account
import kpt.core.model.money.BalanceSnapshot
import kpt.feature.accounts.generated.resources.Res
import kpt.feature.accounts.generated.resources.screens_accounts_detail_back_cd
import kpt.feature.accounts.generated.resources.screens_accounts_detail_balance_label
import kpt.feature.accounts.generated.resources.screens_accounts_detail_delete_cancel
import kpt.feature.accounts.generated.resources.screens_accounts_detail_delete_cd
import kpt.feature.accounts.generated.resources.screens_accounts_detail_delete_confirm
import kpt.feature.accounts.generated.resources.screens_accounts_detail_delete_dialog_message
import kpt.feature.accounts.generated.resources.screens_accounts_detail_delete_dialog_title
import kpt.feature.accounts.generated.resources.screens_accounts_detail_edit_cd
import kpt.feature.accounts.generated.resources.screens_accounts_detail_history_label
import kpt.feature.accounts.generated.resources.screens_accounts_detail_trend_label
import kpt.feature.accounts.generated.resources.screens_accounts_detail_update_balance
import kpt.feature.accounts.generated.resources.screens_accounts_detail_update_cancel
import kpt.feature.accounts.generated.resources.screens_accounts_detail_update_confirm
import kpt.feature.accounts.generated.resources.screens_accounts_detail_update_dialog_hint
import kpt.feature.accounts.generated.resources.screens_accounts_detail_update_dialog_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/**
 * One account's detail: a balance hero, the balance-trend sparkline, the balance-history list, and
 * "Update balance" / "Delete" actions (edit + delete also sit in the top bar). `ScreenContent` owns
 * Loading / Error; the balance snapshots are a separate flow for the trend + history.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountDetailScreen(
    accountId: String,
    onBackClick: () -> Unit,
    onEditClick: (accountId: String) -> Unit,
    onDeleted: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AccountDetailViewModel = koinViewModel(key = accountId) { parametersOf(accountId) },
) {
    val snapshots by viewModel.snapshots.collectAsStateWithLifecycle()
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showUpdateDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.testTag(TestTags.AccountDetail.SCAFFOLD),
        topBar = {
            AccountDetailTopBar(
                accountId = accountId,
                stream = viewModel,
                onBackClick = onBackClick,
                onEditClick = onEditClick,
                onDeleteClick = { showDeleteDialog = true },
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        ScreenContent(
            stream = viewModel.account,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) { account, _ ->
            AccountDetailContent(
                account = account,
                snapshots = snapshots,
                onUpdateBalanceClick = { showUpdateDialog = true },
            )
        }
    }

    if (showDeleteDialog) {
        DeleteAccountDialog(
            onConfirm = {
                viewModel.onDelete()
                showDeleteDialog = false
                onDeleted()
            },
            onDismiss = { showDeleteDialog = false },
        )
    }
    if (showUpdateDialog) {
        UpdateBalanceDialog(
            onConfirm = { amount ->
                viewModel.recordBalance(amount)
                showUpdateDialog = false
            },
            onDismiss = { showUpdateDialog = false },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AccountDetailTopBar(
    accountId: String,
    stream: AccountDetailViewModel,
    onBackClick: () -> Unit,
    onEditClick: (accountId: String) -> Unit,
    onDeleteClick: () -> Unit,
) {
    val account by stream.account.state.collectAsStateWithLifecycle(initialValue = ScreenState.Loading)
    val title = (account as? ScreenState.Content<Account>)?.data?.name.orEmpty()
    TopAppBar(
        title = {
            Text(
                title,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
            )
        },
        navigationIcon = {
            IconButton(onClick = onBackClick) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(Res.string.screens_accounts_detail_back_cd),
                )
            }
        },
        actions = {
            IconButton(
                onClick = { onEditClick(accountId) },
                modifier = Modifier.testTag(TestTags.AccountDetail.EDIT),
            ) {
                Icon(Icons.Filled.Edit, contentDescription = stringResource(Res.string.screens_accounts_detail_edit_cd))
            }
            IconButton(
                onClick = onDeleteClick,
                modifier = Modifier.testTag(TestTags.AccountDetail.DELETE),
            ) {
                Icon(
                    Icons.Filled.Delete,
                    contentDescription = stringResource(Res.string.screens_accounts_detail_delete_cd),
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
    )
}

@Composable
private fun AccountDetailContent(
    account: Account,
    snapshots: List<BalanceSnapshot>,
    onUpdateBalanceClick: () -> Unit,
) {
    val sp = MaterialTheme.spacing
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = sp.lg),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(top = sp.sm, bottom = sp.xxl),
        verticalArrangement = Arrangement.spacedBy(sp.md),
    ) {
        item(key = "balance") {
            HeroCard {
                Column(verticalArrangement = Arrangement.spacedBy(sp.xs)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(sp.sm)) {
                        Text(
                            text = stringResource(Res.string.screens_accounts_detail_balance_label),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        StatusChip(text = accountKindLabel(account.kind), intent = StatusChipIntent.Info)
                    }
                    Text(
                        text = formatMoney(account.currentBalance),
                        style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                    )
                }
            }
        }
        if (snapshots.size >= 2) {
            item(key = "trend") {
                AppCard(containerColor = MaterialTheme.colorScheme.surface) {
                    Column(verticalArrangement = Arrangement.spacedBy(sp.sm)) {
                        Text(
                            text = stringResource(Res.string.screens_accounts_detail_trend_label),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        DetailSparkline(
                            points = snapshots.map { it.amount }.reversed(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(64.dp),
                        )
                    }
                }
            }
        }
        item(key = "history_header") {
            Text(
                text = stringResource(Res.string.screens_accounts_detail_history_label),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        items(items = snapshots, key = { it.id }) { snapshot ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = sp.sm),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(text = formatSnapshotDate(snapshot.recordedAtMs), style = MaterialTheme.typography.bodyMedium)
                MoneyText(
                    text = formatMoney(snapshot.amount),
                    tone = MoneyTone.Neutral,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
        item(key = "update_action") {
            TextButton(
                onClick = onUpdateBalanceClick,
                modifier = Modifier.testTag(TestTags.AccountDetail.UPDATE_BALANCE),
            ) {
                Text(stringResource(Res.string.screens_accounts_detail_update_balance))
            }
        }
    }
}

/** A minimal sparkline for the detail trend card (primary-coloured). */
@Composable
private fun DetailSparkline(points: List<Double>, modifier: Modifier = Modifier) {
    Sparkline(points = points, modifier = modifier)
}

@Composable
private fun DeleteAccountDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.screens_accounts_detail_delete_dialog_title)) },
        text = {
            Text(
                stringResource(
                    Res.string.screens_accounts_detail_delete_dialog_message,
                    "",
                ),
            )
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                modifier = Modifier.testTag(TestTags.AccountDetail.DELETE_CONFIRM),
            ) { Text(stringResource(Res.string.screens_accounts_detail_delete_confirm)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(Res.string.screens_accounts_detail_delete_cancel))
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UpdateBalanceDialog(onConfirm: (Double) -> Unit, onDismiss: () -> Unit) {
    var text by remember { mutableStateOf("") }
    val amount = text.trim().replace(",", "").toDoubleOrNull()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.screens_accounts_detail_update_dialog_title)) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text(stringResource(Res.string.screens_accounts_detail_update_dialog_hint)) },
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
            )
        },
        confirmButton = {
            TextButton(
                onClick = { amount?.let(onConfirm) },
                enabled = amount != null,
            ) { Text(stringResource(Res.string.screens_accounts_detail_update_confirm)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(Res.string.screens_accounts_detail_update_cancel))
            }
        },
    )
}

/** Format an epoch-millis snapshot time as a short local date (YYYY-MM-DD). */
private fun formatSnapshotDate(recordedAtMs: Long): String {
    val dateTime = Instant.fromEpochMilliseconds(recordedAtMs).toLocalDateTime(TimeZone.currentSystemDefault())
    return dateTime.date.toString()
}
