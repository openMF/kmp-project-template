/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.data.sample

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kpt.core.base.data.annotation.DataProvider
import kpt.core.data.debts.DebtRepository
import kpt.core.data.goals.GoalRepository
import kpt.core.data.investments.HoldingRepository
import kpt.core.data.ledger.BudgetRepository
import kpt.core.data.ledger.TransactionRepository
import kpt.core.data.subscriptions.SubscriptionRepository
import kpt.core.datastore.prefs.ForkPreferencesRepository
import kpt.core.model.debts.Debt
import kpt.core.model.debts.DebtKind
import kpt.core.model.goals.Goal
import kpt.core.model.goals.GoalContribution
import kpt.core.model.investments.Holding
import kpt.core.model.investments.WatchSymbol
import kpt.core.model.ledger.Transaction
import kpt.core.model.ledger.TransactionCategory
import kpt.core.model.ledger.TransactionType
import kpt.core.model.ledger.currentYearMonth
import kpt.core.model.subscriptions.Cadence
import kpt.core.model.subscriptions.Subscription
import kpt.core.model.subscriptions.SubscriptionKind
import kotlin.time.Clock

/**
 * The template's showcase sample data — one coherent dataset laid across EVERY data-bearing Money
 * Toolkit feature so each demonstrates its UI populated, consistently, rather than one feature
 * carrying hand-added rows and the rest blank.
 *
 * The template has no backend, so these screens open empty on a fresh install; this writes a small
 * realistic set of transactions + budgets, savings goals, debts, investments and bills/subscriptions
 * on first run. A fork that ships real data replaces or removes this file — the showcase content is
 * the fork's to own, so the "already seeded" flag lives on the fork seam
 * ([ForkPreferencesRepository.isSampleDataSeeded]), not on a framework preference.
 *
 * Runs exactly ONCE: the flag gates it, so a viewer who deletes or edits the samples is never
 * re-seeded. Every row carries a stable `seed-*` id, so a seed interrupted midway and retried
 * overwrites rather than duplicates.
 */
class ShowcaseSampleSeeder internal constructor()

private const val ONE_DAY_MS: Long = 86_400_000L
private const val ONE_HOUR_MS: Long = 3_600_000L

/**
 * Eager (`createdAtStart`): the seed runs on app start with nothing injecting it, exactly as the
 * submit syncers do. `data-ksp` aggregates this `@DataProvider` with no central edit.
 */
@DataProvider(createdAtStart = true)
fun provideShowcaseSampleSeeder(
    scope: CoroutineScope,
    preferences: ForkPreferencesRepository,
    transactions: TransactionRepository,
    budgets: BudgetRepository,
    goals: GoalRepository,
    debts: DebtRepository,
    holdings: HoldingRepository,
    subscriptions: SubscriptionRepository,
): ShowcaseSampleSeeder {
    if (!preferences.isSampleDataSeeded) {
        scope.launch {
            seedTransactionsAndBudgets(transactions, budgets)
            seedGoals(goals)
            seedDebts(debts)
            seedInvestments(holdings)
            seedSubscriptions(subscriptions)
            preferences.markSampleDataSeeded()
        }
    }
    return ShowcaseSampleSeeder()
}

private suspend fun seedTransactionsAndBudgets(
    transactions: TransactionRepository,
    budgets: BudgetRepository,
) {
    val now = Clock.System.now().toEpochMilliseconds()

    // Kept within the last ~30h so every row lands in the current month the F2 screens default to.
    /**
     * A seeded transaction row.
     * @property type whether the entry is income or an expense.
     * @property amount the entry's magnitude in the account currency.
     * @property category the spend/earn category it is filed under.
     * @property note the short human-readable label shown in the list.
     */
    data class Sample(
        val type: TransactionType,
        val amount: Double,
        val category: TransactionCategory,
        val note: String,
    )

    val samples = listOf(
        Sample(TransactionType.INCOME, 3200.0, TransactionCategory.SALARY, "Monthly salary"),
        Sample(TransactionType.EXPENSE, 86.40, TransactionCategory.GROCERIES, "Supermarket"),
        Sample(TransactionType.EXPENSE, 24.50, TransactionCategory.FOOD, "Lunch"),
        Sample(TransactionType.EXPENSE, 42.00, TransactionCategory.TRANSPORT, "Fuel"),
        Sample(TransactionType.EXPENSE, 15.99, TransactionCategory.ENTERTAINMENT, "Movie night"),
        Sample(TransactionType.EXPENSE, 120.00, TransactionCategory.SHOPPING, "New jacket"),
        Sample(TransactionType.EXPENSE, 65.00, TransactionCategory.BILLS, "Phone bill"),
        Sample(TransactionType.EXPENSE, 30.00, TransactionCategory.HEALTH, "Pharmacy"),
    )
    samples.forEachIndexed { index, s ->
        val at = now - index * 4 * ONE_HOUR_MS
        transactions.upsert(
            Transaction(
                id = "seed-txn-$index",
                type = s.type,
                amount = s.amount,
                category = s.category,
                accountId = null,
                note = s.note,
                occurredAtMs = at,
                createdAtMs = at,
                updatedAtMs = at,
            ),
            adjustLinkedAccount = false,
        )
    }

    val month = currentYearMonth()
    budgets.upsertBudget(TransactionCategory.GROCERIES, month, 400.0)
    budgets.upsertBudget(TransactionCategory.FOOD, month, 200.0)
    budgets.upsertBudget(TransactionCategory.TRANSPORT, month, 150.0)
    budgets.upsertBudget(TransactionCategory.ENTERTAINMENT, month, 100.0)
    budgets.upsertBudget(TransactionCategory.SHOPPING, month, 250.0)
}

private suspend fun seedGoals(goals: GoalRepository) {
    val now = Clock.System.now().toEpochMilliseconds()

    /**
     * A seeded savings-goal row.
     * @property id the stable seed id so re-seeding stays idempotent.
     * @property name the goal's display name.
     * @property target the amount the goal is saving towards.
     * @property dueInDays how far in the future the goal's target date sits.
     * @property saved how much has already been contributed.
     */
    data class GoalSample(
        val id: String,
        val name: String,
        val target: Double,
        val dueInDays: Long,
        val saved: Double,
    )

    val samples = listOf(
        GoalSample("seed-goal-emergency", "Emergency Fund", 10_000.0, 180, 6_500.0),
        GoalSample("seed-goal-laptop", "New Laptop", 1_800.0, 90, 1_800.0),
        GoalSample("seed-goal-vacation", "Summer Vacation", 3_000.0, 240, 450.0),
    )
    samples.forEach { g ->
        goals.upsert(
            Goal(
                id = g.id,
                name = g.name,
                targetAmount = g.target,
                targetDateMs = now + g.dueInDays * ONE_DAY_MS,
                createdAtMs = now,
                updatedAtMs = now,
            ),
        )
        goals.addContribution(
            GoalContribution(
                id = "${g.id}-c1",
                goalId = g.id,
                amount = g.saved,
                accountId = null,
                contributedAtMs = now,
            ),
        )
    }
}

private suspend fun seedDebts(debts: DebtRepository) {
    val now = Clock.System.now().toEpochMilliseconds()
    debts.upsert(
        Debt(
            id = "seed-debt-car",
            name = "Car Loan",
            kind = DebtKind.LOAN,
            originalBalance = 20_000.0,
            balance = 12_400.0,
            apr = 6.5,
            minimumPayment = 450.0,
            dueDayOfMonth = 15,
            createdAtMs = now,
            updatedAtMs = now,
        ),
    )
    debts.upsert(
        Debt(
            id = "seed-debt-card",
            name = "Credit Card",
            kind = DebtKind.CREDIT_CARD,
            originalBalance = 5_000.0,
            balance = 2_300.0,
            apr = 19.9,
            minimumPayment = 120.0,
            dueDayOfMonth = 5,
            createdAtMs = now,
            updatedAtMs = now,
        ),
    )
}

private suspend fun seedInvestments(holdings: HoldingRepository) {
    val now = Clock.System.now().toEpochMilliseconds()
    holdings.upsert(
        Holding(
            id = "seed-h-btc",
            symbol = "bitcoin",
            name = "Bitcoin",
            quantity = 0.5,
            costBasisPerUnit = 40_000.0,
            purchaseDateMs = now - 120 * ONE_DAY_MS,
            createdAtMs = now,
            updatedAtMs = now,
        ),
    )
    holdings.upsert(
        Holding(
            id = "seed-h-eth",
            symbol = "ethereum",
            name = "Ethereum",
            quantity = 3.0,
            costBasisPerUnit = 2_000.0,
            purchaseDateMs = now - 60 * ONE_DAY_MS,
            createdAtMs = now,
            updatedAtMs = now,
        ),
    )
    holdings.addToWatchlist(
        WatchSymbol(id = "seed-w-sol", symbol = "solana", name = "Solana", createdAtMs = now),
    )
}

private suspend fun seedSubscriptions(subscriptions: SubscriptionRepository) {
    val now = Clock.System.now().toEpochMilliseconds()

    /**
     * A seeded subscription row.
     * @property id the stable seed id so re-seeding stays idempotent.
     * @property name the subscription's display name.
     * @property kind the subscription's billing cadence / kind.
     * @property amount the per-period charge.
     * @property dueInDays how far in the future the next charge falls.
     * @property category the spend category it is filed under.
     */
    data class SubSample(
        val id: String,
        val name: String,
        val kind: SubscriptionKind,
        val amount: Double,
        val dueInDays: Long,
        val category: String,
    )

    val samples = listOf(
        SubSample("seed-sub-netflix", "Netflix", SubscriptionKind.SUBSCRIPTION, 15.99, 6, "Streaming"),
        SubSample("seed-sub-electricity", "Electricity", SubscriptionKind.BILL, 85.00, 12, "Utilities"),
        SubSample("seed-sub-spotify", "Spotify", SubscriptionKind.SUBSCRIPTION, 9.99, 20, "Streaming"),
    )
    samples.forEach { s ->
        subscriptions.upsert(
            Subscription(
                id = s.id,
                name = s.name,
                kind = s.kind,
                amount = s.amount,
                cadence = Cadence.MONTHLY,
                nextDueMs = now + s.dueInDays * ONE_DAY_MS,
                category = s.category,
                createdAtMs = now,
                updatedAtMs = now,
            ),
        )
    }
}
