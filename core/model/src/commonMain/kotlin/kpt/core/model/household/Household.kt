/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.model.household

import kotlinx.serialization.Serializable

/** A shared household — local-first, with optional cloud sync (F8). */
@Serializable
data class Household(
    /** Stable id. */
    val id: String,
    /** Display name, e.g. "Flat 3B". */
    val name: String,
    /** Shareable code a new member enters to join. */
    val inviteCode: String,
    /** Whether cloud sync is turned on (the one auth/network surface). */
    val cloudSyncEnabled: Boolean,
    /** Creation time (epoch ms). */
    val createdAtMs: Long,
)

/** A member of a [Household] (F8). */
@Serializable
data class HouseholdMember(
    /** Stable id. */
    val id: String,
    /** The household this member belongs to. */
    val householdId: String,
    /** Display name. */
    val name: String,
    /** Role within the household. */
    val role: MemberRole,
    /** Join time (epoch ms). */
    val joinedAtMs: Long,
)

/** A member's role in a household (F8). */
@Serializable
enum class MemberRole {
    /** Created or owns the household. */
    OWNER,

    /** An invited member. */
    MEMBER,
}

/** How a [SharedExpense] is divided among members (F8). */
@Serializable
enum class SplitKind {
    /** Split equally among EVERY member, the payer included. */
    EQUAL,

    /** The payer fronted it for the OTHERS — split equally among everyone except the payer. */
    OTHERS,
}

/** The sync state of a single [SharedExpense] write (F8). */
@Serializable
enum class SyncState {
    /** Committed locally and mirrored to the remote. */
    SYNCED,

    /** Committed locally, waiting to reach the remote (offline or queued). */
    PENDING,

    /** The remote had a diverging value — awaiting a keep-mine / keep-theirs resolution. */
    CONFLICT,
}

/** A shared expense logged against a household (F8). The MUTABLE write-sync archetype's payload. */
@Serializable
data class SharedExpense(
    /** Stable id (also the sync key). */
    val id: String,
    /** The household this expense belongs to. */
    val householdId: String,
    /** What it was for. */
    val description: String,
    /** The total amount paid. */
    val amount: Double,
    /** The member who paid. */
    val paidByMemberId: String,
    /** How it is split. */
    val split: SplitKind,
    /** When it happened (epoch ms). */
    val occurredAtMs: Long,
    /** This write's sync state. */
    val syncState: SyncState,
    /** Last-updated time (epoch ms) — the last-writer-wins tiebreak. */
    val updatedAtMs: Long,
    /**
     * When [syncState] is [SyncState.CONFLICT], the remote ("theirs") amount, carried on the row so the
     * conflict list + keep-theirs resolution need no extra remote read. Null otherwise.
     */
    val conflictRemoteAmount: Double? = null,
)

/** A member's net position in the household: positive = owed to them, negative = they owe (F8). */
@Serializable
data class MemberBalance(
    /** The member. */
    val member: HouseholdMember,
    /** Net = what they paid − what they owe, across all shared expenses. */
    val net: Double,
)

/** The household sync surface shown in the status chip + sync-settings (F8). */
@Serializable
data class SyncStatus(
    /** Whether cloud sync is on. */
    val enabled: Boolean,
    /** Number of expenses not yet mirrored to the remote. */
    val pendingCount: Int,
    /** Number of expenses awaiting conflict resolution. */
    val conflictCount: Int,
    /** When the last successful sync completed (epoch ms), or null if never. */
    val lastSyncedMs: Long?,
)

/**
 * The composed read-model the household home screen renders (F8). A null [household] is the "no
 * household yet" state (the Create / Join empty surface); otherwise the shared space is populated.
 */
@Serializable
data class HouseholdHome(
    /** The current household, or null when none has been created/joined. */
    val household: Household?,
    /** Members, join order. */
    val members: List<HouseholdMember>,
    /** Net position per member (who owes whom). */
    val balances: List<MemberBalance>,
    /** Shared expenses, newest-first — the activity feed. */
    val expenses: List<SharedExpense>,
    /** The cloud-sync surface for the status chip. */
    val syncStatus: SyncStatus,
)

/** One unresolved field-level divergence between the local and remote copy of an expense (F8). */
@Serializable
data class SharedExpenseConflict(
    /** The expense in conflict. */
    val expenseId: String,
    /** The expense description, for display. */
    val description: String,
    /** The local ("mine") amount. */
    val mineAmount: Double,
    /** The remote ("theirs") amount. */
    val theirsAmount: Double,
)

/**
 * Net balance per member across [expenses], under each expense's [SplitKind]. Pure.
 *
 * EQUAL: the amount splits across every member (payer included). OTHERS: it splits across everyone but
 * the payer (who fronted it). A member's net is what they paid minus the shares they owe.
 */
fun memberBalancesOf(members: List<HouseholdMember>, expenses: List<SharedExpense>): List<MemberBalance> {
    if (members.isEmpty()) return emptyList()
    val net = members.associate { it.id to 0.0 }.toMutableMap()
    for (expense in expenses) {
        net[expense.paidByMemberId] = (net[expense.paidByMemberId] ?: 0.0) + expense.amount
        val owing = when (expense.split) {
            SplitKind.EQUAL -> members.map { it.id }
            SplitKind.OTHERS -> members.map { it.id }.filterNot { it == expense.paidByMemberId }
        }
        if (owing.isNotEmpty()) {
            val share = expense.amount / owing.size
            owing.forEach { memberId -> net[memberId] = (net[memberId] ?: 0.0) - share }
        }
    }
    return members.map { MemberBalance(member = it, net = net[it.id] ?: 0.0) }
}

/** Total shared spending across [expenses]. Pure. */
fun totalSharedSpendOf(expenses: List<SharedExpense>): Double = expenses.sumOf { it.amount }

/** The sync status folded from a household's cloud-sync flag + its expenses' sync states. Pure. */
fun syncStatusOf(cloudSyncEnabled: Boolean, expenses: List<SharedExpense>, lastSyncedMs: Long?): SyncStatus =
    SyncStatus(
        enabled = cloudSyncEnabled,
        pendingCount = expenses.count { it.syncState == SyncState.PENDING },
        conflictCount = expenses.count { it.syncState == SyncState.CONFLICT },
        lastSyncedMs = lastSyncedMs,
    )
