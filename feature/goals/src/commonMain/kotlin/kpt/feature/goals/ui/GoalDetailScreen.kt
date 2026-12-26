/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.goals.ui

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
import kpt.core.base.store.submit.SubmitState
import kpt.core.base.ui.screen.ScreenContent
import kpt.core.designsystem.component.MoneyText
import kpt.core.designsystem.component.MoneyTone
import kpt.core.designsystem.component.StatusChip
import kpt.core.designsystem.component.StatusChipIntent
import kpt.core.designsystem.theme.spacing
import kpt.core.model.goals.GoalContribution
import kpt.core.model.goals.goalProgressOf
import kpt.feature.goals.generated.resources.Res
import kpt.feature.goals.generated.resources.screens_goals_detail_add_contribution
import kpt.feature.goals.generated.resources.screens_goals_detail_back_cd
import kpt.feature.goals.generated.resources.screens_goals_detail_contributions_title
import kpt.feature.goals.generated.resources.screens_goals_detail_delete_cancel
import kpt.feature.goals.generated.resources.screens_goals_detail_delete_cd
import kpt.feature.goals.generated.resources.screens_goals_detail_delete_confirm
import kpt.feature.goals.generated.resources.screens_goals_detail_delete_message
import kpt.feature.goals.generated.resources.screens_goals_detail_delete_title
import kpt.feature.goals.generated.resources.screens_goals_detail_edit_cd
import kpt.feature.goals.generated.resources.screens_goals_detail_of_target
import kpt.feature.goals.generated.resources.screens_goals_detail_projected
import kpt.feature.goals.generated.resources.screens_goals_list_reached
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/**
 * One goal in detail: a progress hero (saved / target, percent, bar, projected completion or
 * "Reached"), the contribution history, and edit / delete actions plus a primary "Add contribution".
 * Built exact to the Stitch frame `screens/goals/stitch/goal-detail.content.html`.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalDetailScreen(
    goalId: String,
    onBackClick: () -> Unit,
    onEditClick: (goalId: String) -> Unit,
    onAddContributionClick: (goalId: String) -> Unit,
    onDeleted: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: GoalDetailViewModel = koinViewModel(key = goalId) { parametersOf(goalId) },
) {
    val sp = MaterialTheme.spacing
    val saved by viewModel.saved.collectAsStateWithLifecycle()
    val contributions by viewModel.contributions.collectAsStateWithLifecycle()
    val deleteState by viewModel.deleteSubmit.state.collectAsStateWithLifecycle()
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(deleteState) {
        if (deleteState is SubmitState.Submitted<*>) onDeleted()
    }

    Scaffold(
        modifier = modifier.testTag(TestTags.GoalDetail.SCAFFOLD),
        topBar = {
            TopAppBar(
                title = { GoalDetailTitle(viewModel) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.screens_goals_detail_back_cd),
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { onEditClick(goalId) },
                        modifier = Modifier.testTag(TestTags.GoalDetail.EDIT),
                    ) {
                        Icon(Icons.Filled.Edit, stringResource(Res.string.screens_goals_detail_edit_cd))
                    }
                    IconButton(
                        onClick = { showDeleteDialog = true },
                        modifier = Modifier.testTag(TestTags.GoalDetail.DELETE),
                    ) {
                        Icon(Icons.Filled.Delete, stringResource(Res.string.screens_goals_detail_delete_cd))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        ScreenContent(
            stream = viewModel.goal,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) { ui, _ ->
            val progress = goalProgressOf(ui.goal, saved, viewModel.nowMs())
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = sp.lg),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(top = sp.sm, bottom = sp.xxl),
                verticalArrangement = Arrangement.spacedBy(sp.lg),
            ) {
                item(key = "hero") {
                    GoalProgressHero(
                        saved = progress.saved,
                        target = ui.goal.targetAmount,
                        fraction = progress.fraction.coerceIn(0.0, 1.0).toFloat(),
                        isReached = progress.isReached,
                        projectedMs = progress.projectedCompletionMs,
                    )
                }
                item(key = "contributions_title") {
                    Text(
                        text = stringResource(Res.string.screens_goals_detail_contributions_title),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    )
                }
                item(key = "contributions") { ContributionsCard(contributions) }
                item(key = "add") {
                    Button(
                        onClick = { onAddContributionClick(goalId) },
                        modifier = Modifier.fillMaxWidth().testTag(TestTags.GoalDetail.ADD_CONTRIBUTION),
                    ) {
                        Text(stringResource(Res.string.screens_goals_detail_add_contribution))
                    }
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(stringResource(Res.string.screens_goals_detail_delete_title)) },
            text = { Text(stringResource(Res.string.screens_goals_detail_delete_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        viewModel.delete()
                    },
                    modifier = Modifier.testTag(TestTags.GoalDetail.DELETE_CONFIRM),
                ) {
                    Text(stringResource(Res.string.screens_goals_detail_delete_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(stringResource(Res.string.screens_goals_detail_delete_cancel))
                }
            },
        )
    }
}

@Composable
private fun GoalDetailTitle(viewModel: GoalDetailViewModel) {
    val state by viewModel.goal.state.collectAsStateWithLifecycle(
        initialValue = kpt.core.base.store.screen.ScreenState.Loading,
    )
    val name = (state as? kpt.core.base.store.screen.ScreenState.Content<GoalDetailUiState>)?.data?.goal?.name
    Text(
        text = name.orEmpty(),
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
    )
}

@Composable
private fun GoalProgressHero(
    saved: Double,
    target: Double,
    fraction: Float,
    isReached: Boolean,
    projectedMs: Long?,
) {
    val sp = MaterialTheme.spacing
    AppCard(containerColor = MaterialTheme.colorScheme.surface) {
        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(sp.md)) {
            Row(verticalAlignment = Alignment.Top) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(sp.xs)) {
                    MoneyText(
                        text = formatMoney(saved),
                        tone = MoneyTone.Neutral,
                        style = MaterialTheme.typography.headlineLarge,
                        weight = FontWeight.Bold,
                    )
                    Text(
                        text = stringResource(Res.string.screens_goals_detail_of_target, formatMoney(target)),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    text = "${(fraction * 100).toInt()}%",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            LinearProgressIndicator(
                progress = { fraction },
                modifier = Modifier.fillMaxWidth().height(10.dp),
                color = if (isReached) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )
            if (isReached) {
                StatusChip(
                    text = stringResource(Res.string.screens_goals_list_reached),
                    intent = StatusChipIntent.Success,
                )
            } else if (projectedMs != null) {
                Text(
                    text = stringResource(Res.string.screens_goals_detail_projected, formatShortMonthYear(projectedMs)),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ContributionsCard(contributions: List<GoalContribution>) {
    val sp = MaterialTheme.spacing
    AppCard(
        containerColor = MaterialTheme.colorScheme.surface,
        contentPadding = PaddingValues(0.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            contributions.forEachIndexed { index, c ->
                if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = sp.md, vertical = sp.md),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MoneyText(
                        text = formatMoney(c.amount),
                        tone = MoneyTone.Neutral,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = formatDayLabel(c.contributedAtMs),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
