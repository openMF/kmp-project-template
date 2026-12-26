/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.network.jsonplaceholder.api

import de.jensklingenberg.ktorfit.http.Body
import de.jensklingenberg.ktorfit.http.DELETE
import de.jensklingenberg.ktorfit.http.GET
import de.jensklingenberg.ktorfit.http.Header
import de.jensklingenberg.ktorfit.http.PUT
import de.jensklingenberg.ktorfit.http.Path
import de.jensklingenberg.ktorfit.http.Query
import kpt.core.base.network.annotation.ApiBinding
import kpt.core.network.jsonplaceholder.dto.CloudTodoDto

/**
 * jsonplaceholder `/todos` — a free WRITABLE demo REST API (POST/PUT/DELETE accepted, echoed back).
 * The template's other demo APIs (CoinGecko/FRED/WorldBank/Frankfurter) are read-only, so this
 * is the only endpoint that can showcase the Store5 MUTABLE write archetype, the idempotent submit
 * and the local-first delete end-to-end.
 * Ktorfit-generated impl — raw DTO returns, no NetworkResult (matches the demo pipeline).
 */
@ApiBinding("jsonplaceholder")
interface JsonPlaceholderApi {
    /**
     * One todo by id.
     *
     * @param id jsonplaceholder's todo id.
     */
    @GET("todos/{id}")
    suspend fun getTodo(@Path("id") id: Int): CloudTodoDto

    /**
     * One owner's todos (`GET /todos?userId={userId}`), or every todo when [userId] is null — the
     * owner-scoped list's fetcher, keyed by the signed-in `OwnerScope`.
     */
    @GET("todos")
    suspend fun getTodos(@Query("userId") userId: Int?): List<CloudTodoDto>

    /**
     * Write-back (`PUT /todos/{id}`) — jsonplaceholder echoes the body as if persisted.
     *
     * @param idempotencyKey the `Idempotency-Key` header: ONE key per user intent, the SAME key on every
     *   retry of it, so a server that de-duplicates returns the first result instead of applying the
     *   write twice. jsonplaceholder ignores the header; a real backend is what it is for.
     */
    @PUT("todos/{id}")
    suspend fun updateTodo(
        @Path("id") id: Int,
        @Body todo: CloudTodoDto,
        @Header("Idempotency-Key") idempotencyKey: String,
    ): CloudTodoDto

    /** Remote delete (`DELETE /todos/{id}`) — jsonplaceholder answers 200 and forgets; it never persists. */
    @DELETE("todos/{id}")
    suspend fun deleteTodo(@Path("id") id: Int)
}
