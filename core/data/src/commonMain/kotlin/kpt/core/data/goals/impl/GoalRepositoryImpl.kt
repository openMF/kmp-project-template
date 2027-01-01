/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.data.goals.impl

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kpt.core.base.data.annotation.FromStore
import kpt.core.base.data.annotation.RepositoryBinding
import kpt.core.base.store.screen.FetchPolicy
import kpt.core.base.store.screen.ScreenDataStream
import kpt.core.base.store.screen.asScreenStream
import kpt.core.data.goals.GoalRepository
import kpt.core.data.money.AccountRepository
import kpt.core.database.goals.dao.GoalContributionDao
import kpt.core.database.goals.dao.GoalDao
import kpt.core.model.goals.Goal
import kpt.core.model.goals.GoalContribution
import kpt.core.store.config.AppCacheKeys
import kpt.core.store.config.AppStoreIds
import kpt.core.store.goals.impl.provideGoalDetailStore
import kpt.core.store.goals.impl.toDomain
import org.mobilenativefoundation.store.store5.MutableStore
import org.mobilenativefoundation.store.store5.Store
import org.mobilenativefoundation.store.store5.StoreWriteRequest

/**
 * Local-only impl of [GoalRepository].
 *
 * Read-path contract: [goals] builds the offline-local [ScreenDataStream] (CACHE_ONLY) over the
 * domain-emitting `provideGoalsStore` (key [Unit]); progress is folded by the ViewModel from
 * [savedByGoal]. Writes go through the per-item write stores ([upsert]/[delete]/[addContribution]).
 *
 * Cross-feature write seam: when a [GoalContribution] carries an [GoalContribution.accountId], the
 * contribution debits that F1 account's balance via [AccountRepository.adjustBalance]. This is the
 * sole dependency on another feature's data, injected as the [AccountRepository] contract.
 */
@RepositoryBinding(binds = GoalRepository::class)
internal class GoalRepositoryImpl(
    @FromStore(AppStoreIds.Goals) private val goalsStore: Store<Unit, List<Goal>>,
    @FromStore(AppStoreIds.GoalsMutable) private val goalsWriteStore: MutableStore<String, Goal>,
    @FromStore(AppStoreIds.GoalContributionsMutable)
    private val contributionsWriteStore: MutableStore<String, GoalContribution>,
    private val goalDao: GoalDao,
    private val contributionDao: GoalContributionDao,
    private val accountRepository: AccountRepository,
) : GoalRepository {

    override fun goals(scope: CoroutineScope): ScreenDataStream<List<Goal>> = goalsStore.asScreenStream(
        key = Unit,
        cacheKey = AppCacheKeys.Goals.LIST,
        scope = scope,
        fetchPolicy = FetchPolicy.CACHE_ONLY,
        isEmpty = { it.isEmpty() },
    )

    // Repository-internal keyed detail store — a single goal as a ScreenDataStream.
    private val goalDetailStore = provideGoalDetailStore(goalDao)

    override fun goalDetail(id: String, scope: CoroutineScope): ScreenDataStream<Goal> =
        goalDetailStore.asScreenStream(
            key = id,
            cacheKey = AppCacheKeys.Goals.item(id),
            scope = scope,
            fetchPolicy = FetchPolicy.CACHE_ONLY,
        )

    override fun savedByGoal(): Flow<Map<String, Double>> =
        contributionDao.observeAll().map { rows ->
            rows.groupBy { it.goalId }.mapValues { (_, cs) -> cs.sumOf { it.amount } }
        }

    override fun savedForGoal(goalId: String): Flow<Double> = contributionDao.observeSavedForGoal(goalId)

    override fun totalSaved(): Flow<Double> = contributionDao.observeTotalSaved()

    override fun contributions(goalId: String): Flow<List<GoalContribution>> =
        contributionDao.observeForGoal(goalId).map { rows -> rows.map { it.toDomain() } }

    override suspend fun upsert(goal: Goal) {
        goalsWriteStore.write(StoreWriteRequest.of<String, Goal, Any>(key = goal.id, value = goal))
    }

    override suspend fun delete(goalId: String) {
        // Cascade the contributions first (append-only, no single-key store op), then the goal.
        contributionDao.deleteForGoal(goalId)
        goalsWriteStore.clear(goalId)
    }

    override suspend fun addContribution(contribution: GoalContribution) {
        contributionsWriteStore.write(
            StoreWriteRequest.of<String, GoalContribution, Any>(key = contribution.id, value = contribution),
        )
        // Cross-feature seam: a linked account is debited by the contributed amount.
        contribution.accountId?.let { accountId ->
            accountRepository.adjustBalance(accountId, -contribution.amount, contribution.contributedAtMs)
        }
    }
}
