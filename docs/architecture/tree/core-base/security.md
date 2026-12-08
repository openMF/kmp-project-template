# `core-base/security`

> **Layer:** core-base — framework-shared; generators CONSUME, never write
> **Corpus surface:** `CORE_BASE_SECURITY.md`
> **Measured:** 43 Kotlin files, 7 test files

## Principal types

`BiometricAuthenticator`, `BiometricResult`, `CertificatePinConfig`, `DeepLinkValidator`, `FailedAttemptTracker`, `FailureAction`, `SecureAuthManager`, `SecureNavHandler`, `SecureWiper`, `SecurityConfig`, `SecurityPolicy`, `SecurityState`, `SensitiveString`, `SessionManager`  …and 1 more

<!-- scaffold:end -->

## Notes

_Authored prose below this marker is preserved by the scaffolder._

### Deep links are denied by default (KMPPT-105)

Inbound links reach the app through cmp-deep-link's `DeepLinkHandler`; `RootNavScreen` passes each one
through `SecureNavHandler` **before** `ForkDeepLinkRegistry.route` sees it, and drops what it refuses.
The app shell binds `DeepLinkValidator(AppSecurityConfig.DEEP_LINK_SCHEMES, AppSecurityConfig.DEEP_LINK_HOSTS)`
over this module's deny-all default, from `app-profile/app.yaml#security.deep_links`:

```yaml
security:
  deep_links:
    schemes: [myapp, https]          # myapp://… and verified App Links / Universal Links
    hosts: [example.com, "*.example.com"]   # https only; *.x = subdomains, not x itself
```

Both lists empty (the template) = no deep link is routed. The parse is strict and refuses anything it
would have to guess about: user info (`https://trusted@evil/`), percent-encoded or IP or non-DNS hosts,
whitespace, control characters, backslashes, a non-numeric port, links over 2048 characters. A refusal
is logged with its reason only, never the link, which can carry tokens. `syncForkConfig` fails on a
malformed scheme or host, and on hosts declared without `https`.

### `SensitiveString` never hands out a `String`

Read a secret inside `read { chars -> }` or take `toUtf8Bytes()` (a copy the caller wipes); compare
with `matches()`, which takes the same time wherever the values differ. `close()` zeroes the buffer and
every read after it throws. `fromChars()` copies a password field's buffer and zeroes the original.
`value()` is deprecated: it returns a `String`, which cannot be wiped.

<!-- api-docs:begin module=core-base/security sha=51596809c98ceb9562cbea2f5230836dd6ba9c7c -->
## API reference

_Generated from `core-base/security` at tree `51596809c98c` by `scripts/docs/api-docs-gen.sh`._
_Do not hand-edit inside this block — re-run the generator. Authored prose belongs outside it._

This module is **framework-shared and read-only to generators** (D9). Everything below is
something a feature CALLS; re-declaring one of these in `core/**` is the duplicate-the-
framework defect. A change here is a TEMPLATE change and flows upstream as a draft PR
(RULE-TEMPLATE-MODULE-FIX-UPSTREAM-001), never a local fix.

### `core-base/security/src/commonMain/kotlin/kpt/core/base/security/BiometricAuthenticator.kt`

```kotlin
expect class BiometricAuthenticator()
```
Platform-agnostic biometric authentication interface.

<details><summary>Used in the template — <code>core-base/security/src/androidMain/kotlin/kpt/core/base/security/BiometricAuthenticator.kt:19</code></summary>

```kotlin
 * contract — consumer apps wire it with their Activity in the app module.
 */
actual class BiometricAuthenticator actual constructor() {

    /** `isAvailable` on Android. */
    actual fun isAvailable(): Boolean {
        // Requires PackageManager.FEATURE_FINGERPRINT or BiometricManager check.
```

</details>

```kotlin
sealed class BiometricResult
```
The outcome of one biometric prompt.

<details><summary>Used in the template — <code>core-base/security/src/androidMain/kotlin/kpt/core/base/security/BiometricAuthenticator.kt:34</code></summary>

```kotlin
     * log line.
     */
    actual suspend fun authenticate(reason: String): BiometricResult {
        // Consumer apps override with BiometricPrompt integration.
        return BiometricResult.Unavailable
    }
}
```

</details>

### `core-base/security/src/commonMain/kotlin/kpt/core/base/security/BuildInfo.kt`

```kotlin
expect fun isReleaseBuild(): Boolean
```
Platform-specific build type detection. Each platform provides its own heuristic to determine whether the app is running in a release configuration. Used by `SecurityConfig` to auto-configure security policies without consumer input.

### `core-base/security/src/commonMain/kotlin/kpt/core/base/security/CertificatePinConfig.kt`

```kotlin
data class CertificatePinConfig(
```
Configuration for TLS certificate pinning per hostname. Consumer apps must configure pins for their API domains.

<details><summary>Used in the template — <code>core-base/network/src/androidMain/kotlin/kpt/core/base/network/KtorHttpClient.android.kt:46</code></summary>

```kotlin
 */
fun httpClient(
    pinConfig: CertificatePinConfig,
    config: HttpClientConfig<*>.() -> Unit,
) = HttpClient(OkHttp) {
    if (pinConfig.pins.isNotEmpty()) {
        engine {
```

</details>

### `core-base/security/src/commonMain/kotlin/kpt/core/base/security/DeepLinkValidator.kt`

```kotlin
class DeepLinkValidator(
```
Decides whether an inbound deep link may be routed. **Deny by default**: a link is accepted only when its scheme is in `allowedSchemes` and, for `http`/`https` links (App Links, Universal Links), its host is in `allowedHosts`.

<details><summary>Used in the template — <code>core-base/security/src/commonMain/kotlin/kpt/core/base/security/SecureNavHandler.kt:21</code></summary>

```kotlin
 */
class SecureNavHandler(
    private val validator: DeepLinkValidator,
) {
    /** Returns true if the deep link URI passes validation. */
    fun isDeepLinkSafe(uri: String): Boolean = validator.isValid(uri)
```

</details>

### `core-base/security/src/commonMain/kotlin/kpt/core/base/security/FailedAttemptTracker.kt`

```kotlin
class FailedAttemptTracker(
```
Tracks failed authentication attempts and triggers lockout or data wipe when configured thresholds are exceeded.

<details><summary>Used in the template — <code>core-base/security/src/commonMain/kotlin/kpt/core/base/security/SecureAuthManager.kt:30</code></summary>

```kotlin
 */
class SecureAuthManager(
    private val failedAttemptTracker: FailedAttemptTracker,
    private val sessionManager: SessionManager,
    private val biometricAuthenticator: BiometricAuthenticator,
) {
    /**
```

</details>

```kotlin
enum class FailureAction
```
What the tracker did in response to a failed attempt — the caller's cue for what to show next. Escalates in order: the attempt was counted, the account locked, or the local data was wiped after the final permitted attempt.

<details><summary>Used in the template — <code>core-base/security/src/commonMain/kotlin/kpt/core/base/security/SecureAuthManager.kt:48</code></summary>

```kotlin
     * or [FailureAction.DATA_WIPED].
     */
    fun onAuthFailure(): FailureAction =
        failedAttemptTracker.recordFailure()

    /** True if the user has exceeded the lockout threshold. */
    val isLockedOut: Boolean get() = failedAttemptTracker.isLockedOut
```

</details>

### `core-base/security/src/commonMain/kotlin/kpt/core/base/security/SecureAuthManager.kt`

```kotlin
class SecureAuthManager(
```
Unified authentication manager that coordinates failure tracking, session lifecycle, and biometric authentication.

<details><summary>Example</summary>

```kotlin
val authManager: SecureAuthManager = koinInject()
// on wrong password:
val action = authManager.onAuthFailure()
// on correct password:
authManager.onAuthSuccess()
```

</details>

<details><summary>Used in the template — <code>core-base/security/src/commonMain/kotlin/kpt/core/base/security/di/SecurityModule.kt:45</code></summary>

```kotlin
    single { DeepLinkValidator() }
    single { SecureNavHandler(get()) }
    single { SecureAuthManager(get(), get(), get()) }
}

/**
 * Per-target security bindings supplied by each `actual` — the keystore/keychain backing and the
```

</details>

### `core-base/security/src/commonMain/kotlin/kpt/core/base/security/SecureNavHandler.kt`

```kotlin
class SecureNavHandler(
```
Deep link security handler wrapping `DeepLinkValidator`. Provides a clean API for navigation code to validate incoming deep links before processing them.

<details><summary>Used in the template — <code>core-base/security/src/commonMain/kotlin/kpt/core/base/security/di/SecurityModule.kt:44</code></summary>

```kotlin
    single { SessionManager(get()) }
    single { DeepLinkValidator() }
    single { SecureNavHandler(get()) }
    single { SecureAuthManager(get(), get(), get()) }
}

/**
```

</details>

### `core-base/security/src/commonMain/kotlin/kpt/core/base/security/SecureWiper.kt`

```kotlin
expect class SecureWiper()
```
Securely wipes sensitive data from storage and memory. Used by `FailedAttemptTracker` when the wipe threshold is exceeded and by session management on logout.

<details><summary>Used in the template — <code>core-base/security/src/androidMain/kotlin/kpt/core/base/security/SecureWiper.kt:16</code></summary>

```kotlin

/** Android implementation of `SecureWiper`. */
actual class SecureWiper actual constructor() {

    /** `wipeSecureStorage` on Android. */
    actual fun wipeSecureStorage() {
        Logger.w("SecureWiper") { "Secure storage wipe triggered" }
```

</details>

### `core-base/security/src/commonMain/kotlin/kpt/core/base/security/SecurityConfig.kt`

```kotlin
data class SecurityConfig(
```
Central configuration for all security behavior. Controls debug/release gates and configurable policy thresholds. Created per-platform in each app module and passed to `securityModule` as a function parameter to avoid Koin init-order issues.

<details><summary>Used in the template — <code>core-base/security/src/commonMain/kotlin/kpt/core/base/security/di/SecurityModule.kt:36</code></summary>

```kotlin
    includes(platformSecurityModule)

    single { SecurityConfig() }
    single { SecurityPolicy.default() }
    single { TamperDetector() }
    single { SecureWiper() }
    single { BiometricAuthenticator() }
```

</details>

### `core-base/security/src/commonMain/kotlin/kpt/core/base/security/SecurityGate.kt`

```kotlin
fun SecurityGate(
```
Root security composable that auto-wires all runtime security behavior.

<details><summary>Example</summary>

```kotlin
@Composable
fun App() {
    SecurityGate {
        AppTheme { NavHost(...) }
    }
}
```

</details>

<details><summary>Used in the template — <code>core-base/security/src/commonMain/kotlin/kpt/core/base/security/SecurityState.kt:41</code></summary>

```kotlin
 */
val LocalSecurityState = staticCompositionLocalOf<SecurityState> {
    error("No SecurityState provided - wrap your app with SecurityGate")
}
```

</details>

### `core-base/security/src/commonMain/kotlin/kpt/core/base/security/SecurityPolicy.kt`

```kotlin
data class SecurityPolicy(
```
Configurable security policy. Consumer apps can adjust thresholds based on their risk profile.

<details><summary>Used in the template — <code>core-base/security/src/commonMain/kotlin/kpt/core/base/security/FailedAttemptTracker.kt:23</code></summary>

```kotlin
 */
class FailedAttemptTracker(
    private val policy: SecurityPolicy,
    private val secureWiper: SecureWiper,
    private val onLockout: () -> Unit = {},
) {
    @kotlin.concurrent.Volatile
```

</details>

### `core-base/security/src/commonMain/kotlin/kpt/core/base/security/SecurityState.kt`

```kotlin
class SecurityState
```
Observable security state exposed to the UI layer via `LocalSecurityState`. Updated automatically by `SecurityGate`.

<details><summary>Used in the template — <code>core-base/security/src/commonMain/kotlin/kpt/core/base/security/SecurityGate.kt:63</code></summary>

```kotlin
    val sessionManager = koinInject<SessionManager>()
    val biometric = koinInject<BiometricAuthenticator>()
    val securityState = remember { SecurityState() }

    // Collect session state from SessionManager
    val isSessionActive by sessionManager.isSessionActive.collectAsState()
    securityState.isSessionActive = isSessionActive
```

</details>

```kotlin
val LocalSecurityState = staticCompositionLocalOf<SecurityState>
```
CompositionLocal providing `SecurityState` to the composable tree. Provided by `SecurityGate`. Throws if accessed outside of a SecurityGate.

<details><summary>Used in the template — <code>core-base/security/src/commonMain/kotlin/kpt/core/base/security/SecurityGate.kt:115</code></summary>

```kotlin
        },
    ) {
        CompositionLocalProvider(LocalSecurityState provides securityState) {
            content()
        }
    }
}
```

</details>

### `core-base/security/src/commonMain/kotlin/kpt/core/base/security/SensitiveString.kt`

```kotlin
class SensitiveString(private val chars: CharArray) : AutoCloseable
```
A secret (password, passcode, token) held in a `CharArray` that `close` overwrites with zeros.

<details><summary>Example</summary>

```kotlin
SensitiveString.fromChars(passwordField).use { secret ->
    val bytes = secret.toUtf8Bytes()
    try { vault.unlock(bytes) } finally { bytes.fill(0) }
}
```

</details>

<details><summary>Used in the template — <code>core-base/security/src/commonTest/kotlin/kpt/core/base/security/SensitiveStringTest.kt:25</code></summary>

```kotlin
    @Test
    fun readGivesTheCharactersInScope() {
        SensitiveString.fromString("secret123").use { secret ->
            assertEquals("secret123", secret.read { it.concatToString() })
        }
    }
```

</details>

### `core-base/security/src/commonMain/kotlin/kpt/core/base/security/SessionManager.kt`

```kotlin
class SessionManager(
```
Manages user session lifecycle with inactivity timeout. Call `touch` on every user interaction to reset the inactivity timer. Call `checkTimeout` periodically (e.g., on app foreground) to verify the session hasn't expired.

<details><summary>Used in the template — <code>core-base/security/src/commonMain/kotlin/kpt/core/base/security/SecureAuthManager.kt:31</code></summary>

```kotlin
class SecureAuthManager(
    private val failedAttemptTracker: FailedAttemptTracker,
    private val sessionManager: SessionManager,
    private val biometricAuthenticator: BiometricAuthenticator,
) {
    /**
     * Call after successful authentication. Resets the failure counter
```

</details>

### `core-base/security/src/commonMain/kotlin/kpt/core/base/security/TamperDetector.kt`

```kotlin
expect class TamperDetector()
```
Detects runtime environment tampering such as root/jailbreak, debugger attachment, and signature mismatch. Each platform provides its own detection heuristics via `expect/actual`.

<details><summary>Used in the template — <code>core-base/security/src/androidMain/kotlin/kpt/core/base/security/TamperDetector.kt:17</code></summary>

```kotlin

/** Android implementation of `TamperDetector`. */
actual class TamperDetector actual constructor() {

    /** `isDeviceCompromised` on Android. */
    actual fun isDeviceCompromised(): Boolean {
        return checkRootIndicators()
```

</details>

### `core-base/security/src/commonMain/kotlin/kpt/core/base/security/di/SecurityModule.kt`

```kotlin
val SecurityModule = module
```
Zero-config security Koin module. Auto-detects build type via platform-specific `kpt.core.base.security.isReleaseBuild` and registers all security components with sensible defaults.

<details><summary>Used in the template — <code>core-base/security/src/androidMain/kotlin/kpt/core/base/security/di/SecurityModule.android.kt:20</code></summary>

```kotlin

/** `platformSecurityModule` on Android. */
actual val platformSecurityModule: Module = module {
    single { SecureKeyProvider() }
    single { FieldEncryptor(get()) }
    single { SecureRandom() }
    single { CertificatePinConfig.default() }
```

</details>

```kotlin
expect val platformSecurityModule: Module
```
Per-target security bindings supplied by each `actual` — the keystore/keychain backing and the platform biometric prompt.

---

_15 type(s), 5 function(s)/property(ies); 20 carry KDoc at source; 3 authored example(s); 18 live call site(s)._
<!-- api-docs:end -->
