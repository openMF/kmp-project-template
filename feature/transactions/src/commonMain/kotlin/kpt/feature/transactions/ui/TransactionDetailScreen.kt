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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kpt.core.base.designsystem.component.AppCard
import kpt.core.base.designsystem.component.HeroCard
import kpt.core.base.ui.screen.ScreenContent
import kpt.core.designsystem.component.MoneyText
import kpt.core.designsystem.component.MoneyTone
import kpt.core.designsystem.component.StatusChip
import kpt.core.designsystem.component.StatusChipIntent
import kpt.core.designsystem.theme.spacing
import kpt.core.model.ledger.Transaction
import kpt.core.model.ledger.TransactionType
import kpt.feature.transactions.generated.resources.Res
import kpt.feature.transactions.generated.resources.screens_transactions_detail_account_label
import kpt.feature.transactions.generated.resources.screens_transactions_detail_back_cd
import kpt.feature.transactions.generated.resources.screens_transactions_detail_date_label
import kpt.feature.transactions.generated.resources.screens_transactions_detail_delete_cancel
import kpt.feature.transactions.generated.resources.screens_transactions_detail_delete_cd
import kpt.feature.transactions.generated.resources.screens_transactions_detail_delete_confirm
import kpt.feature.transactions.generated.resources.screens_transactions_detail_delete_message
import kpt.feature.transactions.generated.resources.screens_transactions_detail_delete_title
import kpt.feature.transactions.generated.resources.screens_transactions_detail_edit_cd
import kpt.feature.transactions.generated.resources.screens_transactions_detail_no_account
import kpt.feature.transactions.generated.resources.screens_transactions_detail_note_label
import kpt.feature.transactions.generated.resources.screens_transactions_detail_title
import kpt.feature.transactions.generated.resources.screens_transactions_detail_type_expense
import kpt.feature.transactions.generated.resources.screens_transactions_detail_type_income
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/**
 * One transaction's detail: a signed-amount hero (income +tint / expense −tint) with the type +
 * category chips, then account / date / note rows, with edit + delete actions in the top bar.
 * Delete reverts the linked account's balance (handled by the repository) and pops back.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionDetailScreen(
    transactionId: String,
    onBackClick: () -> Unit,
    onEditClick: (transactionId: String) -> Unit,
    onDeleted: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TransactionDetailViewModel = koinViewModel(key = transactionId) { parametersOf(transactionId) },
) {
    val sp = MaterialTheme.spacing
    val accountNames by viewModel.accountNames.collectAsStateWithLifecycle()
    var showDeleteDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.testTag(TestTags.TransactionDetail.SCAFFOLD),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(Res.string.screens_transactions_detail_title),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.screens_transactions_detail_back_cd),
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { onEditClick(transactionId) },
                        modifier = Modifier.testTag(TestTags.TransactionDetail.EDIT),
                    ) {
                        Icon(Icons.Filled.Edit, stringResource(Res.string.screens_transactions_detail_edit_cd))
                    }
                    IconButton(
                        onClick = { showDeleteDialog = true },
                        modifier = Modifier.testTag(TestTags.TransactionDetail.DELETE),
                    ) {
                        Icon(Icons.Filled.Delete, stringResource(Res.string.screens_transactions_detail_delete_cd))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        ScreenContent(
            stream = viewModel.transaction,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) { txn, _ ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = sp.lg, vertical = sp.md),
                verticalArrangement = Arrangement.spacedBy(sp.md),
            ) {
                AmountHero(txn)
                DetailRow(
                    label = stringResource(Res.string.screens_transactions_detail_account_label),
                    value = txn.accountId?.let { accountNames[it] }
                        ?: stringResource(Res.string.screens_transactions_detail_no_account),
                )
                DetailRow(
                    label = stringResource(Res.string.screens_transactions_detail_date_label),
                    value = formatFullDate(txn.occurredAtMs),
                )
                txn.note?.takeIf { it.isNotBlank() }?.let { note ->
                    DetailRow(label = stringResource(Res.string.screens_transactions_detail_note_label), value = note)
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(stringResource(Res.string.screens_transactions_detail_delete_title)) },
            text = { Text(stringResource(Res.string.screens_transactions_detail_delete_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        viewModel.onDelete()
                        onDeleted()
                    },
                    modifier = Modifier.testTag(TestTags.TransactionDetail.DELETE_CONFIRM),
                ) {
                    Text(stringResource(Res.string.screens_transactions_detail_delete_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(stringResource(Res.string.screens_transactions_detail_delete_cancel))
                }
            },
        )
    }
}

@Composable
private fun AmountHero(txn: Transaction) {
    val sp = MaterialTheme.spacing
    val isIncome = txn.type == TransactionType.INCOME
    HeroCard {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(sp.sm),
        ) {
            StatusChip(
                text = stringResource(
                    if (isIncome) {
                        Res.string.screens_transactions_detail_type_income
                    } else {
                        Res.string.screens_transactions_detail_type_expense
                    },
                ),
                intent = if (isIncome) StatusChipIntent.Success else StatusChipIntent.Info,
            )
            MoneyText(
                text = formatSignedMoney(txn.signedAmount),
                tone = if (isIncome) MoneyTone.Positive else MoneyTone.Negative,
                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
            )
            StatusChip(text = transactionCategoryLabel(txn.category), intent = StatusChipIntent.Info)
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    val sp = MaterialTheme.spacing
    AppCard(containerColor = MaterialTheme.colorScheme.surface) {
        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(sp.xs)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(text = value, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold))
        }
    }
}
