/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
@file:OptIn(ExperimentalTime::class, ExperimentalUuidApi::class)

package kpt.feature.goals.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toLocalDateTime
import kpt.core.base.store.screen.ScreenState
import kpt.core.base.store.submit.SubmitHandler
import kpt.core.base.store.submit.submitHandler
import kpt.core.base.ui.viewmodel.BaseViewModel
import kpt.core.data.goals.GoalRepository
import kpt.core.model.goals.Goal
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.time.Instant
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/**
 * ViewModel for `AddOrEditGoalScreen` — the INPUT/FORM shape (add or edit a goal).
 *
 * Form fields are Compose snapshot state ([nameText], [targetText], [targetDateText]). In edit mode
 * ([goalId] non-null) the form hydrates once from the goal's settled read state. [saveSubmit] is the
 * write side (`SubmitHandler`): on save it upserts the goal via [GoalRepository.upsert]. The optional
 * target date accepts an ISO `yyyy-MM-dd`; blank or unparseable means "no deadline".
 */
class EditGoalViewModel(
    private val goalRepository: GoalRepository,
    private val goalId: String?,
) : BaseViewModel<Unit, Nothing, Nothing>(Unit) {

    /** True when editing an existing goal, false when adding a new one. */
    val isEditMode: Boolean = goalId != null

    /** The goal name as typed. */
    var nameText by mutableStateOf("")
        private set

    /** The target amount as typed (parsed on save; a positive magnitude). */
    var targetText by mutableStateOf("")
        private set

    /** The optional target date as `yyyy-MM-dd` (blank = no deadline). */
    var targetDateText by mutableStateOf("")
        private set

    private var existing: Goal? = null

    /** Update the name field. */
    fun onNameChange(value: String) {
        nameText = value
    }

    /** Update the target-amount field. */
    fun onTargetChange(value: String) {
        targetText = value
    }

    /** Update the optional target-date field. */
    fun onTargetDateChange(value: String) {
        targetDateText = value
    }

    /** Write side — its `state` is the SubmitState the Save button + screen surface. */
    val saveSubmit: SubmitHandler<Goal> = viewModelScope.submitHandler()

    init {
        if (goalId != null) {
            viewModelScope.launch {
                val settled = goalRepository.goalDetail(goalId, viewModelScope).state
                    .firstOrNull { it !is ScreenState.Loading }
                (settled as? ScreenState.Content<Goal>)?.data?.let { g ->
                    existing = g
                    nameText = g.name
                    targetText = formatAmountInput(g.targetAmount)
                    targetDateText = g.targetDateMs?.let { formatIsoDate(it) }.orEmpty()
                }
            }
        }
    }

    /** The form is submittable: a non-blank name and a target that parses to a positive number. */
    val canSave: Boolean get() = nameText.isNotBlank() && parseTarget() != null

    /** Validate and persist the goal. */
    fun save() {
        val target = parseTarget() ?: return
        val name = nameText.trim().ifBlank { return }
        saveSubmit.submit {
            val now = Clock.System.now().toEpochMilliseconds()
            val current = existing
            val goal = Goal(
                id = current?.id ?: Uuid.random().toString(),
                name = name,
                targetAmount = target,
                targetDateMs = parseTargetDate(),
                createdAtMs = current?.createdAtMs ?: now,
                updatedAtMs = now,
            )
            goalRepository.upsert(goal)
            goal
        }
    }

    /** Dismiss any terminal mutation state (Submitted / Failed) → resets to Idle. */
    fun dismissSaveResult() {
        saveSubmit.reset()
    }

    override fun handleAction(action: Nothing) = Unit

    private fun parseTarget(): Double? =
        targetText.trim().replace(",", "").toDoubleOrNull()?.takeIf { it > 0.0 }

    private fun parseTargetDate(): Long? {
        val raw = targetDateText.trim()
        if (raw.isBlank()) return null
        return runCatching {
            LocalDate.parse(raw).atStartOfDayIn(TimeZone.currentSystemDefault()).toEpochMilliseconds()
        }.getOrNull()
    }

    private companion object {
        /** Render an amount for the editable field: no decimals when round, two otherwise. */
        fun formatAmountInput(value: Double): String {
            val whole = value.toLong()
            return if (value == whole.toDouble()) {
                whole.toString()
            } else {
                val cents = kotlin.math.round(kotlin.math.abs(value - whole) * 100).toLong()
                "$whole.${cents.toString().padStart(2, '0')}"
            }
        }

        /** Render an epoch-millis instant as an ISO `yyyy-MM-dd` for the date field. */
        fun formatIsoDate(epochMs: Long): String {
            val d = Instant.fromEpochMilliseconds(epochMs).toLocalDateTime(TimeZone.currentSystemDefault()).date
            val mm = d.month.ordinal.plus(1).toString().padStart(2, '0')
            val dd = d.day.toString().padStart(2, '0')
            return "${d.year}-$mm-$dd"
        }
    }
}
