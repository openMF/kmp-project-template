# `core-base/crypto`

> **Layer:** core-base — framework-shared; generators CONSUME, never write
> **Corpus surface:** `CORE_BASE_CRYPTO.md`
> **Measured:** 39 Kotlin files, 8 test files

## Principal types

`CommandResult`, `CommandRunner`, `DecryptFailure`, `DesktopSecretStore`, `FieldDecryptException`, `FieldEncryptor`, `KotlinSha256`, `LinuxSecretToolStore`, `MacosKeychainStore`, `ProcessCommandRunner`, `SecureKeyProvider`, `SecureRandom`, `WebSecureCrypto`

<!-- scaffold:end -->

## Notes

_Authored prose below this marker is preserved by the scaffolder._

<!-- api-docs:begin module=core-base/crypto sha=2b0cf29ece59a177c5147ce072a33ab18778c963 -->
## API reference

_Generated from `core-base/crypto` at tree `2b0cf29ece59` by `scripts/docs/api-docs-gen.sh`._
_Do not hand-edit inside this block — re-run the generator. Authored prose belongs outside it._

This module is **framework-shared and read-only to generators** (D9). Everything below is
something a feature CALLS; re-declaring one of these in `core/**` is the duplicate-the-
framework defect. A change here is a TEMPLATE change and flows upstream as a draft PR
(RULE-TEMPLATE-MODULE-FIX-UPSTREAM-001), never a local fix.

### `core-base/crypto/src/commonMain/kotlin/kpt/core/base/crypto/FieldCrypto.kt`

```kotlin
val EMPTY_AAD: ByteArray = ByteArray(0)
```
The empty AAD — the default when a caller binds no context to the ciphertext.

<details><summary>Used in the template — <code>core-base/crypto/src/androidMain/kotlin/kpt/core/base/crypto/FieldEncryptor.kt:61</code></summary>

```kotlin
        if (data.size <= GCM_IV_LENGTH) throw FieldDecryptException(DecryptFailure.BAD_FORMAT)
        val key = keyProvider.existingKey() ?: throw FieldDecryptException(DecryptFailure.KEY_MISSING)
        return gcmDecrypt(key, data, ivOffset = 0, aad = EMPTY_AAD).decodeToString()
    }

    /** One GCM decrypt from [ivOffset]; a tag mismatch (tamper or wrong AAD) is the only thrown reason. */
    private fun gcmDecrypt(key: Key, data: ByteArray, ivOffset: Int, aad: ByteArray): ByteArray =
```

</details>

```kotlin
enum class DecryptFailure
```
Why a `FieldEncryptor.decrypt` failed — surfaced to the store layer instead of an empty value.

<details><summary>Used in the template — <code>core-base/crypto/src/androidMain/kotlin/kpt/core/base/crypto/FieldEncryptor.kt:50</code></summary>

```kotlin
    actual fun decrypt(data: ByteArray, aad: ByteArray): ByteArray {
        if (data.isEmpty() || data[0] != ENVELOPE_V2 || data.size <= 1 + GCM_IV_LENGTH) {
            throw FieldDecryptException(DecryptFailure.BAD_FORMAT)
        }
        val key = keyProvider.existingKey() ?: throw FieldDecryptException(DecryptFailure.KEY_MISSING)
        return gcmDecrypt(key, data, ivOffset = 1, aad = aad)
    }
```

</details>

```kotlin
class FieldDecryptException(
```
A decrypt failed for a KNOWN reason.

<details><summary>Used in the template — <code>core-base/crypto/src/androidMain/kotlin/kpt/core/base/crypto/FieldEncryptor.kt:50</code></summary>

```kotlin
    actual fun decrypt(data: ByteArray, aad: ByteArray): ByteArray {
        if (data.isEmpty() || data[0] != ENVELOPE_V2 || data.size <= 1 + GCM_IV_LENGTH) {
            throw FieldDecryptException(DecryptFailure.BAD_FORMAT)
        }
        val key = keyProvider.existingKey() ?: throw FieldDecryptException(DecryptFailure.KEY_MISSING)
        return gcmDecrypt(key, data, ivOffset = 1, aad = aad)
    }
```

</details>

### `core-base/crypto/src/commonMain/kotlin/kpt/core/base/crypto/FieldEncryptor.kt`

```kotlin
expect class FieldEncryptor
```
Encrypts individual fields BEFORE they are stored in Settings (the Room DB is encrypted whole by SQLCipher — KMPPT-107), with the key held by `SecureKeyProvider`.

<details><summary>Used in the template — <code>core/database/src/commonMain/kotlin/kpt/core/database/currency/converter/ChargeTypeConverters.kt:38</code></summary>

```kotlin
    companion object {
        @kotlin.concurrent.Volatile
        private var encryptor: FieldEncryptor? = null

        /**
         * Install a [FieldEncryptor] for all converter instances.
         * Call once during app initialization, before any database access.
```

</details>

### `core-base/crypto/src/commonMain/kotlin/kpt/core/base/crypto/Pbkdf2.kt`

```kotlin
expect fun pbkdf2HmacSha256(password: ByteArray, salt: ByteArray, iterations: Int, keyLengthBytes: Int): ByteArray
```
PBKDF2-HMAC-SHA256 (RFC 8018), for deriving a slow, salted hash from a short secret such as a passcode. Platform-native where the OS has it (JVM `Mac`, Apple CommonCrypto); pure Kotlin on web.

```kotlin
expect val pbkdf2DefaultIterations: Int
```
Iterations a NEW hash uses on this platform: OWASP's 600,000 for PBKDF2-HMAC-SHA256 where the implementation is native, fewer on web where it runs in pure Kotlin.

### `core-base/crypto/src/commonMain/kotlin/kpt/core/base/crypto/SecureKeyProvider.kt`

```kotlin
expect class SecureKeyProvider
```
Owns the field-encryption key in the platform's key store. The key never leaves this class. There is deliberately no accessor for the key's bytes.

<details><summary>Used in the template — <code>core/database/src/desktopTest/kotlin/kpt/core/database/currency/ChargeTypeConvertersEncryptionTest.kt:39</code></summary>

```kotlin
    fun restoreAWorkingEncryptor() {
        // The encryptor is installed process-wide; leave a working one for every other test.
        ChargeTypeConverters.install(FieldEncryptor(SecureKeyProvider(createTempDirectory("kpt-converter").toFile())))
        dir.deleteRecursively()
    }

    @Test
```

</details>

### `core-base/crypto/src/commonMain/kotlin/kpt/core/base/crypto/SecureRandom.kt`

```kotlin
expect class SecureRandom
```
Platform-specific cryptographically secure random number generator.

<details><summary>Used in the template — <code>core-base/crypto/src/androidMain/kotlin/kpt/core/base/crypto/SecureRandom.kt:13</code></summary>

```kotlin

/** Android — AES/GCM via `javax.crypto`, keyed from the AndroidKeyStore. */
actual class SecureRandom {
    private val random = java.security.SecureRandom()

    /** `nextBytes` on this target. Android — AES/GCM via `javax.crypto`, keyed from the AndroidKeyStore. */
    actual fun nextBytes(size: Int): ByteArray {
```

</details>

---

_5 type(s), 3 function(s)/property(ies); 8 carry KDoc at source; 0 authored example(s); 6 live call site(s)._
<!-- api-docs:end -->
