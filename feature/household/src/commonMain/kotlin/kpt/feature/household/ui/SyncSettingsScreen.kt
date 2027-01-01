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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kpt.core.base.designsystem.component.AppCard
import kpt.core.base.store.screen.ScreenState
import kpt.core.base.ui.screen.ScreenContent
import kpt.core.designsystem.theme.spacing
import kpt.core.model.household.SharedExpenseConflict
import kpt.core.model.household.SyncStatus
import kpt.feature.household.generated.resources.Res
import kpt.feature.household.generated.resources.screens_household_conflict_mine
import kpt.feature.household.generated.resources.screens_household_conflict_theirs
import kpt.feature.household.generated.resources.screens_household_conflicts_title
import kpt.feature.household.generated.resources.screens_household_sync_cancel_cd
import kpt.feature.household.generated.resources.screens_household_sync_done
import kpt.feature.household.generated.resources.screens_household_sync_never
import kpt.feature.household.generated.resources.screens_household_sync_now
import kpt.feature.household.generated.resources.screens_household_sync_status
import kpt.feature.household.generated.resources.screens_household_sync_title
import kpt.feature.household.generated.resources.screens_household_sync_toggle
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * Cloud-sync settings (F8 — the one auth/network surface): the sync toggle, last-synced + pending
 * status, a "Sync now" action, and the conflict list with keep-mine / keep-theirs. Built to the Stitch
 * `sync-settings` frame.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SyncSettingsScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SyncSettingsViewModel = koinViewModel(),
) {
    val sp = MaterialTheme.spacing
    val conflictsState by viewModel.conflicts.state.collectAsStateWithLifecycle(ScreenState.Loading)
    val conflicts = (conflictsState as? ScreenState.Content<List<SharedExpenseConflict>>)?.data.orEmpty()

    Scaffold(
        modifier = modifier.testTag(TestTags.SyncSettings.SCAFFOLD),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(Res.string.screens_household_sync_title),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Filled.Close, stringResource(Res.string.screens_household_sync_cancel_cd))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        ScreenContent(
            stream = viewModel.home,
            modifier = Modifier.fillMaxSize().padding(padding),
        ) { home, _ ->
            val enabled = home.household?.cloudSyncEnabled == true
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = sp.lg),
                contentPadding = PaddingValues(top = sp.sm, bottom = sp.xxl),
                verticalArrangement = Arrangement.spacedBy(sp.md),
            ) {
                item(key = "toggle") {
                    SyncToggleRow(enabled = enabled, onToggle = viewModel::setCloudSync)
                }
                item(key = "status") {
                    SyncStatusCard(status = home.syncStatus, onSyncNow = viewModel::syncNow)
                }
                if (conflicts.isNotEmpty()) {
                    item(key = "conflicts_header") {
                        Text(
                            text = stringResource(Res.string.screens_household_conflicts_title),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        )
                    }
                    items(items = conflicts, key = { it.expenseId }) { conflict ->
                        ConflictRow(
                            conflict = conflict,
                            onKeepMine = { viewModel.resolveConflict(conflict.expenseId, keepMine = true) },
                            onKeepTheirs = { viewModel.resolveConflict(conflict.expenseId, keepMine = false) },
                        )
                    }
                }
                item(key = "done") {
                    Button(
                        onClick = onBackClick,
                        modifier = Modifier.fillMaxWidth().testTag(TestTags.SyncSettings.DONE),
                    ) {
                        Text(stringResource(Res.string.screens_household_sync_done))
                    }
                }
            }
        }
    }
}

@Composable
private fun SyncToggleRow(enabled: Boolean, onToggle: (Boolean) -> Unit) {
    AppCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(Res.string.screens_household_sync_toggle),
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
            )
            Switch(
                checked = enabled,
                onCheckedChange = onToggle,
                modifier = Modifier.testTag(TestTags.SyncSettings.TOGGLE),
            )
        }
    }
}

@Composable
private fun SyncStatusCard(status: SyncStatus, onSyncNow: () -> Unit) {
    val sp = MaterialTheme.spacing
    AppCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(sp.sm)) {
            val statusText = status.lastSyncedMs?.let {
                stringResource(Res.string.screens_household_sync_status, formatAsOf(it), status.pendingCount)
            } ?: stringResource(Res.string.screens_household_sync_never)
            Text(text = statusText, style = MaterialTheme.typography.bodyMedium)
            OutlinedButton(
                onClick = onSyncNow,
                modifier = Modifier.fillMaxWidth().testTag(TestTags.SyncSettings.SYNC_NOW),
            ) {
                Text(stringResource(Res.string.screens_household_sync_now))
            }
        }
    }
}

@Composable
private fun ConflictRow(
    conflict: SharedExpenseConflict,
    onKeepMine: () -> Unit,
    onKeepTheirs: () -> Unit,
) {
    val sp = MaterialTheme.spacing
    val rowTag = "${TestTags.SyncSettings.CONFLICT}_${conflict.expenseId}"
    AppCard(modifier = Modifier.fillMaxWidth().testTag(rowTag)) {
        Column(verticalArrangement = Arrangement.spacedBy(sp.sm)) {
            Text(
                text = conflict.description,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
            )
            val mineLabel = stringResource(Res.string.screens_household_conflict_mine, formatMoney(conflict.mineAmount))
            val theirsLabel =
                stringResource(Res.string.screens_household_conflict_theirs, formatMoney(conflict.theirsAmount))
            Row(horizontalArrangement = Arrangement.spacedBy(sp.sm), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = onKeepMine, modifier = Modifier.weight(1f)) {
                    Text(mineLabel)
                }
                OutlinedButton(onClick = onKeepTheirs, modifier = Modifier.weight(1f)) {
                    Text(theirsLabel)
                }
            }
        }
    }
}
