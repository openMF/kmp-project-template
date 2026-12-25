/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.store.money.impl

import kpt.core.database.money.entity.AccountEntity
import kpt.core.model.money.Account

/**
 * Entity ⇄ domain mappers for the accounts feature. They live in `core/store` (the lowest layer
 * that sees BOTH the Room [AccountEntity] and the domain [Account]) so [provideAccountsStore]'s
 * `SourceOfTruth` can emit the DOMAIN model per the read-path contract; `AccountRepositoryImpl`
 * consumes them for its DAO-direct reads and its write path ([toEntity]).
 *
 * `isLiability` is NOT mapped — it is a derived property on [Account] (kind == LOAN), so there is
 * one source of truth and the entity has no redundant column.
 */
fun AccountEntity.toDomain(): Account = Account(
    id = id,
    name = name,
    kind = kind,
    currencyCode = currencyCode,
    currentBalance = currentBalance,
    createdAtMs = createdAtMs,
    updatedAtMs = updatedAtMs,
)

/** @see toDomain — the persistable inverse used by the repository's write path. */
fun Account.toEntity(): AccountEntity = AccountEntity(
    id = id,
    name = name,
    kind = kind,
    currencyCode = currencyCode,
    currentBalance = currentBalance,
    createdAtMs = createdAtMs,
    updatedAtMs = updatedAtMs,
)
