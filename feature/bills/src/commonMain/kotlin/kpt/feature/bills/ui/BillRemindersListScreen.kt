/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.bills.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mobilebytelabs.kmptoolkit.toast.ToastDispatcher
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import kpt.core.base.designsystem.component.AppCard
import kpt.core.base.designsystem.component.BounceAnimation
import kpt.core.base.designsystem.component.HeroCard
import kpt.core.base.ui.detectLongPressGesture
import kpt.core.base.ui.screen.ScreenContent
import kpt.core.designsystem.component.AmountDisplay
import kpt.core.designsystem.component.MoneyText
import kpt.core.designsystem.component.MoneyTone
import kpt.core.designsystem.component.StatusChip
import kpt.core.designsystem.component.StatusChipIntent
import kpt.core.designsystem.component.Urgency
import kpt.core.designsystem.component.UrgencyDot
import kpt.core.designsystem.theme.finance
import kpt.core.designsystem.theme.spacing
import kpt.core.model.banking.BillReminder
import kpt.feature.bills.generated.resources.Res
import kpt.feature.bills.generated.resources.screens_bills_list_back_cd
import kpt.feature.bills.generated.resources.screens_bills_list_batch_paid_all
import kpt.feature.bills.generated.resources.screens_bills_list_batch_paid_partial
import kpt.feature.bills.generated.resources.screens_bills_list_cancel_selection
import kpt.feature.bills.generated.resources.screens_bills_list_mark_paid_cd
import kpt.feature.bills.generated.resources.screens_bills_list_mark_selected_paid
import kpt.feature.bills.generated.resources.screens_bills_list_new_fab_text
import kpt.feature.bills.generated.resources.screens_bills_list_paid_button
import kpt.feature.bills.generated.resources.screens_bills_list_reminders_disabled
import kpt.feature.bills.generated.resources.screens_bills_list_select_cd
import kpt.feature.bills.generated.resources.screens_bills_list_selected_count
import kpt.feature.bills.generated.resources.screens_bills_list_summary_due_plural
import kpt.feature.bills.generated.resources.screens_bills_list_summary_due_single
import kpt.feature.bills.generated.resources.screens_bills_list_summary_label
import kpt.feature.bills.generated.resources.screens_bills_list_title
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import kotlin.time.Clock

/**
 * The bill-reminder list, grouped by urgency — and the `batch-submit` capability showcase.
 *
 * Two states come from the ViewModel's own UI state (never from the data stream): `content`
 * (the list, a Paid button per row, the New bill FAB, a Select action in the top bar) and
 * `selecting` (every row a checkable card, no FAB, a bottom action bar with the count, Cancel
 * and Mark paid). A long-press on a row enters selection with that row ticked. The batch outcome
 * arrives as [BillRemindersEvent.BatchPaid]; THIS screen localizes it and dispatches the toast —
 * the ViewModel never resolves a string.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BillRemindersListScreen(
    onBackClick: () -> Unit,
    onAddBillClick: () -> Unit,
    onEditBillClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BillRemindersListViewModel = koinViewModel(),
    // Injected as a parameter rather than a hidden koinInject() in the body so a UI test can hand
    // in a recording fake.
    toast: ToastDispatcher = koinInject(),
) {
    val sp = MaterialTheme.spacing
    val uiState by viewModel.stateFlow.collectAsStateWithLifecycle()

    // The batch outcome is a one-shot event; the message is resolved HERE, where Compose
    // resources live (getString is the suspend form, so the count arguments can be applied).
    LaunchedEffect(viewModel) {
        viewModel.eventFlow.collect { event ->
            when (event) {
                is BillRemindersEvent.BatchPaid -> {
                    val message = if (event.failed == 0) {
                        getString(Res.string.screens_bills_list_batch_paid_all, event.succeeded)
                    } else {
                        getString(
                            Res.string.screens_bills_list_batch_paid_partial,
                            event.succeeded,
                            event.succeeded + event.failed,
                        )
                    }
                    toast.showToast(message = message)
                }
            }
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(Res.string.screens_bills_list_title),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.SemiBold,
                        ),
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = { if (uiState.selecting) viewModel.onExitSelection() else onBackClick() },
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.screens_bills_list_back_cd),
                        )
                    }
                },
                actions = {
                    SelectModeAction(
                        selecting = uiState.selecting,
                        onClick = {
                            if (uiState.selecting) viewModel.onExitSelection() else viewModel.onEnterSelection()
                        },
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            )
        },
        floatingActionButton = {
            if (!uiState.selecting) {
                ExtendedFloatingActionButton(
                    onClick = onAddBillClick,
                    icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                    text = { Text(stringResource(Res.string.screens_bills_list_new_fab_text)) },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag(TestTags.BillsList.FAB),
                )
            }
        },
        bottomBar = {
            if (uiState.selecting) {
                BatchPaidBar(
                    selectedCount = uiState.selectedIds.size,
                    inFlight = uiState.batchInFlight,
                    onCancel = viewModel::onExitSelection,
                    onMarkPaid = viewModel::onMarkSelectedPaid,
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        ScreenContent(
            stream = viewModel.reminders,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) { data, _ ->
            val today = Clock.System.todayIn(TimeZone.currentSystemDefault()).day
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = sp.lg,
                    end = sp.lg,
                    top = sp.sm,
                    bottom = sp.xxl,
                ),
                verticalArrangement = Arrangement.spacedBy(sp.md),
            ) {
                item("summary") {
                    UpcomingSummaryHero(
                        totalAmount = data.totalUpcomingAmount,
                        upcomingCount = data.upcoming.size,
                    )
                }
                items(items = data.all, key = { it.id }) { bill ->
                    if (uiState.selecting) {
                        SelectableBillReminderRow(
                            bill = bill,
                            today = today,
                            checked = bill.id in uiState.selectedIds,
                            onToggle = { viewModel.onToggleSelected(bill.id) },
                        )
                    } else {
                        BillReminderRow(
                            bill = bill,
                            today = today,
                            onMarkPaid = { viewModel.onMarkPaid(bill.id) },
                            onClick = { onEditBillClick(bill.id) },
                            onLongClick = { viewModel.onEnterSelection(bill.id) },
                        )
                    }
                }
            }
        }
    }
}

/** Top-bar action: enters selection; tinted while selecting, where a tap leaves it again. */
@Composable
private fun SelectModeAction(selecting: Boolean, onClick: () -> Unit) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.testTag(TestTags.BillsList.SELECT_MODE),
        colors = if (selecting) {
            IconButtonDefaults.filledTonalIconButtonColors()
        } else {
            IconButtonDefaults.iconButtonColors()
        },
    ) {
        Icon(
            imageVector = Icons.Filled.Checklist,
            contentDescription = stringResource(Res.string.screens_bills_list_select_cd),
        )
    }
}

/**
 * The bottom action bar of the `selecting` state: "{n} selected", Cancel, Mark paid. Mark paid is
 * disabled at zero and while the batch runs (a progress indicator replaces its icon).
 */
@Composable
internal fun BatchPaidBar(
    selectedCount: Int,
    inFlight: Boolean,
    onCancel: () -> Unit,
    onMarkPaid: () -> Unit,
) {
    val sp = MaterialTheme.spacing
    BottomAppBar(
        modifier = Modifier.testTag(TestTags.BillsList.BATCH_BAR),
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Text(
            text = stringResource(Res.string.screens_bills_list_selected_count, selectedCount),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            modifier = Modifier
                .weight(1f)
                .padding(start = sp.md),
        )
        TextButton(
            onClick = onCancel,
            modifier = Modifier.testTag(TestTags.BillsList.CANCEL_SELECTION),
        ) {
            Text(stringResource(Res.string.screens_bills_list_cancel_selection))
        }
        Button(
            onClick = onMarkPaid,
            enabled = selectedCount > 0 && !inFlight,
            modifier = Modifier
                .padding(end = sp.md)
                .testTag(TestTags.BillsList.MARK_SELECTED_PAID),
        ) {
            if (inFlight) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary,
                )
            } else {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    modifier = Modifier.padding(end = 4.dp),
                )
            }
            Text(
                text = stringResource(Res.string.screens_bills_list_mark_selected_paid),
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

/**
 * The upcoming-bills summary. Motion showcase: the amount bounces ([BounceAnimation], scale 1 → 1.04 → 1
 * over 180 ms on the KptAnimationSpecs FastOutSlowIn curve) every time the total changes, so marking a bill
 * paid is a visible reaction up here, not just a row disappearing below. Keyed on the total, so an unchanged
 * total never re-plays.
 */
@Composable
internal fun UpcomingSummaryHero(totalAmount: Double, upcomingCount: Int) {
    Box(modifier = Modifier.testTag(TestTags.BillsList.SUMMARY_HERO)) {
        HeroCard {
            key(totalAmount) {
                BounceAnimation(targetValue = HERO_BOUNCE_SCALE, durationMillis = HERO_BOUNCE_MILLIS) { scale ->
                    AmountDisplay(
                        amountText = formatCurrency(totalAmount),
                        label = stringResource(Res.string.screens_bills_list_summary_label),
                        supporting = {
                            Text(
                                text = if (upcomingCount == 1) {
                                    stringResource(Res.string.screens_bills_list_summary_due_single, upcomingCount)
                                } else {
                                    stringResource(Res.string.screens_bills_list_summary_due_plural, upcomingCount)
                                },
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        },
                        modifier = Modifier.scale(scale),
                    )
                }
            }
        }
    }
}

private const val HERO_BOUNCE_SCALE = 1.04f
private const val HERO_BOUNCE_MILLIS = 180

/** A row in the `selecting` state: the leading Checkbox replaces the UrgencyDot and the Paid button. */
@Composable
internal fun SelectableBillReminderRow(
    bill: BillReminder,
    today: Int,
    checked: Boolean,
    onToggle: () -> Unit,
) {
    val sp = MaterialTheme.spacing
    val diff = bill.dueDay - today
    AppCard(
        modifier = Modifier.clickable(onClick = onToggle),
        accentColor = if (checked) MaterialTheme.colorScheme.primary else null,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(sp.md),
        ) {
            Checkbox(
                checked = checked,
                onCheckedChange = { onToggle() },
                modifier = Modifier.testTag("${TestTags.BillsList.ROW_CHECKBOX}_${bill.id}"),
            )
            Text(
                text = bill.name,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            MoneyText(
                text = formatCurrency(bill.amount),
                tone = MoneyTone.Negative,
                style = MaterialTheme.typography.titleMedium,
            )
        }
        Spacer(Modifier.height(sp.sm))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 48.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(sp.sm),
        ) {
            StatusChip(text = shortDueLabel(diff), intent = statusIntentFor(diff))
            StatusChip(
                text = bill.category.name.lowercase().replaceFirstChar { it.uppercase() },
                intent = StatusChipIntent.Neutral,
            )
        }
        if (!bill.enabled) {
            Spacer(Modifier.height(sp.xs))
            Text(
                text = stringResource(Res.string.screens_bills_list_reminders_disabled),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.outline,
                modifier = Modifier.padding(start = 48.dp),
            )
        }
    }
}

@Composable
internal fun BillReminderRow(
    bill: BillReminder,
    today: Int,
    onMarkPaid: () -> Unit,
    onClick: () -> Unit,
    onLongClick: () -> Unit = {},
) {
    val sp = MaterialTheme.spacing
    val diff = bill.dueDay - today
    val urgency = when {
        diff < 0 -> Urgency.Overdue
        diff == 0 -> Urgency.Today
        diff <= 7 -> Urgency.Upcoming
        else -> Urgency.Distant
    }
    val f = MaterialTheme.finance
    val accent = when {
        diff < 0 -> f.urgencyOverdue
        diff <= 1 -> f.urgencyToday
        diff <= 7 -> f.urgencyUpcoming
        else -> null
    }
    AppCard(
        modifier = Modifier
            .detectLongPressGesture(onLongPress = onLongClick)
            .clickable(onClick = onClick),
        accentColor = accent,
    ) {
        // Row 1 — leading dot + bill name + amount on the right
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(sp.md),
        ) {
            UrgencyDot(urgency = urgency)
            Text(
                text = bill.name,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            MoneyText(
                text = formatCurrency(bill.amount),
                tone = MoneyTone.Negative,
                style = MaterialTheme.typography.titleMedium,
            )
        }

        Spacer(Modifier.height(sp.sm))

        // Row 2 — chips on left, Paid button on right. Chips get the whole row width
        // when there's no Paid button, otherwise share with the action.
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(sp.sm),
        ) {
            StatusChip(text = shortDueLabel(diff), intent = statusIntentFor(diff))
            StatusChip(
                text = bill.category.name.lowercase().replaceFirstChar { it.uppercase() },
                intent = StatusChipIntent.Neutral,
            )
            Spacer(Modifier.weight(1f))
            TextButton(
                onClick = onMarkPaid,
                contentPadding = PaddingValues(horizontal = sp.sm, vertical = 0.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = stringResource(Res.string.screens_bills_list_mark_paid_cd),
                    modifier = Modifier.padding(end = 4.dp),
                )
                Text(
                    text = stringResource(Res.string.screens_bills_list_paid_button),
                    fontWeight = FontWeight.Medium,
                )
            }
        }

        if (!bill.enabled) {
            Spacer(Modifier.height(sp.xs))
            Text(
                text = stringResource(Res.string.screens_bills_list_reminders_disabled),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.outline,
            )
        }
    }
}

private fun statusIntentFor(diff: Int): StatusChipIntent = when {
    diff < 0 -> StatusChipIntent.Danger
    diff <= 1 -> StatusChipIntent.Warning
    diff <= 7 -> StatusChipIntent.Info
    else -> StatusChipIntent.Neutral
}

/** Short due-relative label — fits the [StatusChip] without truncation on narrow phones. */
private fun shortDueLabel(diff: Int): String = when {
    diff == 0 -> "Today"
    diff == 1 -> "Tomorrow"
    diff in 2..30 -> "Due in ${diff}d"
    diff < 0 -> "Overdue"
    else -> "Day $diff"
}

private fun formatCurrency(value: Double): String {
    val cents = (value * 100).toLong()
    val whole = cents / 100
    val frac = (cents % 100).toString().padStart(2, '0')
    return "$$whole.$frac"
}
