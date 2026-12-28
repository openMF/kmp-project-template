/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
@file:OptIn(ExperimentalCoroutinesApi::class, ExperimentalUuidApi::class, ExperimentalTime::class)

package kpt.core.data.household.impl

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kpt.core.base.data.annotation.FromStore
import kpt.core.base.data.annotation.RepositoryBinding
import kpt.core.base.store.screen.FetchPolicy
import kpt.core.base.store.screen.ScreenDataStream
import kpt.core.base.store.screen.ScreenState
import kpt.core.base.store.screen.asLocalScreenDataStream
import kpt.core.base.store.screen.asScreenStream
import kpt.core.data.household.HouseholdRepository
import kpt.core.database.household.dao.HouseholdDao
import kpt.core.database.household.dao.SharedExpenseDao
import kpt.core.model.household.Household
import kpt.core.model.household.HouseholdHome
import kpt.core.model.household.HouseholdMember
import kpt.core.model.household.MemberRole
import kpt.core.model.household.SharedExpense
import kpt.core.model.household.SharedExpenseConflict
import kpt.core.model.household.SplitKind
import kpt.core.model.household.SyncState
import kpt.core.model.household.memberBalancesOf
import kpt.core.model.household.syncStatusOf
import kpt.core.store.config.AppCacheKeys
import kpt.core.store.config.AppStoreIds
import kpt.core.store.household.impl.HouseholdSyncRemote
import kpt.core.store.household.impl.SharedExpenseConflictResolver
import kpt.core.store.household.impl.toDomain
import org.mobilenativefoundation.store.store5.MutableStore
import org.mobilenativefoundation.store.store5.Store
import org.mobilenativefoundation.store.store5.StoreWriteRequest
import kotlin.concurrent.Volatile
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/**
 * Local-first impl of [HouseholdRepository] (F8).
 *
 * Reads: [home] and [conflicts] stream through the household / member / shared-expense read stores,
 * re-keyed by the current household id. Writes: household creation, member adds and expense writes all
 * go through MutableStores (never the DAO), satisfying the store-write contract.
 *
 * Cloud sync (the showcase): with sync OFF an expense is committed locally as [SyncState.SYNCED] (no
 * remote). Turning sync ON marks the local backlog [SyncState.PENDING] and drains it via [syncNow];
 * each pending expense is mirrored to the [HouseholdSyncRemote] and the echo reconciled by
 * [SharedExpenseConflictResolver] — a diverging echo lands as [SyncState.CONFLICT] (carrying the remote
 * amount) for the user to resolve keep-mine / keep-theirs. No network, no secrets, no sign-in.
 */
@RepositoryBinding(binds = HouseholdRepository::class)
internal class HouseholdRepositoryImpl(
    @FromStore(AppStoreIds.Households) private val householdsStore: Store<Unit, List<Household>>,
    @FromStore(AppStoreIds.HouseholdMembers) private val membersStore: Store<String, List<HouseholdMember>>,
    @FromStore(AppStoreIds.SharedExpenses) private val expensesStore: Store<String, List<SharedExpense>>,
    @FromStore(AppStoreIds.HouseholdsMutable) private val householdWriteStore: MutableStore<String, Household>,
    @FromStore(AppStoreIds.HouseholdMembersMutable) private val memberWriteStore: MutableStore<String, HouseholdMember>,
    @FromStore(AppStoreIds.SharedExpensesMutable) private val expenseWriteStore: MutableStore<String, SharedExpense>,
    private val householdDao: HouseholdDao,
    private val expenseDao: SharedExpenseDao,
    private val remote: HouseholdSyncRemote,
) : HouseholdRepository {

    private val conflictResolver = SharedExpenseConflictResolver()

    @Volatile
    private var lastSyncedMs: Long? = null

    override fun home(scope: CoroutineScope): ScreenDataStream<HouseholdHome> =
        currentHousehold(scope).flatMapLatest { household ->
            if (household == null) {
                flowOf(EMPTY_HOME)
            } else {
                combine(
                    membersStreamFlow(household.id, scope),
                    expensesStreamFlow(household.id, scope),
                ) { members, expenses ->
                    HouseholdHome(
                        household = household,
                        members = members,
                        balances = memberBalancesOf(members, expenses),
                        expenses = expenses,
                        syncStatus = syncStatusOf(household.cloudSyncEnabled, expenses, lastSyncedMs),
                    )
                }
            }
        }.asLocalScreenDataStream()

    override fun members(scope: CoroutineScope): Flow<List<HouseholdMember>> =
        currentHousehold(scope).flatMapLatest { household ->
            if (household == null) flowOf(emptyList()) else membersStreamFlow(household.id, scope)
        }

    override fun conflicts(scope: CoroutineScope): ScreenDataStream<List<SharedExpenseConflict>> =
        currentHousehold(scope).flatMapLatest { household ->
            if (household == null) {
                flowOf(emptyList())
            } else {
                expensesStreamFlow(household.id, scope).map { expenses ->
                    expenses.filter { it.syncState == SyncState.CONFLICT }.map {
                        SharedExpenseConflict(
                            expenseId = it.id,
                            description = it.description,
                            mineAmount = it.amount,
                            theirsAmount = it.conflictRemoteAmount ?: it.amount,
                        )
                    }
                }
            }
        }.asLocalScreenDataStream()

    override suspend fun createHousehold(name: String) {
        val now = now()
        val id = Uuid.random().toString()
        householdWriteStore.write(
            StoreWriteRequest.of<String, Household, Any>(
                key = id,
                value = Household(
                    id = id,
                    name = name,
                    inviteCode = Uuid.random().toString().take(INVITE_CODE_LENGTH).uppercase(),
                    cloudSyncEnabled = false,
                    createdAtMs = now,
                ),
            ),
        )
        writeMember(householdId = id, name = name, role = MemberRole.OWNER, now = now)
    }

    override suspend fun addMember(name: String) {
        val household = currentHouseholdOnce() ?: return
        writeMember(householdId = household.id, name = name, role = MemberRole.MEMBER, now = now())
    }

    override suspend fun addSharedExpense(
        description: String,
        amount: Double,
        paidByMemberId: String,
        split: SplitKind,
    ) {
        val household = currentHouseholdOnce() ?: return
        val now = now()
        val expense = SharedExpense(
            id = Uuid.random().toString(),
            householdId = household.id,
            description = description,
            amount = amount,
            paidByMemberId = paidByMemberId,
            split = split,
            occurredAtMs = now,
            syncState = if (household.cloudSyncEnabled) SyncState.PENDING else SyncState.SYNCED,
            updatedAtMs = now,
        )
        writeExpense(expense)
        if (household.cloudSyncEnabled) mirrorOne(expense)
    }

    override suspend fun setCloudSync(enabled: Boolean) {
        val household = currentHouseholdOnce() ?: return
        householdWriteStore.write(
            StoreWriteRequest.of<String, Household, Any>(
                key = household.id,
                value = household.copy(cloudSyncEnabled = enabled),
            ),
        )
        val expenses = expenseDao.getExpenses(household.id).map { it.toDomain() }
        if (enabled) {
            expenses.forEach { writeExpense(it.copy(syncState = SyncState.PENDING, conflictRemoteAmount = null)) }
            syncNow()
        } else {
            expenses.forEach { writeExpense(it.copy(syncState = SyncState.SYNCED, conflictRemoteAmount = null)) }
        }
    }

    override suspend fun syncNow() {
        currentExpenses().filter { it.syncState == SyncState.PENDING }.forEach { mirrorOne(it) }
    }

    override suspend fun resolveConflict(expenseId: String, keepMine: Boolean) {
        val mine = expenseDao.getById(expenseId)?.toDomain() ?: return
        val now = now()
        if (keepMine) {
            remote.forcePush(mine, idempotencyKeyFor(mine))
            writeExpense(mine.copy(syncState = SyncState.SYNCED, conflictRemoteAmount = null, updatedAtMs = now))
        } else {
            val theirsAmount = mine.conflictRemoteAmount ?: mine.amount
            writeExpense(
                mine.copy(
                    amount = theirsAmount,
                    syncState = SyncState.SYNCED,
                    conflictRemoteAmount = null,
                    updatedAtMs = now,
                ),
            )
        }
        lastSyncedMs = now
    }

    override suspend fun currentExpenses(): List<SharedExpense> {
        val household = currentHouseholdOnce() ?: return emptyList()
        return expenseDao.getExpenses(household.id).map { it.toDomain() }
    }

    // Mirror one expense to the demo remote and fold the echo into a SYNCED / CONFLICT local write.
    private suspend fun mirrorOne(expense: SharedExpense) {
        val echo = remote.push(expense, idempotencyKeyFor(expense))
        val resolution = conflictResolver.resolve(server = echo, client = expense)
        val resolved = if (resolution.diverged) {
            expense.copy(syncState = SyncState.CONFLICT, conflictRemoteAmount = echo.amount, updatedAtMs = now())
        } else {
            resolution.value.copy(syncState = SyncState.SYNCED, conflictRemoteAmount = null, updatedAtMs = now())
        }
        writeExpense(resolved)
        lastSyncedMs = now()
    }

    private suspend fun writeExpense(expense: SharedExpense) {
        expenseWriteStore.write(StoreWriteRequest.of<String, SharedExpense, Any>(key = expense.id, value = expense))
    }

    private suspend fun writeMember(householdId: String, name: String, role: MemberRole, now: Long) {
        val id = Uuid.random().toString()
        memberWriteStore.write(
            StoreWriteRequest.of<String, HouseholdMember, Any>(
                key = id,
                value = HouseholdMember(
                    id = id,
                    householdId = householdId,
                    name = name,
                    role = role,
                    joinedAtMs = now,
                ),
            ),
        )
    }

    private fun currentHousehold(scope: CoroutineScope): Flow<Household?> =
        householdsStore.asScreenStream(
            key = Unit,
            cacheKey = AppCacheKeys.Households.LIST,
            scope = scope,
            fetchPolicy = FetchPolicy.CACHE_ONLY,
        ).state.map { contentOf(it).firstOrNull() }

    private fun membersStreamFlow(householdId: String, scope: CoroutineScope): Flow<List<HouseholdMember>> =
        membersStore.asScreenStream(
            key = householdId,
            cacheKey = AppCacheKeys.HouseholdMembers.forHousehold(householdId),
            scope = scope,
            fetchPolicy = FetchPolicy.CACHE_ONLY,
        ).state.map { contentOf(it) }

    private fun expensesStreamFlow(householdId: String, scope: CoroutineScope): Flow<List<SharedExpense>> =
        expensesStore.asScreenStream(
            key = householdId,
            cacheKey = AppCacheKeys.SharedExpenses.forHousehold(householdId),
            scope = scope,
            fetchPolicy = FetchPolicy.CACHE_ONLY,
        ).state.map { contentOf(it) }

    // One-shot current-household lookup for the write paths (the read store has no one-shot API).
    private suspend fun currentHouseholdOnce(): Household? = householdDao.getCurrent()?.toDomain()

    private fun idempotencyKeyFor(expense: SharedExpense): String =
        "household:${expense.id}:${expense.updatedAtMs}"

    private fun now(): Long = Clock.System.now().toEpochMilliseconds()

    private fun <T> contentOf(state: ScreenState<List<T>>): List<T> =
        (state as? ScreenState.Content<List<T>>)?.data.orEmpty()

    private companion object {
        const val INVITE_CODE_LENGTH = 6
        val EMPTY_HOME = HouseholdHome(
            household = null,
            members = emptyList(),
            balances = emptyList(),
            expenses = emptyList(),
            syncStatus = syncStatusOf(cloudSyncEnabled = false, expenses = emptyList(), lastSyncedMs = null),
        )
    }
}
