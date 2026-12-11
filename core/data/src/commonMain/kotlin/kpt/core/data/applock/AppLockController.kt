/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.data.applock

import kpt.core.base.security.BiometricUnlockResult
import kpt.core.base.security.SecureVault
import kpt.core.base.security.SecurityPolicy
import kpt.core.base.security.UnlockResult
import kpt.core.base.security.VaultState
import kpt.core.datastore.applock.AppLockStore
import kpt.core.model.applock.AppLockSettings
import kpt.core.model.applock.AutoLockTimer
import kpt.core.model.applock.BiometricMethod

/** The outcome of a passcode entered on the lock screen or in Change passcode. */
sealed interface PasscodeCheck {
    /** It matched; the wrong-attempt count is back to 0. */
    data object Correct : PasscodeCheck

    /**
     * It did not match.
     *
     * @property attemptsLeft wrong passcodes still allowed before sign-out / reset
     */
    data class Wrong(val attemptsLeft: Int) : PasscodeCheck

    /** The last allowed attempt was wrong (or a lockout was already running): sign out / reset. */
    data object LockedOut : PasscodeCheck
}

/** The outcome of a biometric unlock attempt. */
sealed interface BiometricOutcome {
    /** Opened the vault. */
    data object Success : BiometricOutcome

    /** A rejected biometric — the pad takes over (counts as a failed path, not a passcode attempt). */
    data object Rejected : BiometricOutcome

    /** The enrolled biometrics changed: the credential is needed, then biometric is re-offered. */
    data object EnrollmentChanged : BiometricOutcome

    /** Dismissed — not an attempt. */
    data object Cancelled : BiometricOutcome

    /** Biometric unlock is off or unavailable. */
    data object Unavailable : BiometricOutcome
}

/**
 * The app lock's single seam over the TEMPLATE-MANAGED [SecureVault] (feature appLock, business_logic `crud`).
 *
 * The passcode, its wrapped data key and the persisted wrong-attempt ledger live in the vault (core-base/security);
 * this adapter translates the vault's results into the UI's vocabulary and holds only the two non-secret prefs
 * ([AppLockStore]: auto-lock timer + passcode length). It signs out / resets at
 * [SecurityPolicy.lockAfterFailedAttempts] so the vault's data-wipe threshold is never reached from the lock screen.
 *
 * `feature/applock` depends on THIS (a `core/` seam), never on `core-base/security` directly.
 */
class AppLockController(
    private val vault: SecureVault,
    private val store: AppLockStore,
    private val policy: SecurityPolicy,
    /** The platform's biometric method, for the unlock label and icon (resolved by core/platform). */
    val method: BiometricMethod,
    private val biometricAvailable: () -> Boolean,
    private val enrollmentChanged: () -> Boolean,
    private val rememberEnrollment: () -> Unit,
) {

    /** A snapshot of the current settings from the vault state + the prefs store. */
    fun settings(): AppLockSettings {
        val state = vault.state.value
        return AppLockSettings(
            hasPasscode = state !is VaultState.NoCredential,
            biometricEnabled = when (state) {
                is VaultState.Locked -> state.biometricEnabled
                is VaultState.Unlocked -> state.biometricEnabled
                VaultState.NoCredential -> false
            },
            autoLock = store.autoLock.value,
            failedAttempts = (state as? VaultState.Locked)?.failedAttempts ?: 0,
            passcodeLength = store.passcodeLength.value,
        )
    }

    /** Whether a biometric is enrolled on the device. */
    fun isBiometricAvailable(): Boolean = biometricAvailable()

    /** Whether the device's enrolled biometrics changed since the last successful biometric unlock. */
    fun hasEnrollmentChanged(): Boolean = enrollmentChanged()

    /** Stores [digits] as the new passcode (SecureVault wraps the data key; the digits are never stored). */
    suspend fun setPasscode(digits: String) {
        vault.setCredential(digits)
        store.setPasscodeLength(digits.length)
    }

    /** Checks [digits] and counts a wrong one toward the sign-out limit. */
    suspend fun check(digits: String): PasscodeCheck = when (val result = vault.unlock(digits)) {
        UnlockResult.Unlocked -> PasscodeCheck.Correct
        UnlockResult.Wiped, is UnlockResult.LockedOut, UnlockResult.NotSetUp -> PasscodeCheck.LockedOut
        is UnlockResult.WrongCredential -> {
            val failedCount = policy.wipeAfterFailedAttempts - result.attemptsBeforeWipe
            if (failedCount >= policy.lockAfterFailedAttempts) {
                PasscodeCheck.LockedOut
            } else {
                PasscodeCheck.Wrong(attemptsLeft = policy.lockAfterFailedAttempts - failedCount)
            }
        }
    }

    /** Opens the vault with biometric. [EnrollmentChanged][BiometricOutcome.EnrollmentChanged] when it was reset. */
    suspend fun unlockBiometric(reason: String): BiometricOutcome = when (vault.unlockWithBiometric(reason)) {
        BiometricUnlockResult.Unlocked -> {
            rememberEnrollment()
            BiometricOutcome.Success
        }
        BiometricUnlockResult.Invalidated -> BiometricOutcome.EnrollmentChanged
        BiometricUnlockResult.Cancelled -> BiometricOutcome.Cancelled
        BiometricUnlockResult.NotEnabled -> BiometricOutcome.Unavailable
        is BiometricUnlockResult.Failed -> BiometricOutcome.Rejected
    }

    /** Turns biometric unlock on after sealing the data key; returns whether it succeeded. */
    suspend fun enableBiometric(reason: String): Boolean {
        val sealed = vault.enableBiometric(reason) is kpt.core.base.security.BiometricSealResult.Sealed
        if (sealed) rememberEnrollment()
        return sealed
    }

    /** Turns biometric unlock off. */
    suspend fun disableBiometric() = vault.disableBiometric()

    /** Saves [timer] unless it is looser than the institution's [maxAllowed]. */
    fun setAutoLock(timer: AutoLockTimer, maxAllowed: AutoLockTimer) {
        if (timer <= maxAllowed) store.setAutoLock(timer)
    }

    /** Forgotten passcode / local reset: destroys the vault so setup starts over. */
    suspend fun reset() = vault.reset()
}
