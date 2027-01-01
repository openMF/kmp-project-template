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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.NotificationsActive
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
import kpt.core.model.subscriptions.DueBucket
import kpt.core.model.subscriptions.bucketByDue
import kpt.feature.subscriptions.generated.resources.Res
import kpt.feature.subscriptions.generated.resources.screens_subscriptions_list_back_cd
import kpt.feature.subscriptions.generated.resources.screens_subscriptions_list_count
import kpt.feature.subscriptions.generated.resources.screens_subscriptions_list_month_label
import kpt.feature.subscriptions.generated.resources.screens_subscriptions_list_new_fab_text
import kpt.feature.subscriptions.generated.resources.screens_subscriptions_list_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel as retainedKoinViewModel

/**
 * The bills & subscriptions list: a monthly-cost hero (total normalized spend + item count), then
 * items grouped under Overdue / Due soon / Upcoming. An "Add" FAB; tap a card → detail. Built to the
 * Stitch frame `screens/subscriptions/stitch/content.html`.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubscriptionsListScreen(
    onBackClick: () -> Unit,
    onAddClick: () -> Unit,
    onItemClick: (subscriptionId: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SubscriptionsListViewModel = retainedKoinViewModel(),
) {
    val sp = MaterialTheme.spacing
    val totalMonthlyCost by viewModel.totalMonthlyCost.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(Res.string.screens_subscriptions_list_title),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.screens_subscriptions_list_back_cd),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddClick,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text(stringResource(Res.string.screens_subscriptions_list_new_fab_text)) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag(TestTags.SubscriptionsList.FAB),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        ScreenContent(
            stream = viewModel.subscriptions,
            modifier = Modifier.fillMaxSize().padding(padding),
            empty = {
                DefaultEmptyContent(
                    config = LocalScreenStateDefaults.current.empty.copy(
                        visual = ScreenStateVisual.Vector(Icons.Filled.NotificationsActive),
                        cta = ScreenStateCta(
                            label = stringResource(Res.string.screens_subscriptions_list_new_fab_text),
                            onClick = onAddClick,
                        ),
                    ),
                )
            },
        ) { ui, _ ->
            val now = viewModel.nowMs()
            val buckets = bucketByDue(ui.items, now)
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = sp.lg).testTag(TestTags.SubscriptionsList.LIST),
                contentPadding = PaddingValues(top = sp.sm, bottom = sp.xxl),
                verticalArrangement = Arrangement.spacedBy(sp.md),
            ) {
                item(key = "hero") { MonthlyCostHero(totalMonthlyCost = totalMonthlyCost, itemCount = ui.items.size) }
                DueBucket.entries.forEach { bucket ->
                    val rows = buckets[bucket].orEmpty()
                    if (rows.isNotEmpty()) {
                        item(key = "header_${bucket.name}") {
                            Text(
                                text = dueBucketLabel(bucket),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        items(items = rows, key = { it.id }) { item ->
                            SubscriptionCard(
                                subscription = item,
                                overdue = bucket == DueBucket.OVERDUE,
                                onClick = { onItemClick(item.id) },
                                modifier = Modifier.testTag("${TestTags.SubscriptionsList.ROW}_${item.id}"),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthlyCostHero(totalMonthlyCost: Double, itemCount: Int) {
    val sp = MaterialTheme.spacing
    HeroCard(modifier = Modifier.testTag(TestTags.SubscriptionsList.HERO)) {
        Column(verticalArrangement = Arrangement.spacedBy(sp.xs)) {
            Text(
                text = stringResource(Res.string.screens_subscriptions_list_month_label),
                style = MaterialTheme.typography.bodyMedium,
            )
            MoneyText(
                text = formatMoney(totalMonthlyCost),
                tone = MoneyTone.Neutral,
                style = MaterialTheme.typography.headlineLarge,
                weight = FontWeight.Bold,
            )
            Text(
                text = stringResource(Res.string.screens_subscriptions_list_count, itemCount),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}
