/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.subscriptions.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import kpt.core.model.subscriptions.DueBucket
import kpt.core.model.subscriptions.SubscriptionPayment
import kpt.core.model.subscriptions.dueBucketOf
import kpt.feature.subscriptions.generated.resources.Res
import kpt.feature.subscriptions.generated.resources.screens_subscriptions_detail_back_cd
import kpt.feature.subscriptions.generated.resources.screens_subscriptions_detail_category
import kpt.feature.subscriptions.generated.resources.screens_subscriptions_detail_delete_cancel
import kpt.feature.subscriptions.generated.resources.screens_subscriptions_detail_delete_cd
import kpt.feature.subscriptions.generated.resources.screens_subscriptions_detail_delete_confirm
import kpt.feature.subscriptions.generated.resources.screens_subscriptions_detail_delete_message
import kpt.feature.subscriptions.generated.resources.screens_subscriptions_detail_delete_title
import kpt.feature.subscriptions.generated.resources.screens_subscriptions_detail_edit_cd
import kpt.feature.subscriptions.generated.resources.screens_subscriptions_detail_mark_paid
import kpt.feature.subscriptions.generated.resources.screens_subscriptions_detail_next_due
import kpt.feature.subscriptions.generated.resources.screens_subscriptions_detail_payments_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/**
 * One item in detail: a due hero (amount, cadence, next-due, category), the payment history,
 * edit / delete, and a full-width "Mark paid". Built to the Stitch `subscription-detail` frame.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubscriptionDetailScreen(
    subscriptionId: String,
    onBackClick: () -> Unit,
    onEditClick: (subscriptionId: String) -> Unit,
    onMarkPaidClick: (subscriptionId: String) -> Unit,
    onDeleted: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SubscriptionDetailViewModel = koinViewModel(key = subscriptionId) { parametersOf(subscriptionId) },
) {
    val sp = MaterialTheme.spacing
    val payments by viewModel.payments.collectAsStateWithLifecycle()
    val deleteState by viewModel.deleteSubmit.state.collectAsStateWithLifecycle()
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(deleteState) {
        if (deleteState is SubmitState.Submitted<*>) onDeleted()
    }

    Scaffold(
        modifier = modifier.testTag(TestTags.SubscriptionDetail.SCAFFOLD),
        topBar = {
            TopAppBar(
                title = { SubscriptionDetailTitle(viewModel) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.screens_subscriptions_detail_back_cd),
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { onEditClick(subscriptionId) },
                        modifier = Modifier.testTag(TestTags.SubscriptionDetail.EDIT),
                    ) {
                        Icon(Icons.Filled.Edit, stringResource(Res.string.screens_subscriptions_detail_edit_cd))
                    }
                    IconButton(
                        onClick = { showDeleteDialog = true },
                        modifier = Modifier.testTag(TestTags.SubscriptionDetail.DELETE),
                    ) {
                        Icon(Icons.Filled.Delete, stringResource(Res.string.screens_subscriptions_detail_delete_cd))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        ScreenContent(
            stream = viewModel.subscription,
            modifier = Modifier.fillMaxSize().padding(padding),
        ) { ui, _ ->
            val overdue = dueBucketOf(ui.subscription.nextDueMs, viewModel.nowMs()) == DueBucket.OVERDUE
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = sp.lg),
                contentPadding = PaddingValues(top = sp.sm, bottom = sp.xxl),
                verticalArrangement = Arrangement.spacedBy(sp.lg),
            ) {
                item(key = "hero") {
                    DueHero(
                        amount = ui.subscription.amount,
                        cadence = cadenceLabel(ui.subscription.cadence),
                        kind = subscriptionKindLabel(ui.subscription.kind),
                        nextDueMs = ui.subscription.nextDueMs,
                        category = ui.subscription.category,
                        overdue = overdue,
                    )
                }
                item(key = "pay") {
                    Button(
                        onClick = { onMarkPaidClick(subscriptionId) },
                        modifier = Modifier.fillMaxWidth().testTag(TestTags.SubscriptionDetail.MARK_PAID),
                    ) {
                        Text(stringResource(Res.string.screens_subscriptions_detail_mark_paid))
                    }
                }
                item(key = "payments_title") {
                    Text(
                        text = stringResource(Res.string.screens_subscriptions_detail_payments_title),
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
            title = { Text(stringResource(Res.string.screens_subscriptions_detail_delete_title)) },
            text = { Text(stringResource(Res.string.screens_subscriptions_detail_delete_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        viewModel.delete()
                    },
                    modifier = Modifier.testTag(TestTags.SubscriptionDetail.DELETE_CONFIRM),
                ) {
                    Text(stringResource(Res.string.screens_subscriptions_detail_delete_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(stringResource(Res.string.screens_subscriptions_detail_delete_cancel))
                }
            },
        )
    }
}

@Composable
private fun SubscriptionDetailTitle(viewModel: SubscriptionDetailViewModel) {
    val state by viewModel.subscription.state.collectAsStateWithLifecycle(initialValue = ScreenState.Loading)
    val name = (state as? ScreenState.Content<SubscriptionDetailUiState>)?.data?.subscription?.name
    Text(
        text = name.orEmpty(),
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
    )
}

@Composable
private fun DueHero(
    amount: Double,
    cadence: String,
    kind: String,
    nextDueMs: Long,
    category: String?,
    overdue: Boolean,
) {
    val sp = MaterialTheme.spacing
    AppCard(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(sp.sm)) {
            Row(verticalAlignment = Alignment.Top) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(sp.xs)) {
                    MoneyText(
                        text = formatMoney(amount),
                        tone = MoneyTone.Neutral,
                        style = MaterialTheme.typography.headlineLarge,
                        weight = FontWeight.Bold,
                    )
                    Text(
                        text = "$kind · $cadence",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Text(
                text = stringResource(Res.string.screens_subscriptions_detail_next_due, formatDueDate(nextDueMs)),
                style = MaterialTheme.typography.bodyMedium,
                color = if (overdue) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.primary
                },
            )
            if (!category.isNullOrBlank()) {
                Text(
                    text = stringResource(Res.string.screens_subscriptions_detail_category, category),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun PaymentsCard(payments: List<SubscriptionPayment>) {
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
