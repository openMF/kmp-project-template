/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.store.household.impl

import kotlinx.coroutines.flow.map
import kpt.core.base.store.annotation.CacheKey
import kpt.core.base.store.annotation.StoreProvider
import kpt.core.base.store.infra.StoreFactory
import kpt.core.database.household.dao.HouseholdDao
import kpt.core.database.household.dao.HouseholdMemberDao
import kpt.core.database.household.dao.SharedExpenseDao
import kpt.core.model.household.Household
import kpt.core.model.household.HouseholdMember
import kpt.core.model.household.SharedExpense
import org.mobilenativefoundation.store.store5.MutableStore
import org.mobilenativefoundation.store.store5.SourceOfTruth
import org.mobilenativefoundation.store.store5.Store

/**
 * Offline-only read [Store] for the current household (F8). The demo keeps at most one; key [Unit]
 * returns it as a (possibly empty) list so the Empty state is a simple `isEmpty()` at the repository.
 */
@StoreProvider(id = "households")
@CacheKey(name = "LIST", key = "households")
fun provideHouseholdsStore(dao: HouseholdDao): Store<Unit, List<Household>> =
    StoreFactory.createOfflineStore(
        sourceOfTruth = SourceOfTruth.of(
            reader = { _: Unit -> dao.observeCurrent().map { listOfNotNull(it?.toDomain()) } },
            writer = { _: Unit, items: List<Household> -> items.forEach { dao.upsert(it.toEntity()) } },
            delete = { _: Unit -> dao.clear() },
            deleteAll = { dao.clear() },
        ),
    )

/** Offline-only read [Store] for a household's members, keyed by household id (F8). */
@StoreProvider(id = "householdMembers")
@CacheKey(fn = "forHousehold", key = "householdMembers:{householdId}", params = ["householdId:String"])
fun provideHouseholdMembersStore(dao: HouseholdMemberDao): Store<String, List<HouseholdMember>> =
    StoreFactory.createOfflineStore(
        sourceOfTruth = SourceOfTruth.of(
            reader = { householdId: String ->
                dao.observeByHousehold(householdId).map { rows -> rows.map { it.toDomain() } }
            },
            writer = { _: String, items: List<HouseholdMember> -> items.forEach { dao.upsert(it.toEntity()) } },
            delete = { _: String -> dao.clear() },
            deleteAll = { dao.clear() },
        ),
    )

/** Offline-only read [Store] for a household's shared expenses, keyed by household id (F8). */
@StoreProvider(id = "sharedExpenses")
@CacheKey(fn = "forHousehold", key = "sharedExpenses:{householdId}", params = ["householdId:String"])
fun provideSharedExpensesStore(dao: SharedExpenseDao): Store<String, List<SharedExpense>> =
    StoreFactory.createOfflineStore(
        sourceOfTruth = SourceOfTruth.of(
            reader = { householdId: String ->
                dao.observeByHousehold(householdId).map { rows -> rows.map { it.toDomain() } }
            },
            writer = { _: String, items: List<SharedExpense> -> items.forEach { dao.upsert(it.toEntity()) } },
            delete = { _: String -> dao.clear() },
            deleteAll = { dao.clear() },
        ),
    )

/**
 * Per-item WRITE store for the household record (F8) — household creation + the cloud-sync toggle flow
 * through `store.write`, so the repository never calls the DAO for the write.
 */
@StoreProvider(id = "householdsMutable", logout = false)
fun provideHouseholdWriteStore(dao: HouseholdDao): MutableStore<String, Household> =
    StoreFactory.createOfflineMutableStore(
        sourceOfTruth = SourceOfTruth.of(
            reader = { _: String -> dao.observeCurrent().map { it?.toDomain() } },
            writer = { _: String, item: Household -> dao.upsert(item.toEntity()) },
            delete = { _: String -> dao.clear() },
            deleteAll = { dao.clear() },
        ),
    )

/** Per-item WRITE store for household members (F8) — invite-accept + seed adds go through `store.write`. */
@StoreProvider(id = "householdMembersMutable", logout = false)
fun provideHouseholdMemberWriteStore(dao: HouseholdMemberDao): MutableStore<String, HouseholdMember> =
    StoreFactory.createOfflineMutableStore(
        sourceOfTruth = SourceOfTruth.of(
            reader = { id: String -> dao.observeById(id).map { it?.toDomain() } },
            writer = { _: String, item: HouseholdMember -> dao.upsert(item.toEntity()) },
            delete = { id: String -> dao.deleteById(id) },
            deleteAll = { dao.clear() },
        ),
    )

/**
 * Per-item WRITE store for shared expenses (F8) — the MUTABLE archetype's write path. Every expense
 * mutation (add + sync-state transition) flows through `store.write`, keeping the repository off the
 * DAO. The cloud mirror + conflict resolution are layered on top in the repository via
 * [HouseholdSyncRemote] + [SharedExpenseConflictResolver].
 */
@StoreProvider(id = "sharedExpensesMutable", logout = false)
fun provideSharedExpenseWriteStore(dao: SharedExpenseDao): MutableStore<String, SharedExpense> =
    StoreFactory.createOfflineMutableStore(
        sourceOfTruth = SourceOfTruth.of(
            reader = { id: String -> dao.observeById(id).map { it?.toDomain() } },
            writer = { _: String, item: SharedExpense -> dao.upsert(item.toEntity()) },
            delete = { id: String -> dao.deleteById(id) },
            deleteAll = { dao.clear() },
        ),
    )
