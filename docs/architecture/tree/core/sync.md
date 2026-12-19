# `core/sync`

> **Layer:** core — fork-owned; a codegen target
> **Corpus surface:** `CORE_SYNC.md`
> **Measured:** 1 Kotlin files, 0 test files

## Principal types

`DataSyncWorker`

<!-- scaffold:end -->
## Contract

**No codegen contract.** Nothing in this module is declared by annotation, so
there is no aggregate to generate and no propagation target. The emission idiom
lives in the corpus surface `CORE_SYNC.md`, which is the authoritative instruction for
generators writing here.

## Instruction surface

`CORE_SYNC.md` in `training-layer/instructions/stream-first/latest/` is the generator-facing
instruction for this module. This guide is the architecture SoT; that surface is how
it reaches codegen. They are kept in step by `/kmp-project-template-retrain`
(STEP CONTRACT-SCAN).

<!-- api-docs:begin module=core/sync sha=1e5ba13e85028056a24efa61b0d427c95cdf8e9e -->
## API reference

_Generated from `core/sync` at tree `1e5ba13e8502` by `scripts/docs/api-docs-gen.sh`._
_Do not hand-edit inside this block — re-run the generator. Authored prose belongs outside it._

### `core/sync/src/commonMain/kotlin/kpt/core/sync/infra/DataSyncWorker.kt`

```kotlin
public class DataSyncWorker(
```
Single data-sync worker. Implements `Synchronizer` so its two `Syncable` collaborators (`CurrencyRepository`, `MacroIndicatorsRepository`) can read + write `ChangeListVersions` through `this` without an extra abstraction.

---

_1 type(s), 0 function(s)/property(ies); 1 carry KDoc at source; 0 authored example(s); 0 live call site(s)._
<!-- api-docs:end -->
