/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.household.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kpt.core.base.designsystem.component.AppCard
import kpt.core.base.ui.screen.ScreenContent
import kpt.core.designsystem.component.MoneyText
import kpt.core.designsystem.component.MoneyTone
import kpt.core.designsystem.theme.spacing
import kpt.core.model.household.HouseholdHome
import kpt.core.model.household.MemberBalance
import kpt.core.model.household.SharedExpense
import kpt.core.model.household.SyncStatus
import kpt.feature.household.generated.resources.Res
import kpt.feature.household.generated.resources.screens_household_activity_empty
import kpt.feature.household.generated.resources.screens_household_activity_title
import kpt.feature.household.generated.resources.screens_household_balances_title
import kpt.feature.household.generated.resources.screens_household_home_back_cd
import kpt.feature.household.generated.resources.screens_household_home_create
import kpt.feature.household.generated.resources.screens_household_home_empty_subtitle
import kpt.feature.household.generated.resources.screens_household_home_empty_title
import kpt.feature.household.generated.resources.screens_household_home_fab
import kpt.feature.household.generated.resources.screens_household_home_title
import kpt.feature.household.generated.resources.screens_household_invite
import kpt.feature.household.generated.resources.screens_household_paid_by
import kpt.feature.household.generated.resources.screens_household_sync_conflict
import kpt.feature.household.generated.resources.screens_household_sync_off
import kpt.feature.household.generated.resources.screens_household_sync_pending
import kpt.feature.household.generated.resources.screens_household_sync_synced
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel as retainedKoinViewModel

/**
 * The shared household: a sync-status chip, members with their net balances, the shared-expense
 * activity feed, and an Invite action; an "Add shared expense" FAB. The empty state offers Create.
 * Built to the Stitch `household-home` frame.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HouseholdHomeScreen(
    onBackClick: () -> Unit,
    onAddExpenseClick: () -> Unit,
    onInviteClick: () -> Unit,
    onSyncClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HouseholdHomeViewModel = retainedKoinViewModel(),
) {
    val sp = MaterialTheme.spacing
    val defaultName = stringResource(Res.string.screens_household_home_title)

    Scaffold(
        modifier = modifier.testTag(TestTags.Home.SCAFFOLD),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(Res.string.screens_household_home_title),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.screens_household_home_back_cd),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddExpenseClick,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text(stringResource(Res.string.screens_household_home_fab)) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag(TestTags.Home.FAB),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        ScreenContent(
            stream = viewModel.home,
            modifier = Modifier.fillMaxSize().padding(padding),
        ) { home, _ ->
            if (home.household == null) {
                EmptyHousehold(
                    onCreate = { viewModel.createHousehold(defaultName) },
                    modifier = Modifier.fillMaxSize().padding(horizontal = sp.lg),
                )
            } else {
                Populated(
                    home = home,
                    onSyncClick = onSyncClick,
                    onInviteClick = onInviteClick,
                    modifier = Modifier.fillMaxSize().padding(horizontal = sp.lg),
                )
            }
        }
    }
}

@Composable
private fun EmptyHousehold(onCreate: () -> Unit, modifier: Modifier = Modifier) {
    val sp = MaterialTheme.spacing
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = stringResource(Res.string.screens_household_home_empty_title),
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
        )
        Text(
            text = stringResource(Res.string.screens_household_home_empty_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = sp.sm, bottom = sp.lg),
        )
        Button(onClick = onCreate, modifier = Modifier.testTag(TestTags.Home.CREATE)) {
            Text(stringResource(Res.string.screens_household_home_create))
        }
    }
}

@Composable
private fun Populated(
    home: HouseholdHome,
    onSyncClick: () -> Unit,
    onInviteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val sp = MaterialTheme.spacing
    val memberNames = home.members.associate { it.id to it.name }
    LazyColumn(
        modifier = modifier.testTag(TestTags.Home.LIST),
        contentPadding = PaddingValues(top = sp.sm, bottom = sp.xxl),
        verticalArrangement = Arrangement.spacedBy(sp.md),
    ) {
        item(key = "sync") { SyncChip(status = home.syncStatus, onClick = onSyncClick) }
        item(key = "balances") { BalancesSection(balances = home.balances) }
        item(key = "invite") {
            OutlinedButton(
                onClick = onInviteClick,
                modifier = Modifier.fillMaxWidth().testTag(TestTags.Home.INVITE),
            ) {
                Text(stringResource(Res.string.screens_household_invite))
            }
        }
        item(key = "activity_header") {
            Text(
                text = stringResource(Res.string.screens_household_activity_title),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            )
        }
        if (home.expenses.isEmpty()) {
            item(key = "activity_empty") {
                Text(
                    text = stringResource(Res.string.screens_household_activity_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            items(items = home.expenses, key = { it.id }) { expense ->
                ActivityRow(expense = expense, payerName = memberNames[expense.paidByMemberId].orEmpty())
            }
        }
    }
}

@Composable
private fun SyncChip(status: SyncStatus, onClick: () -> Unit) {
    val sp = MaterialTheme.spacing
    val label = when {
        !status.enabled -> stringResource(Res.string.screens_household_sync_off)
        status.conflictCount > 0 -> stringResource(Res.string.screens_household_sync_conflict, status.conflictCount)
        status.pendingCount > 0 -> stringResource(Res.string.screens_household_sync_pending, status.pendingCount)
        else -> stringResource(Res.string.screens_household_sync_synced)
    }
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.secondaryContainer,
        modifier = Modifier.clickable(onClick = onClick).testTag(TestTags.Home.SYNC_CHIP),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(horizontal = sp.md, vertical = sp.sm),
        )
    }
}

@Composable
private fun BalancesSection(balances: List<MemberBalance>) {
    val sp = MaterialTheme.spacing
    AppCard {
        Column(verticalArrangement = Arrangement.spacedBy(sp.sm)) {
            Text(
                text = stringResource(Res.string.screens_household_balances_title),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(sp.sm)) {
                items(items = balances, key = { it.member.id }) { balance ->
                    MemberBalanceChip(balance = balance)
                }
            }
        }
    }
}

@Composable
private fun MemberBalanceChip(balance: MemberBalance) {
    val sp = MaterialTheme.spacing
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = sp.md, vertical = sp.sm),
            verticalArrangement = Arrangement.spacedBy(sp.xs),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = balance.member.name,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            )
            MoneyText(
                text = formatSignedMoney(balance.net),
                tone = when {
                    balance.net > 0.0 -> MoneyTone.Positive
                    balance.net < 0.0 -> MoneyTone.Negative
                    else -> MoneyTone.Neutral
                },
                style = MaterialTheme.typography.labelMedium,
            )
        }
    }
}

@Composable
private fun ActivityRow(expense: SharedExpense, payerName: String) {
    val sp = MaterialTheme.spacing
    AppCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(sp.xs)) {
                Text(
                    text = expense.description,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                )
                Text(
                    text = stringResource(Res.string.screens_household_paid_by, payerName),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            MoneyText(
                text = formatMoney(expense.amount),
                tone = MoneyTone.Neutral,
                style = MaterialTheme.typography.titleSmall,
                weight = FontWeight.Bold,
            )
        }
    }
}
