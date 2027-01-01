/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.store.goals.impl

import kotlinx.coroutines.flow.map
import kpt.core.base.store.annotation.CacheKey
import kpt.core.base.store.annotation.StoreProvider
import kpt.core.base.store.infra.StoreFactory
import kpt.core.database.goals.dao.GoalContributionDao
import kpt.core.database.goals.dao.GoalDao
import kpt.core.database.goals.entity.GoalEntity
import kpt.core.model.goals.Goal
import kpt.core.model.goals.GoalContribution
import org.mobilenativefoundation.store.store5.MutableStore
import org.mobilenativefoundation.store.store5.SourceOfTruth
import org.mobilenativefoundation.store.store5.Store

/**
 * Build an offline-only [Store] for all savings goals (F3).
 *
 * Backed exclusively by [GoalDao] (OFFLINE_LOCAL_ONLY archetype) — goals are user-managed local
 * records with no remote sync. Key [Unit] returns every goal newest-first; the repository joins
 * each goal with its summed contributions (from [GoalContributionDao]) to compute progress.
 */
@StoreProvider(id = "goals")
@CacheKey(name = "LIST", key = "goals")
@CacheKey(fn = "item", key = "goal:{id}", params = ["id:String"])
fun provideGoalsStore(dao: GoalDao): Store<Unit, List<Goal>> = StoreFactory.createOfflineStore(
    sourceOfTruth = SourceOfTruth.of(
        reader = { _: Unit -> dao.observeAll().map { rows -> rows.map(GoalEntity::toDomain) } },
        writer = { _: Unit, goals: List<Goal> -> goals.forEach { dao.upsert(it.toEntity()) } },
        delete = { _: Unit -> dao.clear() },
        deleteAll = { dao.clear() },
    ),
)

/**
 * Keyed per-goal detail [Store] — emits the DOMAIN [Goal] for a single id, or no-data (→ Empty)
 * when absent/deleted. Repository-internal (not DI-registered); backs the detail screen's read.
 */
// store-binding: internal — repository-internal; GoalRepository calls it directly.
fun provideGoalDetailStore(dao: GoalDao): Store<String, Goal> = StoreFactory.createOfflineStore(
    sourceOfTruth = SourceOfTruth.of(
        reader = { id: String -> dao.observeById(id).map { it?.toDomain() } },
        writer = { _: String, _: Goal -> },
        delete = { id: String -> dao.deleteById(id) },
        deleteAll = { dao.clear() },
    ),
)

/**
 * Per-item WRITE store for goals (keyed by goal id). Every goal mutation flows through
 * `store.write` / `store.clear`, so the repository never touches the DAO for upsert/delete.
 */
@StoreProvider(id = "goalsMutable", logout = false)
fun provideGoalsWriteStore(dao: GoalDao): MutableStore<String, Goal> =
    StoreFactory.createOfflineMutableStore(
        sourceOfTruth = SourceOfTruth.of(
            reader = { id: String -> dao.observeById(id).map { it?.toDomain() } },
            writer = { _: String, goal: Goal -> dao.upsert(goal.toEntity()) },
            delete = { id: String -> dao.deleteById(id) },
            deleteAll = { dao.clear() },
        ),
    )

/**
 * Per-item WRITE store for goal contributions (keyed by contribution id). Contributions are
 * append-only; the repository writes each via `store.write`, keeping mutations on the store path
 * (never a raw DAO insert). Local-only.
 */
@StoreProvider(id = "goalContributionsMutable", logout = false)
fun provideGoalContributionsWriteStore(dao: GoalContributionDao): MutableStore<String, GoalContribution> =
    StoreFactory.createOfflineMutableStore(
        sourceOfTruth = SourceOfTruth.of(
            reader = { _: String -> dao.observeAll().map { rows -> rows.firstOrNull()?.toDomain() } },
            writer = { _: String, c: GoalContribution -> dao.insert(c.toEntity()) },
            delete = { _: String -> dao.clear() },
            deleteAll = { dao.clear() },
        ),
    )

/**
 * Paired read [Store] for goal contributions — carries the logout purge for the contributions table.
 * [provideGoalContributionsWriteStore] opts out (Store5 cannot register a `MutableStore`); this
 * registered read store over the same [GoalContributionDao] wipes `goal_contributions` on sign-out.
 */
@StoreProvider(id = "goalContributions")
fun provideGoalContributionsReadStore(dao: GoalContributionDao): Store<Unit, List<GoalContribution>> =
    StoreFactory.createOfflineStore(
        sourceOfTruth = SourceOfTruth.of(
            reader = { _: Unit -> dao.observeAll().map { rows -> rows.map { it.toDomain() } } },
            writer = { _: Unit, _: List<GoalContribution> -> },
            delete = { _: Unit -> dao.clear() },
            deleteAll = { dao.clear() },
        ),
    )
