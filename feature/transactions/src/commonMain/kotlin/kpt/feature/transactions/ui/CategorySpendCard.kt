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

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kpt.core.base.designsystem.component.AppCard
import kpt.core.designsystem.component.MoneyText
import kpt.core.designsystem.component.MoneyTone
import kpt.core.designsystem.theme.spacing
import kpt.core.model.ledger.CategorySpend
import kpt.feature.transactions.generated.resources.Res
import kpt.feature.transactions.generated.resources.screens_budgets_no_budget
import kpt.feature.transactions.generated.resources.screens_budgets_over_by
import kpt.feature.transactions.generated.resources.screens_budgets_remaining
import kpt.feature.transactions.generated.resources.screens_budgets_set_limit_hint
import org.jetbrains.compose.resources.stringResource

/**
 * One category's spend-vs-budget card: a category-icon tile, the category label, spent / limit
 * (mono), a `LinearProgressIndicator` (tinted error when over budget, warning at cap), and the
 * remaining (or over-by) figure. A category with spend but no budget shows the spend plus a
 * set-a-limit hint. Tapping opens the budget-edit form for the category.
 */
@Composable
internal fun CategorySpendCard(
    spend: CategorySpend,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val sp = MaterialTheme.spacing
    val limit = spend.limit
    AppCard(
        modifier = modifier.clickable(onClick = onClick),
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(sp.sm)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(sp.sm),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.size(40.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = transactionCategoryIcon(spend.category),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Spacer(Modifier.width(sp.md))
                Text(
                    text = transactionCategoryLabel(spend.category),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    modifier = Modifier.weight(1f),
                )
                if (limit != null) {
                    MoneyText(
                        text = "${formatMoney(spend.spent)} / ${formatMoney(limit)}",
                        tone = if (spend.isOverBudget) MoneyTone.Negative else MoneyTone.Neutral,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    )
                } else {
                    MoneyText(
                        text = formatMoney(spend.spent),
                        tone = MoneyTone.Neutral,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    )
                }
            }
            if (limit != null) {
                val progress = (spend.progress ?: 0.0).coerceIn(0.0, 1.0).toFloat()
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(8.dp),
                    color = when {
                        spend.isOverBudget -> MaterialTheme.colorScheme.error
                        progress >= AT_CAP_FRACTION -> MaterialTheme.colorScheme.tertiary
                        else -> MaterialTheme.colorScheme.primary
                    },
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                )
                val remaining = spend.remaining ?: 0.0
                Text(
                    text = if (spend.isOverBudget) {
                        stringResource(Res.string.screens_budgets_over_by, formatMoney(-remaining))
                    } else {
                        stringResource(Res.string.screens_budgets_remaining, formatMoney(remaining))
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = if (spend.isOverBudget) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            } else {
                val noBudget = stringResource(Res.string.screens_budgets_no_budget)
                val hint = stringResource(Res.string.screens_budgets_set_limit_hint)
                Text(
                    text = "$noBudget · $hint",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

private const val AT_CAP_FRACTION = 0.9f
