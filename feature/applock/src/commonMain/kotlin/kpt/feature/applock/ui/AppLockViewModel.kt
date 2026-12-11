/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.applock.ui

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kpt.core.base.ui.viewmodel.BaseViewModel
import kpt.core.data.applock.AppLockController
import kpt.core.data.applock.AppLockGate
import kpt.core.data.applock.BiometricOutcome
import kpt.core.data.applock.PasscodeCheck
import kpt.core.model.applock.AppLockPolicy

/**
 * An optional account identity for the lock screen. A fork with sign-in provides one so the lock greets the user;
 * the template demo has none (no login), so the account chrome is hidden (no-account fallback).
 */
fun interface AppLockAccount {
    /** The signed-in identity, or `null` while none is known. */
    fun identity(): Flow<Officer?>
}

/**
 * The app lock (feature appLock, flow.yaml#transitions): set a passcode, unlock, and Settings › Security.
 *
 * Device-only and offline: everything goes through [AppLockController] (the seam over the template-managed
 * core-base/security `SecureVault`); the digits typed live in this class only, never in the state.
 */
class AppLockViewModel(
    mode: LockMode,
    private val controller: AppLockController,
    private val gate: AppLockGate,
    account: AppLockAccount? = null,
) : BaseViewModel<AppLockState, AppLockEvent, AppLockAction>(
    initialState(mode, controller),
) {
    private var digits = ""
    private var firstEntry = ""

    init {
        account?.let { provider ->
            viewModelScope.launch {
                provider.identity().collect { officer ->
                    mutableStateFlow.value = state.copy(officer = officer ?: Officer())
                }
            }
        }
    }

    override fun handleAction(action: AppLockAction) {
        when (action) {
            is AppLockAction.Key -> key(action.digit)
            AppLockAction.Backspace -> setDigits(digits.dropLast(1))
            is AppLockAction.UnlockBiometric -> unlockWithBiometric(action.reason)
            AppLockAction.UsePasscode -> mutableStateFlow.value = state.copy(step = LockStep.Passcode)
            AppLockAction.Forgot, AppLockAction.SwitchAccount -> signOut()
            is AppLockAction.TurnOnBiometric -> turnOnBiometric(action.reason)
            AppLockAction.NotNow -> gate.setupDone()
            is AppLockAction.SetAutoLock -> {
                controller.setAutoLock(action.timer, maxAllowed = state.maxAutoLock)
                mutableStateFlow.value = state.copy(autoLock = controller.settings().autoLock)
            }
            is AppLockAction.SetBiometric -> setBiometric(action.on, action.reason)
            AppLockAction.ChangePasscode -> startPad(LockStep.Current)
            AppLockAction.Back -> back()
            is AppLockAction.SetLength -> setLength(action.length)
        }
    }

    // ─────────────────────────────────────────────── the pad ───────────────────────────────────────────────

    private fun key(digit: Int) {
        if (!state.showsPad || state.signingOut || digits.length >= state.length) return
        // s_retry: the mismatch line stays until the first digit of the new attempt.
        if (state.message == PadMessage.Mismatch) mutableStateFlow.value = state.copy(message = null)
        setDigits(digits + digit)
        if (digits.length == state.length) complete(digits)
    }

    /** A new passcode's length is the user's choice — only on Create, before its first digit. */
    private fun setLength(length: Int) {
        if (state.step != LockStep.Create || digits.isNotEmpty() || length !in AppLockPolicy.PASSCODE_LENGTHS) return
        mutableStateFlow.value = state.copy(length = length, message = null)
    }

    private fun setDigits(value: String) {
        digits = value
        mutableStateFlow.value = state.copy(entered = value.length)
    }

    private fun complete(entry: String) {
        when (state.step) {
            LockStep.Create -> {
                firstEntry = entry
                startPad(LockStep.Confirm)
            }
            LockStep.Confirm -> confirm(entry)
            LockStep.Passcode -> check(entry, onCorrect = ::unlocked)
            LockStep.Current -> check(entry, onCorrect = { startPad(LockStep.Create) })
            else -> Unit
        }
    }

    private fun confirm(entry: String) {
        if (entry != firstEntry) {
            firstEntry = ""
            startPad(LockStep.Create, message = PadMessage.Mismatch, shake = true)
            return
        }
        firstEntry = ""
        viewModelScope.launch {
            controller.setPasscode(entry)
            when {
                state.mode == LockMode.Security -> startPad(LockStep.Security)
                controller.isBiometricAvailable() ->
                    mutableStateFlow.value = state.copy(step = LockStep.BiometricOffer, entered = 0)
                else -> gate.setupDone()
            }
        }
    }

    private fun check(entry: String, onCorrect: () -> Unit) {
        viewModelScope.launch {
            when (val result = controller.check(entry)) {
                PasscodeCheck.Correct -> {
                    setDigits("")
                    mutableStateFlow.value = state.copy(message = null)
                    onCorrect()
                }
                is PasscodeCheck.Wrong ->
                    startPad(state.step, message = PadMessage.Wrong(result.attemptsLeft), shake = true)
                PasscodeCheck.LockedOut -> signOut()
            }
        }
    }

    private fun startPad(step: LockStep, message: PadMessage? = null, shake: Boolean = false) {
        digits = ""
        mutableStateFlow.value = state.copy(
            step = step,
            entered = 0,
            message = message,
            shake = if (shake) state.shake + 1 else state.shake,
        )
    }

    // ───────────────────────────────────────────── biometric ─────────────────────────────────────────────

    private fun unlockWithBiometric(reason: String) = viewModelScope.launch {
        when (controller.unlockBiometric(reason)) {
            BiometricOutcome.Success -> unlocked()
            // u_bio_fail: a refused biometric is an attempt, and the pad takes over.
            BiometricOutcome.Rejected -> mutableStateFlow.value = state.copy(step = LockStep.Passcode)
            // The enrollment changed: the passcode first, then biometric is re-offered on the next unlock.
            BiometricOutcome.EnrollmentChanged ->
                mutableStateFlow.value = state.copy(step = LockStep.Passcode, biometricChanged = true)
            // u_bio_cancel: dismissed or unavailable is not an attempt.
            BiometricOutcome.Cancelled, BiometricOutcome.Unavailable -> Unit
        }
    }

    private fun turnOnBiometric(reason: String) = viewModelScope.launch {
        if (controller.enableBiometric(reason)) gate.setupDone()
    }

    private fun setBiometric(on: Boolean, reason: String) {
        viewModelScope.launch {
            if (!on) {
                controller.disableBiometric()
                mutableStateFlow.value = state.copy(biometricEnabled = false)
            } else if (controller.enableBiometric(reason)) {
                mutableStateFlow.value = state.copy(biometricEnabled = true, biometricChanged = false)
            }
        }
    }

    // ──────────────────────────────────────────── leaving ────────────────────────────────────────────

    private fun unlocked() = gate.unlocked()

    private fun signOut() {
        if (state.signingOut) return
        mutableStateFlow.value = state.copy(signingOut = true, entered = 0)
        digits = ""
        // No account (template): crypto-shred the vault and start a new passcode. A fork with an account overrides
        // the gate to sign out to its sign-in instead, keeping encrypted offline data and pending drafts.
        viewModelScope.launch {
            controller.reset()
            gate.restartSetup()
        }
    }

    private fun back() {
        when {
            state.mode != LockMode.Security -> Unit
            state.step == LockStep.Security -> sendEvent(AppLockEvent.Close)
            // sec_change_back: nothing changes until the new passcode is confirmed.
            else -> {
                firstEntry = ""
                startPad(LockStep.Security)
            }
        }
    }

    private companion object {
        fun initialState(mode: LockMode, controller: AppLockController): AppLockState {
            val settings = controller.settings()
            val available = controller.isBiometricAvailable()
            val biometricOn = settings.biometricEnabled && available
            val changed = biometricOn && mode == LockMode.Unlock && controller.hasEnrollmentChanged()
            val step = when (mode) {
                LockMode.Setup -> LockStep.Create
                LockMode.Security -> LockStep.Security
                LockMode.Unlock -> if (biometricOn && !changed) LockStep.Locked else LockStep.Passcode
            }
            return AppLockState(
                mode = mode,
                step = step,
                method = controller.method,
                biometricAvailable = available,
                biometricEnabled = settings.biometricEnabled,
                biometricChanged = changed,
                autoLock = settings.autoLock,
                length = settings.passcodeLength,
                message = settings.failedAttempts.takeIf { it > 0 && mode == LockMode.Unlock }
                    ?.let { PadMessage.Wrong(AppLockPolicy.MAX_ATTEMPTS - it) },
            )
        }
    }
}
