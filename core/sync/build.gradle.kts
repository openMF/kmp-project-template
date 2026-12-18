/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
plugins {
    alias(libs.plugins.kmp.library.convention)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // worker-kmp core — DataSyncWorker extends CoroutineWorker. MUST be `api`: cmp-shared's
            // `@WorkerKmpWorkers` KSP resolves the supertype + the worker's public constructor param types.
            api(libs.worker.kmp)

            // DataSyncWorker's public constructor exposes core/data repositories + (via core.data's
            // api(coreBase.data)) the Synchronizer contract — `api` so the KSP codegen in cmp-shared
            // resolves those param types, exactly as the old top-level :sync module did.
            api(projects.core.data)

            // SyncStatePersister + ChangeListVersions — DataSyncWorker's persister param + sync bookkeeping.
            api(projects.coreBase.datastore)

            // DataSyncWorkerClass — SyncDemoModule registers the demo worker's class-name with the
            // demo-agnostic core-base/sync scheduler. This module IS the fork seam: a fork swaps the
            // registered name for its own data-sync worker.
            implementation(projects.coreBase.sync)

            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.datetime)
        }

        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}
