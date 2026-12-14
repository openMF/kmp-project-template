# `core-base/firebase`

> **Layer:** core-base — framework-shared; generators CONSUME, never write
> **Corpus surface:** `CORE_BASE_FIREBASE.md`

## Purpose

Production Firebase integration for the toolkit (`firebaseModule`). Binds the published
`cmp-firebase` engine's real Firebase-backed `AnalyticsHelper` + `PerformanceTracker`, plus the
Firebase `CrashReporter`. Collection starts OFF on every platform and only the user's stored
consent turns it on (GDPR). The project layer (`core/firebase`) supplies the NoOp default + the
app-owned event catalog; last-binding-wins lets a fork swap providers.

## Contract

`firebaseModule` (Koin `Module`) binds:

- **`AnalyticsHelper`** — real Firebase analytics (GitLive where supported, Measurement-Protocol /
  NoOp fallback elsewhere), `collectionEnabledByDefault = false`.
- **`PerformanceTracker`**.
- **`CrashReporter`** — the kmptoolkit type
  `io.github.mobilebytelabs.kmptoolkit.firebase.crashlytics.CrashReporter` (`FirebaseKit.crashReporter`),
  **bound under the qualifier `named(FIREBASE_CRASH_REPORTER)`**.

  > **Why qualified (do not remove):** the app's own crash seam
  > `kpt.core.base.observability.CrashReporter` is a DIFFERENT type with the SAME simple name. Koin's
  > instance key on **Kotlin/Wasm** collapses to the simple name (`"CrashReporter"`), so an UNqualified
  > `single<CrashReporter>` of the kmptoolkit type shadows the app seam: every `kpt.CrashReporter`
  > injection (e.g. the eager `createdAtStart` `CloudTodoSyncOrchestrator`) then resolves to a
  > `LoggingCrashReporter` → `ClassCastException` at Koin `createEagerInstances()` → the web app renders
  > **blank** (diagnosed 2026-12-14; js + wasmJs). The qualifier keeps the two keys distinct on every
  > platform. On JVM/Android/iOS the full qualified type name already disambiguated, so this only
  > manifested on web.

- **Sole consumer of the qualified Firebase `CrashReporter`:** `cmp-navigation`
  `PrivacyConsentApplier` (applies stored crash-reporting consent via `setCollectionEnabled`). It
  resolves it with `get(named(FIREBASE_CRASH_REPORTER))`.

Framework-shared and **READ-ONLY to generators** (D9) — re-declaring any of this in `core/**` is the
duplicate-the-framework defect. A change here is a TEMPLATE change and flows upstream as a draft PR
(RULE-TEMPLATE-MODULE-FIX-UPSTREAM-001), never a local fix.
