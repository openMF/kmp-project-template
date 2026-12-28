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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Savings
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kpt.core.base.designsystem.component.HeroCard
import kpt.core.base.ui.screen.DefaultEmptyContent
import kpt.core.base.ui.screen.LocalScreenStateDefaults
import kpt.core.base.ui.screen.ScreenContent
import kpt.core.base.ui.screen.ScreenStateCta
import kpt.core.base.ui.screen.ScreenStateVisual
import kpt.core.designsystem.component.MoneyText
import kpt.core.designsystem.component.MoneyTone
import kpt.core.designsystem.theme.spacing
import kpt.core.model.goals.goalProgressOf
import kpt.feature.goals.generated.resources.Res
import kpt.feature.goals.generated.resources.screens_goals_list_back_cd
import kpt.feature.goals.generated.resources.screens_goals_list_new_fab_text
import kpt.feature.goals.generated.resources.screens_goals_list_title
import kpt.feature.goals.generated.resources.screens_goals_list_total_saved_label
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel as retainedKoinViewModel

/**
 * The savings-goals list: a "Total saved" hero above the goal cards, each with a progress bar and a
 * projected-completion estimate or a "Reached" chip. An "Add goal" FAB opens the create form; a card
 * tap opens the goal detail. Built exact to the Stitch frame `screens/goals/stitch/content.html`.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalsListScreen(
    onBackClick: () -> Unit,
    onAddGoalClick: () -> Unit,
    onGoalClick: (goalId: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: GoalsListViewModel = retainedKoinViewModel(),
) {
    val sp = MaterialTheme.spacing
    val savedByGoal by viewModel.savedByGoal.collectAsStateWithLifecycle()
    val totalSaved by viewModel.totalSaved.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(Res.string.screens_goals_list_title),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.screens_goals_list_back_cd),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddGoalClick,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text(stringResource(Res.string.screens_goals_list_new_fab_text)) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag(TestTags.GoalsList.FAB),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        ScreenContent(
            stream = viewModel.goals,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            empty = {
                DefaultEmptyContent(
                    config = LocalScreenStateDefaults.current.empty.copy(
                        visual = ScreenStateVisual.Vector(Icons.Filled.Savings),
                        cta = ScreenStateCta(
                            label = stringResource(Res.string.screens_goals_list_new_fab_text),
                            onClick = onAddGoalClick,
                        ),
                    ),
                )
            },
        ) { ui, _ ->
            val now = viewModel.nowMs()
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = sp.lg)
                    .testTag(TestTags.GoalsList.LIST),
                contentPadding = PaddingValues(top = sp.sm, bottom = sp.xxl),
                verticalArrangement = Arrangement.spacedBy(sp.md),
            ) {
                item(key = "hero") { TotalSavedHero(totalSaved) }
                items(items = ui.goals, key = { it.id }) { goal ->
                    GoalCard(
                        progress = goalProgressOf(goal, savedByGoal[goal.id] ?: 0.0, now),
                        onClick = { onGoalClick(goal.id) },
                        modifier = Modifier.testTag("${TestTags.GoalsList.ROW}_${goal.id}"),
                    )
                }
            }
        }
    }
}

@Composable
private fun TotalSavedHero(totalSaved: Double) {
    val sp = MaterialTheme.spacing
    HeroCard(modifier = Modifier.testTag(TestTags.GoalsList.HERO)) {
        Column(verticalArrangement = Arrangement.spacedBy(sp.xs)) {
            Text(
                text = stringResource(Res.string.screens_goals_list_total_saved_label),
                style = MaterialTheme.typography.bodyMedium,
            )
            MoneyText(
                text = formatMoney(totalSaved),
                tone = MoneyTone.Neutral,
                style = MaterialTheme.typography.headlineLarge,
                weight = FontWeight.Bold,
            )
        }
    }
}
