# `core/database`

> **Layer:** core — fork-owned; a codegen target
> **Corpus surface:** `CORE_DATABASE.md`
> **Measured:** 100 Kotlin files, 15 test files

## Codegen contracts owned here

| annotation | processor | generates |
|---|---|---|
| `@DbEntity` | `database-ksp` | config/AppDatabase |
| `@DbDao` | `database-ksp` | di/GeneratedDaoBindings |
| `@DbConverters` | `database-ksp` | di/GeneratedConverterBindings |

Declared in [`../../CONTRACT.yaml`](../../CONTRACT.yaml); that file is the machine-verified SoT and this table is its human projection.

## Principal types

`AccountDao`, `AccountEntity`, `AlertDao`, `AlertEntity`, `BalanceSnapshotDao`, `BalanceSnapshotEntity`, `BankingTypeConverters`, `BillReminderDao`, `BillReminderEntity`, `BudgetDao`, `BudgetEntity`, `CategorySpendRow`, `ChargeTypeConverters`, `CloudTodoDao`  …and 56 more

<!-- scaffold:end -->

## Notes

_Authored prose below this marker is preserved by the scaffolder._

<!-- api-docs:begin module=core/database sha=22bdc89dc0a3709a15b380dd53c975d74a966269 -->
## API reference

_Generated from `core/database` at tree `22bdc89dc0a3` by `scripts/docs/api-docs-gen.sh`._
_Do not hand-edit inside this block — re-run the generator. Authored prose belongs outside it._

### `core/database/src/commonMain/kotlin/kpt/core/database/alerts/AlertDao.kt`

```kotlin
interface AlertDao
```
Data-access object for the `alerts` table. All reads return reactive `Flow`s; all writes are `suspend` one-shots. Natural sort order is newest-first (`AlertEntity.createdAt` descending).

<details><summary>Used in the template — <code>core/data/src/commonTest/kotlin/kpt/core/data/alerts/FakeAlertDao.kt:29</code></summary>

```kotlin
 * assert the absence of a mechanism production depends on.
 */
internal class FakeAlertDao : AlertDao {

    private val rows = MutableStateFlow<List<AlertEntity>>(emptyList())

    override fun observeAll(): Flow<List<AlertEntity>> =
```

</details>

- `fun observeAll(): Flow<List<AlertEntity>>` — Observe all alerts, ordered newest-first.
- `fun observeById(id: String): Flow<AlertEntity?>` — Observe a single alert by id — the per-item write store's SourceOfTruth reader.
- `suspend fun upsert(alert: AlertEntity)` — Insert or replace a single alert.
- `suspend fun upsertAll(alerts: List<AlertEntity>)` — Insert or replace a batch of alerts.
- `suspend fun deleteById(id: String)` — Delete a single alert by id. No-op if absent.
- `suspend fun deleteAll()` — Delete all alerts.

### `core/database/src/commonMain/kotlin/kpt/core/database/alerts/AlertEntity.kt`

```kotlin
data class AlertEntity(
```
Persistent row for a price alert. Stored in the `alerts` table (v9+). Each row represents a single threshold-based alert for a given symbol.

<details><summary>Used in the template — <code>core/data/src/commonTest/kotlin/kpt/core/data/alerts/FakeAlertDao.kt:31</code></summary>

```kotlin
internal class FakeAlertDao : AlertDao {

    private val rows = MutableStateFlow<List<AlertEntity>>(emptyList())

    override fun observeAll(): Flow<List<AlertEntity>> =
        rows.map { list -> list.sortedByDescending { it.createdAt } }
```

</details>

### `core/database/src/commonMain/kotlin/kpt/core/database/banking/converter/BankingTypeConverters.kt`

```kotlin
class BankingTypeConverters
```
Room 3 `TypeConverter` collection for the banking-domain tables (`banking_loans`, `banking_bill_reminders`). - Enums (`LoanKind`, `Recurrence`, `BillCategory`) persist as their `name` (TEXT).

<details><summary>Used in the template — <code>core/database/src/commonTest/kotlin/kpt/core/database/banking/converter/BankingTypeConvertersTest.kt:28</code></summary>

```kotlin
class BankingTypeConvertersTest {

    private val converters = BankingTypeConverters()

    @Test
    fun loanKindRoundTripCoversAllValues() {
        LoanKind.entries.forEach { kind ->
```

</details>

### `core/database/src/commonMain/kotlin/kpt/core/database/banking/dao/BillReminderDao.kt`

```kotlin
interface BillReminderDao
```
Data-access object for the `banking_bill_reminders` table. Reads are reactive `Flow`s; writes are `suspend`. Natural sort order is by `BillReminderEntity.dueDay` ascending — bills due earliest in the month appear first in the dashboard.

<details><summary>Used in the template — <code>core/data/src/commonMain/kotlin/kpt/core/data/banking/impl/BillReminderRepositoryImpl.kt:53</code></summary>

```kotlin
    @FromStore(AppStoreIds.BillRemindersMutable)
    private val billRemindersWriteStore: MutableStore<String, BillReminder>,
    private val billReminderDao: BillReminderDao,
    private val clock: Clock = Clock.System,
    private val timeZone: TimeZone = TimeZone.currentSystemDefault(),
) : BillReminderRepository {
```

</details>

- `fun observeAll(): Flow<List<BillReminderEntity>>` — Observe all bill reminders, ordered by day-of-month then creation.
- `fun observeUpcoming(dueDays: Set<Int>): Flow<List<BillReminderEntity>>` — Observe reminders whose `dueDay` falls within the supplied set of day-of-month integers. The repository computes the set from today's date + `maxDays`. Returns only enabled reminders by default.
- `fun observeById(id: String): Flow<BillReminderEntity?>` — Observe a single bill reminder. Emits `null` after deletion.
- `suspend fun getById(id: String): BillReminderEntity?` — One-shot read for non-reactive callers.
- `fun count(): Flow<Int>` — Reactive row count — used by the dashboard badge.
- `suspend fun upsert(entity: BillReminderEntity)` — Insert-or-replace by primary key.
- `suspend fun deleteById(id: String)` — Delete a bill reminder by id. No-op if absent.
- `suspend fun deleteAll()` — Clears every row. Called on logout via `StoreCacheManager.clearAll()`.

### `core/database/src/commonMain/kotlin/kpt/core/database/banking/dao/LoanDao.kt`

```kotlin
interface LoanDao
```
Data-access object for the `banking_loans` table. Reads are reactive `Flow`s; writes are `suspend`. Standard Room 3 KMP shape.

<details><summary>Used in the template — <code>core/data/src/commonMain/kotlin/kpt/core/data/banking/impl/LoanRepositoryImpl.kt:42</code></summary>

```kotlin
    @FromStore(AppStoreIds.Loans) private val loansStore: Store<Unit, List<Loan>>,
    @FromStore(AppStoreIds.LoansMutable) private val loansWriteStore: MutableStore<String, Loan>,
    private val loanDao: LoanDao,
) : LoanRepository {

    override fun loansStream(scope: CoroutineScope): ScreenDataStream<List<Loan>> =
        loansStore.asScreenStream(
```

</details>

- `fun observeAll(): Flow<List<LoanEntity>>` — Observe all loans, soonest-due first. Emits on every change.
- `fun observeById(id: String): Flow<LoanEntity?>` — Observe a single loan by `id`. Emits `null` if it has been deleted.
- `suspend fun getById(id: String): LoanEntity?` — One-shot read for non-reactive callers (mappers, tests, migrations).
- `fun count(): Flow<Int>` — Reactive row count — used by the dashboard badge.
- `suspend fun upsert(entity: LoanEntity)` — Insert-or-replace. The `id` is the primary key, so re-saving overwrites.
- `suspend fun deleteById(id: String)` — Remove a loan by `id`. No-op if absent.
- `suspend fun deleteAll()` — Clears every row. Called on logout via `StoreCacheManager.clearAll()`.
- `fun observeAllByNextDue(): Flow<List<LoanEntity>> = observeAll()` — Loans ordered by next due-date. The ordering is in the `observeAll` query, so this is a naming alias rather than a second query to keep in step.
- `val UPSERT_STRATEGY = OnConflictStrategy.REPLACE` — REPLACE: a re-synced loan overwrites the local row wholesale. Safe here because the tracker has no field the server does not also own.

### `core/database/src/commonMain/kotlin/kpt/core/database/banking/entity/BillReminderEntity.kt`

```kotlin
data class BillReminderEntity(
```
Persistent row for a recurring (or one-time) bill reminder. Mirrors `kpt.core.model.banking.BillReminder`; mapping lives in `core/data/banking/`. Stored locally only — no remote sync.

<details><summary>Used in the template — <code>core/data/src/commonTest/kotlin/kpt/core/data/banking/FakeBillReminderDao.kt:26</code></summary>

```kotlin
internal class FakeBillReminderDao : BillReminderDao {

    private val state = MutableStateFlow<List<BillReminderEntity>>(emptyList())

    override fun observeAll(): Flow<List<BillReminderEntity>> = state.map { rows ->
        rows.sortedWith(compareBy({ it.dueDay }, { it.createdAtMs }))
    }
```

</details>

### `core/database/src/commonMain/kotlin/kpt/core/database/banking/entity/LoanEntity.kt`

```kotlin
data class LoanEntity(
```
Persistent row for a personal loan tracked by the user. Mirrors `kpt.core.model.banking.Loan`; mapping lives in the repository layer (`core/data/banking/`). Stored locally only — no remote sync.

<details><summary>Used in the template — <code>core/data/src/commonTest/kotlin/kpt/core/data/banking/FakeLoanDao.kt:26</code></summary>

```kotlin
internal class FakeLoanDao : LoanDao {

    private val state = MutableStateFlow<List<LoanEntity>>(emptyList())

    override fun observeAll(): Flow<List<LoanEntity>> = state.map { rows ->
        rows.sortedWith(compareBy({ it.nextDueDate }, { it.createdAtMs }))
    }
```

</details>

### `core/database/src/commonMain/kotlin/kpt/core/database/cloudtodo/CloudTodoDao.kt`

```kotlin
interface CloudTodoDao
```
Room DAO for the cloud-todo demo rows — the MUTABLE (offline-write) archetype's source of truth. Bound into the Store's `SourceOfTruth` — the reader/writer/delete lambdas are the ONLY callers of these members (S5-1).

<details><summary>Used in the template — <code>core/data/src/commonMain/kotlin/kpt/core/data/cloudtodo/CloudTodoDataProviders.kt:98</code></summary>

```kotlin
    bookkeeperDao: BookkeeperDao,
    bookkeeper: Bookkeeper<CloudTodoKey>,
    todoDao: CloudTodoDao,
    repository: CloudTodoRepository,
    deleteSync: DeleteSync<CloudTodoKey>,
    crashReporter: CrashReporter?,
): CloudTodoSyncOrchestrator = CloudTodoSyncOrchestrator(
```

</details>

- `fun observeById(id: Int): Flow<CloudTodoEntity?>` — Streams one todo, emitting null while it is absent — the Store's local read.
- `suspend fun getById(id: Int): CloudTodoEntity?` — One-shot read, for the Updater's read-modify-write.
- `suspend fun upsert(entity: CloudTodoEntity)` — Inserts or replaces — the Store's local write.
- `suspend fun deleteById(id: Int)` — Removes one todo.
- `suspend fun deleteAll()` — Clears every row. Called on logout.

### `core/database/src/commonMain/kotlin/kpt/core/database/cloudtodo/CloudTodoEntity.kt`

```kotlin
data class CloudTodoEntity(
```
Room mirror of a `kpt.core.model.cloudtodo.CloudTodo` (the Store5 MutableStore SoT).

<details><summary>Used in the template — <code>core/data/src/commonTest/kotlin/kpt/core/data/cloudtodo/CloudTodoRepositoryTest.kt:166</code></summary>

```kotlin
    @Test
    fun delete_whenOnline_clearsTheRowAndLandsTheNetworkDelete() = runTest {
        dao.upsert(CloudTodoEntity(id = 4, title = "old", completed = false))
        val landed = repo(online = true).delete(CloudTodo(id = 4, title = "old", completed = false))

        assertTrue(landed)
        assertNull(dao.getById(4), "the row is gone from the source of truth")
```

</details>

### `core/database/src/commonMain/kotlin/kpt/core/database/cloudtodo/CloudTodoEntityMapper.kt`

```kotlin
fun CloudTodoEntity.toDomain(): CloudTodo = CloudTodo(id = id, title = title, completed = completed)
```
Row → domain. Called from the Store's `SourceOfTruth.reader`, which is what keeps the entity type out of every layer above `core/store`.

```kotlin
fun CloudTodo.toEntity(): CloudTodoEntity = CloudTodoEntity(id = id, title = title, completed = completed)
```
Domain → row. Called from the `SourceOfTruth.writer`.

### `core/database/src/commonMain/kotlin/kpt/core/database/config/DatabaseConfig.kt`

```kotlin
object DatabaseConfig
```
Fork-unique database naming — generated by syncForkConfig from app-profile/app.yaml.

<details><summary>Used in the template — <code>core/database/src/commonMain/kotlin/kpt/core/database/di/DatabaseModule.kt:24</code></summary>

```kotlin
 */
internal val appDatabaseNaming = DatabaseNaming(
    fileName = DatabaseConfig.NAME,
    desktopDirName = DatabaseConfig.DESKTOP_DIR_NAME,
)

/**
```

</details>

- `const val NAME = "org_mifos_kmp_template.db"` — On-disk SQLite file name (appId-derived).
- `const val DESKTOP_DIR_NAME = "MoneyToolkit"` — Desktop (JVM) data directory under the OS app-data root (app_name-derived).

### `core/database/src/commonMain/kotlin/kpt/core/database/config/ForkDatabaseConfig.kt`

```kotlin
object ForkDatabaseConfig
```
The fork's Room schema version. `owner: fork` — PRESERVED across `/kmp-project-template-sync`. GENERATED from `app-profile/migration-ledger.yaml#version` by `./gradlew syncForkConfig`; do not hand-edit.

<details><summary>Used in the template — <code>core/database/src/nonWebTest/kotlin/kpt/core/database/alerts/DemoDatabaseTest.kt:69</code></summary>

```kotlin
        // The version is fork-owned (app-profile/migration-ledger.yaml → ForkDatabaseConfig.VERSION): a fork
        // that adds its own table bumps it, so assert the wiring, never the template's literal.
        assertEquals(ForkDatabaseConfig.VERSION, AppDatabase.VERSION)
    }
}
```

</details>

- `const val VERSION = 21` — The fork's Room schema version — kept equal to `app-profile/migration-ledger.yaml#version` by product-health check LG-5.

### `core/database/src/commonMain/kotlin/kpt/core/database/crypto/converter/FintechTypeConverters.kt`

```kotlin
class FintechTypeConverters
```
Room type converters for the composite values these tables store (rate-point lists, maps).

```kotlin
data class RatePointPair(
```
Serialisable (date, value) pair — the wire form a rate-point list is stored as.

<details><summary>Used in the template — <code>core/database/src/commonMain/kotlin/kpt/core/database/currency/mapper/RateHistoryEntityMapper.kt:27</code></summary>

```kotlin
    startDate = startDate,
    endDate = endDate,
    ratesJson = Json.encodeToString(rates.map { RatePointPair(it.date, it.value) }),
    fetchedAt = Clock.System.now().toEpochMilliseconds(),
)

/**
```

</details>

### `core/database/src/commonMain/kotlin/kpt/core/database/crypto/dao/CoinDetailDao.kt`

```kotlin
interface CoinDetailDao
```
Room DAO for cached coin detail — the offline fallback behind `NETWORK_WITH_CACHE`. Bound into the Store's `SourceOfTruth` — the reader/writer/delete lambdas are the ONLY callers of these members (S5-1).

<details><summary>Used in the template — <code>core/store/src/commonMain/kotlin/kpt/core/store/crypto/impl/CoinDetailStore.kt:38</code></summary>

```kotlin
    api: CoinGeckoApi,
    networkMonitor: NetworkMonitor,
    dao: CoinDetailDao,
): Store<String, CoinDetail> {
    val validator = DefaultValidator.withTtl<CoinDetail>(AppStoreRegistry.Ttl.COIN_DETAIL)
    return StoreFactory.createStore(
        fetcher = Fetcher.of { coinId: String ->
```

</details>

- `suspend fun upsert(entity: CoinDetailEntity)` — Inserts or replaces the cached detail row.
- `fun getById(coinId: String): Flow<CoinDetailEntity?>` — Streams one coin's detail, emitting null when nothing is cached.
- `suspend fun delete(coinId: String)` — Evicts one coin's cached detail. Used for a targeted refresh; the list cache in `coin_market` is unaffected, so the row stays visible while its detail re-fetches.
- `suspend fun deleteAll()` — Clears the cache. Called on logout.

### `core/database/src/commonMain/kotlin/kpt/core/database/crypto/dao/CoinMarketDao.kt`

```kotlin
interface CoinMarketDao
```
Room DAO for the paged coin-market list. `replacePage` is `@Transaction` on purpose: delete-then-upsert as two calls lets an in-flight reader observe an empty page (S5-PAGE-ATOMIC).

<details><summary>Used in the template — <code>core/store/src/commonMain/kotlin/kpt/core/store/crypto/impl/CoinMarketsStore.kt:41</code></summary>

```kotlin
    api: CoinGeckoApi,
    networkMonitor: NetworkMonitor,
    dao: CoinMarketDao,
): Store<PageKey, List<CoinMarket>> {
    val validator = DefaultValidator.withTtl<List<CoinMarket>>(AppStoreRegistry.Ttl.COIN_MARKETS)
    return StoreFactory.createStore(
        fetcher = Fetcher.of { key: PageKey ->
```

</details>

- `suspend fun upsertAll(entities: List<CoinMarketEntity>)` — Inserts or replaces a whole page in one transaction, so a partial page never becomes visible.
- `fun getPage(limit: Int, offset: Int): Flow<List<CoinMarketEntity>>` — One page of the market list, by limit/offset.
- `fun getAll(): Flow<List<CoinMarketEntity>>` — Every cached row across all pages — what the paging stream accumulates over.
- `suspend fun deleteByPage(page: Int)` — Evicts one page, for a targeted refresh.
- `suspend fun deleteAll()` — Clears the cache. Called on logout.
- `suspend fun count(): Int` — How many rows are cached — used to decide whether another page exists.
- `suspend fun replacePage(page: Int, entities: List<CoinMarketEntity>)` — Atomically swap the rows of one page (S5-3 PAGINATION_RACE).

### `core/database/src/commonMain/kotlin/kpt/core/database/crypto/entity/CoinDetailEntity.kt`

```kotlin
data class CoinDetailEntity(
```
Room row for a cached coin detail. An ENTITY, not the domain model — the entity↔domain mapping lives in the Store's `SourceOfTruth`, so nothing above `core/store` sees this type.

<details><summary>Used in the template — <code>core/database/src/commonMain/kotlin/kpt/core/database/crypto/dao/CoinDetailDao.kt:32</code></summary>

```kotlin
    /** Inserts or replaces the cached detail row. */
    @Upsert
    suspend fun upsert(entity: CoinDetailEntity)

    /** Streams one coin's detail, emitting null when nothing is cached. */
    @Query("SELECT * FROM coin_detail WHERE id = :coinId LIMIT 1")
    fun getById(coinId: String): Flow<CoinDetailEntity?>
```

</details>

### `core/database/src/commonMain/kotlin/kpt/core/database/crypto/entity/CoinMarketEntity.kt`

```kotlin
data class CoinMarketEntity(
```
Room row for one cached coin-market row; `page` is the cursor bucket `replacePage` swaps atomically.

<details><summary>Used in the template — <code>core/database/src/commonMain/kotlin/kpt/core/database/crypto/dao/CoinMarketDao.kt:36</code></summary>

```kotlin
    /** Inserts or replaces a whole page in one transaction, so a partial page never becomes visible. */
    @Upsert
    suspend fun upsertAll(entities: List<CoinMarketEntity>)

    /** One page of the market list, by limit/offset. */
    @Query("SELECT * FROM coin_markets ORDER BY marketCapRank ASC LIMIT :limit OFFSET :offset")
    fun getPage(limit: Int, offset: Int): Flow<List<CoinMarketEntity>>
```

</details>

### `core/database/src/commonMain/kotlin/kpt/core/database/crypto/mapper/CoinDetailEntityMapper.kt`

```kotlin
fun CoinDetail.toEntity(): CoinDetailEntity = CoinDetailEntity(
```
Domain → row, for the Store's writer.

```kotlin
fun CoinDetailEntity.toDomain(): CoinDetail = CoinDetail(
```
Row → domain, for the Store's reader.

### `core/database/src/commonMain/kotlin/kpt/core/database/crypto/mapper/CoinMarketEntityMapper.kt`

```kotlin
fun CoinMarket.toEntity(page: Int): CoinMarketEntity = CoinMarketEntity(
```
Domain → row, stamping the `page` this item belongs to so `replacePage` can swap one bucket.

```kotlin
fun CoinMarketEntity.toDomain(): CoinMarket = CoinMarket(
```
Row → domain, dropping the paging bookkeeping.

### `core/database/src/commonMain/kotlin/kpt/core/database/currency/converter/ChargeTypeConverters.kt`

```kotlin
class ChargeTypeConverters
```
Room 3 `TypeConverter` collection for JSON-backed column types. Supports optional field-level encryption via `FieldEncryptor`.

<details><summary>Used in the template — <code>core/database/src/commonTest/kotlin/kpt/core/database/currency/ChargeTypeConvertersTest.kt:18</code></summary>

```kotlin
class ChargeTypeConvertersTest {

    private val converters = ChargeTypeConverters()

    @Test
    fun intListRoundTripPreservesData() {
        val original = arrayListOf<Int?>(1, 2, 3, null, 5)
```

</details>

### `core/database/src/commonMain/kotlin/kpt/core/database/currency/dao/ExchangeRatesDao.kt`

```kotlin
interface ExchangeRatesDao
```
Room DAO for cached FX rates, keyed by base currency. Bound into the Store's `SourceOfTruth` — the reader/writer/delete lambdas are the ONLY callers of these members (S5-1).

<details><summary>Used in the template — <code>core/store/src/commonMain/kotlin/kpt/core/store/currency/impl/ExchangeRatesStore.kt:39</code></summary>

```kotlin
    api: FrankfurterApi,
    networkMonitor: NetworkMonitor,
    dao: ExchangeRatesDao,
): Store<String, ExchangeRates> {
    val validator = DefaultValidator.withTtl<ExchangeRates>(AppStoreRegistry.Ttl.EXCHANGE_RATES)
    return StoreFactory.createStore(
        fetcher = Fetcher.of { baseCurrency: String ->
```

</details>

- `suspend fun upsert(entity: ExchangeRatesEntity)` — Inserts or replaces the cached rates for one base currency.
- `fun getByBase(currency: String): Flow<ExchangeRatesEntity?>` — Streams the cached rates for one base currency, emitting null when nothing is cached.
- `suspend fun deleteByBase(currency: String)` — Evicts the cached rates for one base currency, leaving every other base intact — so switching base re-fetches only what changed.
- `suspend fun deleteAll()` — Clears the cache. Called on logout.
- `suspend fun deleteOlderThan(epochMillis: Long)` — Prunes rows cached before `epochMillis` — the cold-start sweep, so a stale day's rates are not served as current.

### `core/database/src/commonMain/kotlin/kpt/core/database/currency/dao/RateHistoryDao.kt`

```kotlin
interface RateHistoryDao
```
Room DAO for cached historical FX series, keyed by pair and window. Bound into the Store's `SourceOfTruth` — the reader/writer/delete lambdas are the ONLY callers of these members (S5-1).

<details><summary>Used in the template — <code>core/store/src/commonMain/kotlin/kpt/core/store/currency/impl/RateHistoryStore.kt:51</code></summary>

```kotlin
    api: FrankfurterApi,
    networkMonitor: NetworkMonitor,
    dao: RateHistoryDao,
): Store<RateHistoryKey, RateHistory> {
    val validator = DefaultValidator.withTtl<RateHistory>(AppStoreRegistry.Ttl.RATE_HISTORY)
    return StoreFactory.createStore(
        fetcher = Fetcher.of { key: RateHistoryKey ->
```

</details>

- `suspend fun upsert(entity: RateHistoryEntity)` — Inserts or replaces one cached series.
- `fun get(from: String, to: String, startDate: String, endDate: String): Flow<RateHistoryEntity?>` — Streams one exact series. The date range is part of the lookup because a widened window is a different key, not a page append.
- `suspend fun delete(from: String, to: String)` — Evicts every series for one pair.
- `suspend fun deleteAll()` — Clears the cache. Called on logout.

### `core/database/src/commonMain/kotlin/kpt/core/database/currency/entity/ExchangeRatesEntity.kt`

```kotlin
data class ExchangeRatesEntity(
```
Room row for a cached FX rate set for one base currency. An ENTITY, not the domain model — the entity↔domain mapping lives in the Store's `SourceOfTruth`, so nothing above `core/store` sees this type.

<details><summary>Used in the template — <code>core/database/src/commonMain/kotlin/kpt/core/database/currency/dao/ExchangeRatesDao.kt:32</code></summary>

```kotlin
    /** Inserts or replaces the cached rates for one base currency. */
    @Upsert
    suspend fun upsert(entity: ExchangeRatesEntity)

    /** Streams the cached rates for one base currency, emitting null when nothing is cached. */
    @Query("SELECT * FROM exchange_rates WHERE baseCurrency = :currency LIMIT 1")
    fun getByBase(currency: String): Flow<ExchangeRatesEntity?>
```

</details>

### `core/database/src/commonMain/kotlin/kpt/core/database/currency/entity/RateHistoryEntity.kt`

```kotlin
data class RateHistoryEntity(
```
Room row for a cached historical FX series. An ENTITY, not the domain model — the entity↔domain mapping lives in the Store's `SourceOfTruth`, so nothing above `core/store` sees this type.

<details><summary>Used in the template — <code>core/database/src/commonMain/kotlin/kpt/core/database/currency/dao/RateHistoryDao.kt:32</code></summary>

```kotlin
    /** Inserts or replaces one cached series. */
    @Upsert
    suspend fun upsert(entity: RateHistoryEntity)

    /**
     * Streams one exact series. The date range is part of the lookup because a widened window is a different key, not
     * a page append.
```

</details>

### `core/database/src/commonMain/kotlin/kpt/core/database/currency/mapper/ExchangeRatesEntityMapper.kt`

```kotlin
fun ExchangeRates.toEntity(baseCurrency: String): ExchangeRatesEntity = ExchangeRatesEntity(
```
Domain → row, keyed by `baseCurrency`.

```kotlin
fun ExchangeRatesEntity.toDomain(): ExchangeRates = ExchangeRates(
```
Row → domain.

### `core/database/src/commonMain/kotlin/kpt/core/database/currency/mapper/RateHistoryEntityMapper.kt`

```kotlin
fun RateHistory.toEntity(): RateHistoryEntity = RateHistoryEntity(
```
Domain → row, serialising the sample list through the type converters.

```kotlin
fun RateHistoryEntity.toDomain(): RateHistory = RateHistory(
```
Row → domain, deserialising the sample list.

### `core/database/src/commonMain/kotlin/kpt/core/database/debts/converter/DebtTypeConverters.kt`

```kotlin
class DebtTypeConverters
```
Room 3 `ColumnTypeConverter`s for the debts tables (F4). `DebtKind` persists as its enum `name` (TEXT). Adding an enum entry is forward-compatible; a rename needs a data migration.

### `core/database/src/commonMain/kotlin/kpt/core/database/debts/dao/DebtDao.kt`

```kotlin
interface DebtDao
```
Room DAO for debts (F4). Reactive list + single reads; upsert + delete writes.

<details><summary>Used in the template — <code>core/data/src/commonMain/kotlin/kpt/core/data/debts/impl/DebtRepositoryImpl.kt:51</code></summary>

```kotlin
    @FromStore(AppStoreIds.DebtPaymentsMutable)
    private val paymentsWriteStore: MutableStore<String, DebtPayment>,
    private val debtDao: DebtDao,
    private val paymentDao: DebtPaymentDao,
    private val accountRepository: AccountRepository,
) : DebtRepository {
```

</details>

- `fun observeAll(): Flow<List<DebtEntity>>` — All debts, newest first (the list reorders by strategy in-domain).
- `fun observeById(id: String): Flow<DebtEntity?>` — One debt by id, reactive; null when absent/deleted.
- `suspend fun getById(id: String): DebtEntity?` — One debt by id, one-shot (form hydrate + payment balance read).
- `fun observeTotalOwed(): Flow<Double>` — Total owed across all debts (the list hero).
- `suspend fun upsert(debt: DebtEntity)` — Insert or replace a debt.
- `suspend fun deleteById(id: String)` — Delete a debt by id.
- `suspend fun clear()` — Wipe all debts (logout / cache clear).

### `core/database/src/commonMain/kotlin/kpt/core/database/debts/dao/DebtPaymentDao.kt`

```kotlin
interface DebtPaymentDao
```
Room DAO for debt payments (F4). Per-debt history + append-only inserts.

<details><summary>Used in the template — <code>core/data/src/commonMain/kotlin/kpt/core/data/debts/impl/DebtRepositoryImpl.kt:52</code></summary>

```kotlin
    private val paymentsWriteStore: MutableStore<String, DebtPayment>,
    private val debtDao: DebtDao,
    private val paymentDao: DebtPaymentDao,
    private val accountRepository: AccountRepository,
) : DebtRepository {

    override fun debts(scope: CoroutineScope): ScreenDataStream<List<Debt>> = debtsStore.asScreenStream(
```

</details>

- `fun observeForDebt(debtId: String): Flow<List<DebtPaymentEntity>>` — Payments for one debt, newest first.
- `fun observeAll(): Flow<List<DebtPaymentEntity>>` — All payments, newest first (for the write store's reader contract).
- `suspend fun insert(payment: DebtPaymentEntity)` — Insert a payment.
- `suspend fun deleteForDebt(debtId: String)` — Delete all payments for a debt (when the debt is deleted).
- `suspend fun clearAccountLink(accountId: String)` — Null out a deleted account's link on payments (keeps history, drops the seam).
- `suspend fun clear()` — Wipe all payments (logout / cache clear).

### `core/database/src/commonMain/kotlin/kpt/core/database/debts/entity/DebtEntity.kt`

```kotlin
data class DebtEntity(
```
Persistent row for a debt (F4). Stored locally only. Mirrors `kpt.core.model.debts.Debt`; mapping lives in `core/store/debts/`. `kind` uses the `kpt.core.database.debts.converter.DebtTypeConverters`.

<details><summary>Used in the template — <code>core/database/src/commonMain/kotlin/kpt/core/database/debts/dao/DebtDao.kt:25</code></summary>

```kotlin
    /** All debts, newest first (the list reorders by strategy in-domain). */
    @Query("SELECT * FROM money_debts ORDER BY createdAtMs DESC")
    fun observeAll(): Flow<List<DebtEntity>>

    /** One debt by id, reactive; null when absent/deleted. */
    @Query("SELECT * FROM money_debts WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<DebtEntity?>
```

</details>

### `core/database/src/commonMain/kotlin/kpt/core/database/debts/entity/DebtPaymentEntity.kt`

```kotlin
data class DebtPaymentEntity(
```
Persistent row for one payment toward a debt (F4). Stored locally only. Mirrors `kpt.core.model.debts.DebtPayment`. The `debtId` index keeps the per-debt history read fast.

<details><summary>Used in the template — <code>core/database/src/commonMain/kotlin/kpt/core/database/debts/dao/DebtPaymentDao.kt:25</code></summary>

```kotlin
    /** Payments for one debt, newest first. */
    @Query("SELECT * FROM money_debt_payments WHERE debtId = :debtId ORDER BY paidAtMs DESC")
    fun observeForDebt(debtId: String): Flow<List<DebtPaymentEntity>>

    /** All payments, newest first (for the write store's reader contract). */
    @Query("SELECT * FROM money_debt_payments ORDER BY paidAtMs DESC")
    fun observeAll(): Flow<List<DebtPaymentEntity>>
```

</details>

### `core/database/src/commonMain/kotlin/kpt/core/database/di/DatabaseModule.kt`

```kotlin
val DatabaseModule = module
```
Koin module that provides the `AppDatabase` instance and the framework-infra DAO singletons.

<details><summary>Used in the template — <code>core/data/src/commonMain/kotlin/kpt/core/data/di/RepositoryModule.kt:41</code></summary>

```kotlin
 */
val DataModule = module {
    includes(platformModule, CommonModule, DatabaseModule, DatastoreModule, NetworkModule)

    // Every repository's Koin binding, GENERATED from `@RepositoryBinding` on the implementation.
    // Emitted into this same package, so this file needs no import and keeps its zero-demo-reference
    // property — which is what lets a template sync blind-copy it. A stripped fork simply generates
```

</details>

```kotlin
expect val platformModule: Module
```
Platform-specific Koin module that provides the `AppDatabase` singleton.

### `core/database/src/commonMain/kotlin/kpt/core/database/di/ForkDatabaseModule.kt`

```kotlin
val ForkDatabaseModule = module
```
THE FORK'S database DI seam. Empty on the neutral template — this is yours to fill.

<details><summary>Example</summary>

```kotlin
single { MyBackupScheduler(get<AppDatabase>()) }
```

</details>

### `core/database/src/commonMain/kotlin/kpt/core/database/economic/InterestRateSeriesDao.kt`

```kotlin
interface InterestRateSeriesDao
```
Data-access object for the `interest_rate_series` table. All reads return reactive `Flow`s; all writes are `suspend` one-shots.

<details><summary>Used in the template — <code>core/store/src/commonMain/kotlin/kpt/core/store/economic/impl/InterestRateSeriesStore.kt:56</code></summary>

```kotlin
    config: FredApiConfig,
    networkMonitor: NetworkMonitor,
    dao: InterestRateSeriesDao,
): Store<InterestRateSeriesKey, InterestRateSeries> {
    val validator = DefaultValidator.withTtl<InterestRateSeries>(AppStoreRegistry.Ttl.INTEREST_RATE_SERIES)
    return StoreFactory.createStore(
        fetcher = Fetcher.of { key: InterestRateSeriesKey ->
```

</details>

- `fun observeBySeriesId(seriesId: String): Flow<List<InterestRateSeriesEntity>>` — Observe all data-points for a given `seriesId`, ordered newest-first.
- `fun observeAll(): Flow<List<InterestRateSeriesEntity>>` — Observe all cached data-points across all series, ordered newest-first.
- `suspend fun upsertAll(entries: List<InterestRateSeriesEntity>)` — Insert or replace a batch of data-points (used during cache refresh).
- `suspend fun deleteBySeriesId(seriesId: String)` — Delete all cached data-points for a given series.
- `suspend fun upsert(entry: InterestRateSeriesEntity)` — Insert or replace a single data-point.
- `suspend fun deleteAll()` — Delete all cached data-points across all series.

### `core/database/src/commonMain/kotlin/kpt/core/database/economic/InterestRateSeriesEntity.kt`

```kotlin
data class InterestRateSeriesEntity(
```
Persistent row for a single data-point in an interest-rate time series. Stored in the `interest_rate_series` table (v10+).

<details><summary>Used in the template — <code>core/database/src/commonMain/kotlin/kpt/core/database/economic/InterestRateSeriesDao.kt:36</code></summary>

```kotlin
     */
    @Query("SELECT * FROM interest_rate_series WHERE seriesId = :seriesId ORDER BY date DESC")
    fun observeBySeriesId(seriesId: String): Flow<List<InterestRateSeriesEntity>>

    /** Observe all cached data-points across all series, ordered newest-first. */
    @Query("SELECT * FROM interest_rate_series ORDER BY date DESC")
    fun observeAll(): Flow<List<InterestRateSeriesEntity>>
```

</details>

### `core/database/src/commonMain/kotlin/kpt/core/database/goals/dao/GoalContributionDao.kt`

```kotlin
interface GoalContributionDao
```
Room DAO for goal contributions (F3). The per-goal history + the summed-saved projections are reactive so the goals list, detail progress and total-saved hero all stay live as contributions land.

<details><summary>Used in the template — <code>core/data/src/commonMain/kotlin/kpt/core/data/goals/impl/GoalRepositoryImpl.kt:52</code></summary>

```kotlin
    private val contributionsWriteStore: MutableStore<String, GoalContribution>,
    private val goalDao: GoalDao,
    private val contributionDao: GoalContributionDao,
    private val accountRepository: AccountRepository,
) : GoalRepository {

    override fun goals(scope: CoroutineScope): ScreenDataStream<List<Goal>> = goalsStore.asScreenStream(
```

</details>

- `fun observeForGoal(goalId: String): Flow<List<GoalContributionEntity>>` — Contributions for one goal, newest first.
- `fun observeAll(): Flow<List<GoalContributionEntity>>` — All contributions, newest first (used to fold per-goal saved totals for the list).
- `fun observeSavedForGoal(goalId: String): Flow<Double>` — Summed saved for one goal (0 when none).
- `fun observeTotalSaved(): Flow<Double>` — Summed saved across every goal (the total-saved hero).
- `suspend fun insert(contribution: GoalContributionEntity)` — Insert a contribution.
- `suspend fun deleteForGoal(goalId: String)` — Delete all contributions for a goal (when the goal is deleted).
- `suspend fun clearAccountLink(accountId: String)` — Null out a deleted account's link on contributions (keeps history, drops the seam).
- `suspend fun clear()` — Wipe all contributions (logout / cache clear).

### `core/database/src/commonMain/kotlin/kpt/core/database/goals/dao/GoalDao.kt`

```kotlin
interface GoalDao
```
Room DAO for savings goals (F3). Reactive reads back the goals list + a single goal; writes are upsert + delete. The reactive queries feed the Store5 OFFLINE_LOCAL_ONLY `GoalsStore`.

<details><summary>Used in the template — <code>core/data/src/commonMain/kotlin/kpt/core/data/goals/impl/GoalRepositoryImpl.kt:51</code></summary>

```kotlin
    @FromStore(AppStoreIds.GoalContributionsMutable)
    private val contributionsWriteStore: MutableStore<String, GoalContribution>,
    private val goalDao: GoalDao,
    private val contributionDao: GoalContributionDao,
    private val accountRepository: AccountRepository,
) : GoalRepository {
```

</details>

- `fun observeAll(): Flow<List<GoalEntity>>` — All goals, newest first.
- `fun observeById(id: String): Flow<GoalEntity?>` — One goal by id, reactive; null when absent (deleted).
- `suspend fun getById(id: String): GoalEntity?` — One goal by id, one-shot (form hydrate).
- `suspend fun upsert(goal: GoalEntity)` — Insert or replace a goal.
- `suspend fun deleteById(id: String)` — Delete a goal by id.
- `suspend fun clear()` — Wipe all goals (logout / cache clear).

### `core/database/src/commonMain/kotlin/kpt/core/database/goals/entity/GoalContributionEntity.kt`

```kotlin
data class GoalContributionEntity(
```
Persistent row for one contribution toward a goal (F3). Stored locally only. Mirrors `kpt.core.model.goals.GoalContribution`. The `goalId` index keeps the per-goal sum + history reads fast.

<details><summary>Used in the template — <code>core/database/src/commonMain/kotlin/kpt/core/database/goals/dao/GoalContributionDao.kt:29</code></summary>

```kotlin
    /** Contributions for one goal, newest first. */
    @Query("SELECT * FROM money_goal_contributions WHERE goalId = :goalId ORDER BY contributedAtMs DESC")
    fun observeForGoal(goalId: String): Flow<List<GoalContributionEntity>>

    /** All contributions, newest first (used to fold per-goal saved totals for the list). */
    @Query("SELECT * FROM money_goal_contributions ORDER BY contributedAtMs DESC")
    fun observeAll(): Flow<List<GoalContributionEntity>>
```

</details>

### `core/database/src/commonMain/kotlin/kpt/core/database/goals/entity/GoalEntity.kt`

```kotlin
data class GoalEntity(
```
Persistent row for a savings goal (F3). Stored locally only. Mirrors `kpt.core.model.goals.Goal`; mapping lives in `core/store/goals/`. All primitives — no converter.

<details><summary>Used in the template — <code>core/database/src/commonMain/kotlin/kpt/core/database/goals/dao/GoalDao.kt:28</code></summary>

```kotlin
    /** All goals, newest first. */
    @Query("SELECT * FROM money_goals ORDER BY createdAtMs DESC")
    fun observeAll(): Flow<List<GoalEntity>>

    /** One goal by id, reactive; null when absent (deleted). */
    @Query("SELECT * FROM money_goals WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<GoalEntity?>
```

</details>

### `core/database/src/commonMain/kotlin/kpt/core/database/household/converter/HouseholdTypeConverters.kt`

```kotlin
class HouseholdTypeConverters
```
Room 3 `ColumnTypeConverter`s for the household tables (F8). `MemberRole`, `SplitKind` and `SyncState` each persist as their enum `name` (TEXT). Adding an entry is forward-compatible; a rename needs a data migration.

### `core/database/src/commonMain/kotlin/kpt/core/database/household/dao/HouseholdDao.kt`

```kotlin
interface HouseholdDao
```
Room DAO for the single local household (F8). The demo seeds at most one.

<details><summary>Used in the template — <code>core/data/src/commonMain/kotlin/kpt/core/data/household/impl/HouseholdRepositoryImpl.kt:76</code></summary>

```kotlin
    @FromStore(AppStoreIds.HouseholdMembersMutable) private val memberWriteStore: MutableStore<String, HouseholdMember>,
    @FromStore(AppStoreIds.SharedExpensesMutable) private val expenseWriteStore: MutableStore<String, SharedExpense>,
    private val householdDao: HouseholdDao,
    private val expenseDao: SharedExpenseDao,
    private val remote: HouseholdSyncRemote,
) : HouseholdRepository {
```

</details>

- `fun observeCurrent(): Flow<HouseholdEntity?>` — The current household, reactive; null until one is created/joined.
- `suspend fun getCurrent(): HouseholdEntity?` — The current household, one-shot.
- `suspend fun upsert(household: HouseholdEntity)` — Insert or replace the household.
- `suspend fun setCloudSync(id: String, enabled: Boolean)` — Toggle cloud sync for a household.
- `suspend fun clear()` — Wipe (logout / cache clear).

### `core/database/src/commonMain/kotlin/kpt/core/database/household/dao/HouseholdMemberDao.kt`

```kotlin
interface HouseholdMemberDao
```
Room DAO for household members (F8).

<details><summary>Used in the template — <code>core/store/src/commonMain/kotlin/kpt/core/store/household/impl/HouseholdStore.kt:45</code></summary>

```kotlin
@StoreProvider(id = "householdMembers")
@CacheKey(fn = "forHousehold", key = "householdMembers:{householdId}", params = ["householdId:String"])
fun provideHouseholdMembersStore(dao: HouseholdMemberDao): Store<String, List<HouseholdMember>> =
    StoreFactory.createOfflineStore(
        sourceOfTruth = SourceOfTruth.of(
            reader = { householdId: String ->
                dao.observeByHousehold(householdId).map { rows -> rows.map { it.toDomain() } }
```

</details>

- `fun observeByHousehold(householdId: String): Flow<List<HouseholdMemberEntity>>` — Members of a household, join order.
- `fun observeById(id: String): Flow<HouseholdMemberEntity?>` — One member by id, reactive; null when absent.
- `suspend fun upsert(member: HouseholdMemberEntity)` — Insert or replace a member.
- `suspend fun deleteById(id: String)` — Remove a member.
- `suspend fun clear()` — Wipe (logout / cache clear).

### `core/database/src/commonMain/kotlin/kpt/core/database/household/dao/SharedExpenseDao.kt`

```kotlin
interface SharedExpenseDao
```
Room DAO for shared expenses (F8) — the MUTABLE write store's source of truth.

<details><summary>Used in the template — <code>core/data/src/commonMain/kotlin/kpt/core/data/household/impl/HouseholdRepositoryImpl.kt:77</code></summary>

```kotlin
    @FromStore(AppStoreIds.SharedExpensesMutable) private val expenseWriteStore: MutableStore<String, SharedExpense>,
    private val householdDao: HouseholdDao,
    private val expenseDao: SharedExpenseDao,
    private val remote: HouseholdSyncRemote,
) : HouseholdRepository {

    private val conflictResolver = SharedExpenseConflictResolver()
```

</details>

- `fun observeByHousehold(householdId: String): Flow<List<SharedExpenseEntity>>` — A household's expenses, newest first (the activity list).
- `fun observeById(id: String): Flow<SharedExpenseEntity?>` — One expense by id, reactive; null when absent.
- `suspend fun getById(id: String): SharedExpenseEntity?` — One expense by id, one-shot (sync replay rebuilds the payload from here).
- `suspend fun getExpenses(householdId: String): List<SharedExpenseEntity>` — A household's expenses, one-shot (the sync drain + cloud-toggle backlog).
- `suspend fun upsert(expense: SharedExpenseEntity)` — Insert or replace an expense.
- `suspend fun setSyncState(id: String, syncState: String)` — Update just the sync state (after a mirror lands, fails, or conflicts).
- `suspend fun deleteById(id: String)` — Delete an expense by id.
- `suspend fun clear()` — Wipe (logout / cache clear).

### `core/database/src/commonMain/kotlin/kpt/core/database/household/entity/HouseholdEntity.kt`

```kotlin
data class HouseholdEntity(
```
Persistent row for a shared household (F8). Stored locally; cloud sync (when enabled) mirrors the shared-expense writes, not this record. Mirrors `kpt.core.model.household.Household`.

<details><summary>Used in the template — <code>core/database/src/commonMain/kotlin/kpt/core/database/household/dao/HouseholdDao.kt:25</code></summary>

```kotlin
    /** The current household, reactive; null until one is created/joined. */
    @Query("SELECT * FROM money_households ORDER BY createdAtMs ASC LIMIT 1")
    fun observeCurrent(): Flow<HouseholdEntity?>

    /** The current household, one-shot. */
    @Query("SELECT * FROM money_households ORDER BY createdAtMs ASC LIMIT 1")
    suspend fun getCurrent(): HouseholdEntity?
```

</details>

### `core/database/src/commonMain/kotlin/kpt/core/database/household/entity/HouseholdMemberEntity.kt`

```kotlin
data class HouseholdMemberEntity(
```
Persistent row for a household member (F8). Stored locally. `role` uses the `kpt.core.database.household.converter.HouseholdTypeConverters`. Mirrors `kpt.core.model.household.HouseholdMember`.

<details><summary>Used in the template — <code>core/database/src/commonMain/kotlin/kpt/core/database/household/dao/HouseholdMemberDao.kt:25</code></summary>

```kotlin
    /** Members of a household, join order. */
    @Query("SELECT * FROM money_household_members WHERE householdId = :householdId ORDER BY joinedAtMs ASC")
    fun observeByHousehold(householdId: String): Flow<List<HouseholdMemberEntity>>

    /** One member by id, reactive; null when absent. */
    @Query("SELECT * FROM money_household_members WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<HouseholdMemberEntity?>
```

</details>

### `core/database/src/commonMain/kotlin/kpt/core/database/household/entity/SharedExpenseEntity.kt`

```kotlin
data class SharedExpenseEntity(
```
Persistent row for a shared expense (F8) — the MUTABLE write-sync archetype's local source of truth. The write store commits here first, then mirrors to the demo remote; `syncState` records whether that mirror landed.

<details><summary>Used in the template — <code>core/database/src/commonMain/kotlin/kpt/core/database/household/dao/SharedExpenseDao.kt:25</code></summary>

```kotlin
    /** A household's expenses, newest first (the activity list). */
    @Query("SELECT * FROM money_shared_expenses WHERE householdId = :householdId ORDER BY occurredAtMs DESC")
    fun observeByHousehold(householdId: String): Flow<List<SharedExpenseEntity>>

    /** One expense by id, reactive; null when absent. */
    @Query("SELECT * FROM money_shared_expenses WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<SharedExpenseEntity?>
```

</details>

### `core/database/src/commonMain/kotlin/kpt/core/database/investments/dao/HoldingDao.kt`

```kotlin
interface HoldingDao
```
Room DAO for portfolio holdings (F6). Reactive list + single reads; upsert + delete writes.

<details><summary>Used in the template — <code>core/data/src/commonMain/kotlin/kpt/core/data/investments/impl/HoldingRepositoryImpl.kt:48</code></summary>

```kotlin
    private val watchSymbolsWriteStore: MutableStore<String, WatchSymbol>,
    @FromStore(AppStoreIds.Prices) private val pricesStore: Store<String, List<Quote>>,
    private val holdingDao: HoldingDao,
    private val watchSymbolDao: WatchSymbolDao,
) : HoldingRepository {

    override fun holdings(scope: CoroutineScope): ScreenDataStream<List<Holding>> =
```

</details>

- `fun observeAll(): Flow<List<HoldingEntity>>` — All holdings, newest first.
- `fun observeById(id: String): Flow<HoldingEntity?>` — One holding by id, reactive; null when absent/deleted.
- `suspend fun getById(id: String): HoldingEntity?` — One holding by id, one-shot (form hydrate).
- `suspend fun upsert(holding: HoldingEntity)` — Insert or replace a holding.
- `suspend fun deleteById(id: String)` — Delete a holding by id.
- `suspend fun clear()` — Wipe all holdings (logout / cache clear).

### `core/database/src/commonMain/kotlin/kpt/core/database/investments/dao/QuoteDao.kt`

```kotlin
interface QuoteDao
```
Room DAO for the cached price feed (F6) — the NETWORK_WITH_CACHE source-of-truth.

<details><summary>Used in the template — <code>core/store/src/commonMain/kotlin/kpt/core/store/investments/impl/PricesStore.kt:45</code></summary>

```kotlin
    api: CoinGeckoApi,
    networkMonitor: NetworkMonitor,
    dao: QuoteDao,
): Store<String, List<Quote>> {
    val validator = DefaultValidator.withTtl<List<Quote>>(AppStoreRegistry.Ttl.PRICES)
    return StoreFactory.createStore(
        fetcher = Fetcher.of { symbols: String ->
```

</details>

- `fun observeForSymbols(symbols: List<String>): Flow<List<QuoteEntity>>` — Cached quotes for a set of symbols, reactive.
- `suspend fun upsertAll(quotes: List<QuoteEntity>)` — Insert or replace a batch of quotes (one atomic cache write).
- `suspend fun clear()` — Wipe all cached quotes (logout / cache clear).

### `core/database/src/commonMain/kotlin/kpt/core/database/investments/dao/WatchSymbolDao.kt`

```kotlin
interface WatchSymbolDao
```
Room DAO for watchlist symbols (F6). Reactive list; upsert + delete writes.

<details><summary>Used in the template — <code>core/data/src/commonMain/kotlin/kpt/core/data/investments/impl/HoldingRepositoryImpl.kt:49</code></summary>

```kotlin
    @FromStore(AppStoreIds.Prices) private val pricesStore: Store<String, List<Quote>>,
    private val holdingDao: HoldingDao,
    private val watchSymbolDao: WatchSymbolDao,
) : HoldingRepository {

    override fun holdings(scope: CoroutineScope): ScreenDataStream<List<Holding>> =
        holdingsStore.asScreenStream(
```

</details>

- `fun observeAll(): Flow<List<WatchSymbolEntity>>` — All watched symbols, newest first.
- `suspend fun getAll(): List<WatchSymbolEntity>` — All watched symbols, one-shot (symbol-set read for the price fetch).
- `suspend fun upsert(symbol: WatchSymbolEntity)` — Insert or replace a watched symbol.
- `suspend fun deleteById(id: String)` — Remove a watched symbol by id.
- `suspend fun clear()` — Wipe the watchlist (logout / cache clear).

### `core/database/src/commonMain/kotlin/kpt/core/database/investments/entity/HoldingEntity.kt`

```kotlin
data class HoldingEntity(
```
Persistent row for a portfolio holding (F6). Stored locally only; the live price joins in-domain from the networked quote feed. Mirrors `kpt.core.model.investments.Holding`.

<details><summary>Used in the template — <code>core/database/src/commonMain/kotlin/kpt/core/database/investments/dao/HoldingDao.kt:25</code></summary>

```kotlin
    /** All holdings, newest first. */
    @Query("SELECT * FROM money_holdings ORDER BY createdAtMs DESC")
    fun observeAll(): Flow<List<HoldingEntity>>

    /** One holding by id, reactive; null when absent/deleted. */
    @Query("SELECT * FROM money_holdings WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<HoldingEntity?>
```

</details>

### `core/database/src/commonMain/kotlin/kpt/core/database/investments/entity/QuoteEntity.kt`

```kotlin
data class QuoteEntity(
```
Cached quote for one symbol (F6) — the source-of-truth for the NETWORK_WITH_CACHE price feed, so the portfolio shows last-known prices offline. Keyed by `symbol`. Mirrors `kpt.core.model.investments.Quote`.

<details><summary>Used in the template — <code>core/database/src/commonMain/kotlin/kpt/core/database/investments/dao/QuoteDao.kt:25</code></summary>

```kotlin
    /** Cached quotes for a set of symbols, reactive. */
    @Query("SELECT * FROM money_quotes WHERE symbol IN (:symbols)")
    fun observeForSymbols(symbols: List<String>): Flow<List<QuoteEntity>>

    /** Insert or replace a batch of quotes (one atomic cache write). */
    @Upsert
    suspend fun upsertAll(quotes: List<QuoteEntity>)
```

</details>

### `core/database/src/commonMain/kotlin/kpt/core/database/investments/entity/WatchSymbolEntity.kt`

```kotlin
data class WatchSymbolEntity(
```
Persistent row for a watchlist symbol (F6) — a tracked symbol with no position. Local only. Mirrors `kpt.core.model.investments.WatchSymbol`.

<details><summary>Used in the template — <code>core/database/src/commonMain/kotlin/kpt/core/database/investments/dao/WatchSymbolDao.kt:25</code></summary>

```kotlin
    /** All watched symbols, newest first. */
    @Query("SELECT * FROM money_watch_symbols ORDER BY createdAtMs DESC")
    fun observeAll(): Flow<List<WatchSymbolEntity>>

    /** All watched symbols, one-shot (symbol-set read for the price fetch). */
    @Query("SELECT * FROM money_watch_symbols")
    suspend fun getAll(): List<WatchSymbolEntity>
```

</details>

### `core/database/src/commonMain/kotlin/kpt/core/database/ledger/converter/LedgerTypeConverters.kt`

```kotlin
class LedgerTypeConverters
```
Room 3 `ColumnTypeConverter`s for the ledger-domain tables (`money_transactions`, `money_budgets`).

### `core/database/src/commonMain/kotlin/kpt/core/database/ledger/dao/BudgetDao.kt`

```kotlin
interface BudgetDao
```
Data-access object for the `money_budgets` table (F2 budgets). Reads are reactive `Flow`s scoped to a month; writes are `suspend`.

<details><summary>Used in the template — <code>core/data/src/commonMain/kotlin/kpt/core/data/ledger/impl/BudgetRepositoryImpl.kt:52</code></summary>

```kotlin
    @FromStore(AppStoreIds.Budgets) private val budgetsStore: Store<String, List<Budget>>,
    @FromStore(AppStoreIds.BudgetsMutable) private val budgetsWriteStore: MutableStore<String, Budget>,
    private val budgetDao: BudgetDao,
    private val transactionDao: TransactionDao,
) : BudgetRepository {

    override fun budgetsForMonth(yearMonth: String, scope: CoroutineScope): ScreenDataStream<List<Budget>> =
```

</details>

- `fun observeForMonth(yearMonth: String): Flow<List<BudgetEntity>>` — Observe a month's budgets. Emits on every change.
- `fun observeById(id: String): Flow<BudgetEntity?>` — Observe a single budget by `id`. Emits `null` if it has been deleted. Backs the write store.
- `suspend fun getByCategoryMonth(category: TransactionCategory, yearMonth: String): BudgetEntity?` — One-shot read of the budget for a category + month, or null — used to overwrite in place.
- `suspend fun upsert(entity: BudgetEntity)` — Insert-or-replace. The `id` is the primary key, so re-saving overwrites.
- `suspend fun deleteById(id: String)` — Remove a budget by `id`. No-op if absent.
- `suspend fun deleteAll()` — Clears every row. Called on logout via `StoreCacheManager.clearAll()` and the store's `deleteAll`.

### `core/database/src/commonMain/kotlin/kpt/core/database/ledger/dao/TransactionDao.kt`

```kotlin
interface TransactionDao
```
Data-access object for the `money_transactions` table (F2).

<details><summary>Used in the template — <code>core/data/src/commonMain/kotlin/kpt/core/data/ledger/impl/BudgetRepositoryImpl.kt:53</code></summary>

```kotlin
    @FromStore(AppStoreIds.BudgetsMutable) private val budgetsWriteStore: MutableStore<String, Budget>,
    private val budgetDao: BudgetDao,
    private val transactionDao: TransactionDao,
) : BudgetRepository {

    override fun budgetsForMonth(yearMonth: String, scope: CoroutineScope): ScreenDataStream<List<Budget>> =
        budgetsStore.asScreenStream(
```

</details>

- `fun observeForMonth(yearMonth: String): Flow<List<TransactionEntity>>` — Observe a month's transactions, newest first. Emits on every change.
- `fun observeById(id: String): Flow<TransactionEntity?>` — Observe a single transaction by `id`. Emits `null` if it has been deleted.
- `suspend fun getById(id: String): TransactionEntity?` — One-shot read for non-reactive callers (mappers, tests).
- `fun observeMonthIncome(yearMonth: String): Flow<Double>` — Reactive sum of INCOME amounts in the month.
- `fun observeMonthExpense(yearMonth: String): Flow<Double>` — Reactive sum of EXPENSE amounts in the month.
- `fun observeCategorySpend(yearMonth: String): Flow<List<CategorySpendRow>>` — Reactive per-category EXPENSE spend for the month — the group-by aggregation that the budgets screen joins against each category's limit. Categories with no spend simply do not appear.
- `suspend fun upsert(entity: TransactionEntity)` — Insert-or-replace. The `id` is the primary key, so re-saving overwrites.
- `suspend fun deleteById(id: String)` — Remove a transaction by `id`. No-op if absent.
- `suspend fun clearAccountLink(accountId: String)` — Drop the account link on every transaction that referenced a now-deleted F1 account — the transaction history is kept, only the dangling `TransactionEntity.accountId` is nulled.
- `suspend fun deleteAll()` — Clears every row. Called on logout via `StoreCacheManager.clearAll()` and the store's `deleteAll`.

```kotlin
data class CategorySpendRow(
```
Projection row for `TransactionDao.observeCategorySpend` — one category and its summed expense for the month. The `category` column is read through the ledger converter.

### `core/database/src/commonMain/kotlin/kpt/core/database/ledger/entity/BudgetEntity.kt`

```kotlin
data class BudgetEntity(
```
Persistent row for a monthly per-category spend limit (F2 budgets). Stored locally only. Mirrors `kpt.core.model.ledger.Budget`; mapping lives in `core/store/ledger/`.

<details><summary>Used in the template — <code>core/database/src/commonMain/kotlin/kpt/core/database/ledger/dao/BudgetDao.kt:34</code></summary>

```kotlin
    /** Observe a month's budgets. Emits on every change. */
    @Query("SELECT * FROM money_budgets WHERE yearMonth = :yearMonth ORDER BY category ASC")
    fun observeForMonth(yearMonth: String): Flow<List<BudgetEntity>>

    /** Observe a single budget by [id]. Emits `null` if it has been deleted. Backs the write store. */
    @Query("SELECT * FROM money_budgets WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<BudgetEntity?>
```

</details>

### `core/database/src/commonMain/kotlin/kpt/core/database/ledger/entity/TransactionEntity.kt`

```kotlin
data class TransactionEntity(
```
Persistent row for one ledger transaction (F2 Transactions & budgets). Stored locally only. Mirrors `kpt.core.model.ledger.Transaction`; mapping lives in `core/store/ledger/`.

<details><summary>Used in the template — <code>core/database/src/commonMain/kotlin/kpt/core/database/ledger/dao/TransactionDao.kt:35</code></summary>

```kotlin
    /** Observe a month's transactions, newest first. Emits on every change. */
    @Query("SELECT * FROM money_transactions WHERE yearMonth = :yearMonth ORDER BY occurredAtMs DESC, createdAtMs DESC")
    fun observeForMonth(yearMonth: String): Flow<List<TransactionEntity>>

    /** Observe a single transaction by [id]. Emits `null` if it has been deleted. */
    @Query("SELECT * FROM money_transactions WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<TransactionEntity?>
```

</details>

### `core/database/src/commonMain/kotlin/kpt/core/database/migrations/MigrationSpec8to10.kt`

```kotlin
class MigrationSpec8to10 : AutoMigrationSpec
```
Auto-migration spec for the demo showcase's v8 → v10 hop (collapsed from the never-shipped v8→9 + v9→10 path). Instructs Room to DROP the `samples` table that was present in v1–v8 and is no longer part of the schema.

### `core/database/src/commonMain/kotlin/kpt/core/database/money/converter/MoneyTypeConverters.kt`

```kotlin
class MoneyTypeConverters
```
Room 3 `ColumnTypeConverter` collection for the money-domain tables (`money_accounts`, `money_balance_snapshots`).

### `core/database/src/commonMain/kotlin/kpt/core/database/money/dao/AccountDao.kt`

```kotlin
interface AccountDao
```
Data-access object for the `money_accounts` table. Reads are reactive `Flow`s; writes are `suspend`. Standard Room 3 KMP shape.

<details><summary>Used in the template — <code>core/data/src/commonMain/kotlin/kpt/core/data/money/impl/AccountRepositoryImpl.kt:54</code></summary>

```kotlin
    @FromStore(AppStoreIds.Accounts) private val accountsStore: Store<Unit, List<Account>>,
    @FromStore(AppStoreIds.AccountsMutable) private val accountsWriteStore: MutableStore<String, Account>,
    private val accountDao: AccountDao,
    private val balanceSnapshotDao: BalanceSnapshotDao,
) : AccountRepository {

    override fun accountsStream(scope: CoroutineScope): ScreenDataStream<List<Account>> =
```

</details>

- `fun observeAll(): Flow<List<AccountEntity>>` — Observe all accounts, grouped by kind then name. Emits on every change.
- `fun observeById(id: String): Flow<AccountEntity?>` — Observe a single account by `id`. Emits `null` if it has been deleted.
- `suspend fun getById(id: String): AccountEntity?` — One-shot read for non-reactive callers (mappers, tests, migrations).
- `fun count(): Flow<Int>` — Reactive account count — used by the list header.
- `fun observeNetWorth(): Flow<Double>` — Reactive net worth: assets add their balance, liabilities (`LOAN`) subtract it. `COALESCE(..., 0.0)` keeps an empty table at zero rather than null.
- `fun observeTotalAssets(): Flow<Double>` — Reactive sum of asset balances (everything that is not a `LOAN`).
- `fun observeTotalLiabilities(): Flow<Double>` — Reactive sum of liability balances (`LOAN` kinds).
- `suspend fun upsert(entity: AccountEntity)` — Insert-or-replace. The `id` is the primary key, so re-saving overwrites.
- `suspend fun updateBalance(id: String, amount: Double, updatedAtMs: Long)` — Update just the balance of an account (used when a new snapshot is recorded). No-op if absent.
- `suspend fun deleteById(id: String)` — Remove an account by `id`. No-op if absent. Its snapshots are removed separately.
- `suspend fun deleteAll()` — Clears every row. Called on logout via `StoreCacheManager.clearAll()` and the store's `deleteAll`.

### `core/database/src/commonMain/kotlin/kpt/core/database/money/dao/BalanceSnapshotDao.kt`

```kotlin
interface BalanceSnapshotDao
```
Data-access object for the `money_balance_snapshots` table (append-only balance history). A single account's trend reads `observeForAccount` (newest first); the net-worth sparkline reads `observeAll` (oldest first, chronological).

<details><summary>Used in the template — <code>core/data/src/commonMain/kotlin/kpt/core/data/money/impl/AccountRepositoryImpl.kt:55</code></summary>

```kotlin
    @FromStore(AppStoreIds.AccountsMutable) private val accountsWriteStore: MutableStore<String, Account>,
    private val accountDao: AccountDao,
    private val balanceSnapshotDao: BalanceSnapshotDao,
) : AccountRepository {

    override fun accountsStream(scope: CoroutineScope): ScreenDataStream<List<Account>> =
        accountsStore.asScreenStream(
```

</details>

- `fun observeForAccount(accountId: String): Flow<List<BalanceSnapshotEntity>>` — Observe one account's snapshots, newest first — for the detail screen's history + trend.
- `fun observeAll(): Flow<List<BalanceSnapshotEntity>>` — Observe every snapshot, oldest first — the chronological series the net-worth sparkline folds.
- `suspend fun insert(entity: BalanceSnapshotEntity)` — Insert-or-replace a snapshot by its `BalanceSnapshotEntity.id`.
- `suspend fun deleteForAccount(accountId: String)` — Remove every snapshot of an account — called when the account is deleted.
- `suspend fun deleteAll()` — Clears every row. Called on logout via `StoreCacheManager.clearAll()` and the store's `deleteAll`.

### `core/database/src/commonMain/kotlin/kpt/core/database/money/entity/AccountEntity.kt`

```kotlin
data class AccountEntity(
```
Persistent row for a manual financial account. Mirrors `kpt.core.model.money.Account`; mapping lives in `core/store/money/`. Stored locally only — no remote sync.

<details><summary>Used in the template — <code>core/database/src/commonMain/kotlin/kpt/core/database/money/dao/AccountDao.kt:36</code></summary>

```kotlin
    /** Observe all accounts, grouped by kind then name. Emits on every change. */
    @Query("SELECT * FROM money_accounts ORDER BY kind ASC, name ASC")
    fun observeAll(): Flow<List<AccountEntity>>

    /** Observe a single account by [id]. Emits `null` if it has been deleted. */
    @Query("SELECT * FROM money_accounts WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<AccountEntity?>
```

</details>

### `core/database/src/commonMain/kotlin/kpt/core/database/money/entity/BalanceSnapshotEntity.kt`

```kotlin
data class BalanceSnapshotEntity(
```
Persistent row for one recorded balance of an `AccountEntity` at a point in time. Append-only history, stored locally only. Indexed by `accountId` so a single account's trend query and the deletion-on-account-removal are cheap.

<details><summary>Used in the template — <code>core/data/src/commonMain/kotlin/kpt/core/data/money/impl/AccountRepositoryImpl.kt:87</code></summary>

```kotlin

    override fun accountSnapshots(accountId: String): Flow<List<BalanceSnapshot>> =
        balanceSnapshotDao.observeForAccount(accountId).map { rows -> rows.map(BalanceSnapshotEntity::toDomain) }

    override fun netWorthTrend(): Flow<List<Double>> =
        combine(accountDao.observeAll(), balanceSnapshotDao.observeAll()) { accounts, snapshots ->
            // Sign per account: assets add, liabilities subtract. Snapshots arrive oldest-first, so
```

</details>

### `core/database/src/commonMain/kotlin/kpt/core/database/security/converter/SecurityTypeConverters.kt`

```kotlin
class SecurityTypeConverters
```
Room 3 `ColumnTypeConverter`s for the security tables (F9). `DocumentType` persists as its enum `name` (TEXT). Registered on `kpt.core.database.AppDatabase` via `@ColumnTypeConverters`.

### `core/database/src/commonMain/kotlin/kpt/core/database/security/dao/SecuritySettingsDao.kt`

```kotlin
interface SecuritySettingsDao
```
Room DAO for the single-row security settings (F9).

<details><summary>Used in the template — <code>core/data/src/commonMain/kotlin/kpt/core/data/security/impl/VaultRepositoryImpl.kt:54</code></summary>

```kotlin
    private val settingsWriteStore: MutableStore<String, SecuritySettings>,
    private val vaultDao: VaultDocumentDao,
    private val settingsDao: SecuritySettingsDao,
) : VaultRepository {

    override fun documents(scope: CoroutineScope): ScreenDataStream<List<VaultDocument>> =
        documentsStore.asScreenStream(
```

</details>

- `fun observe(): Flow<SecuritySettingsEntity?>` — The settings row, reactive; null until first written.
- `suspend fun upsert(settings: SecuritySettingsEntity)` — Insert or replace the settings row.
- `suspend fun clear()` — Wipe (data-wipe action + logout).

### `core/database/src/commonMain/kotlin/kpt/core/database/security/dao/VaultDocumentDao.kt`

```kotlin
interface VaultDocumentDao
```
Room DAO for the document vault (F9).

<details><summary>Used in the template — <code>core/data/src/commonMain/kotlin/kpt/core/data/security/impl/VaultRepositoryImpl.kt:53</code></summary>

```kotlin
    @FromStore(AppStoreIds.SecuritySettingsMutable)
    private val settingsWriteStore: MutableStore<String, SecuritySettings>,
    private val vaultDao: VaultDocumentDao,
    private val settingsDao: SecuritySettingsDao,
) : VaultRepository {

    override fun documents(scope: CoroutineScope): ScreenDataStream<List<VaultDocument>> =
```

</details>

- `fun observeAll(): Flow<List<VaultDocumentEntity>>` — All documents, newest first.
- `fun observeById(id: String): Flow<VaultDocumentEntity?>` — One document by id, reactive; null when absent.
- `suspend fun getAll(): List<VaultDocumentEntity>` — All documents, one-shot (the wipe action enumerates ids to clear through the write store).
- `suspend fun upsert(document: VaultDocumentEntity)` — Insert or replace a document.
- `suspend fun deleteById(id: String)` — Delete a document by id.
- `suspend fun clear()` — Wipe all documents (the data-wipe action + logout).

### `core/database/src/commonMain/kotlin/kpt/core/database/security/entity/SecuritySettingsEntity.kt`

```kotlin
data class SecuritySettingsEntity(
```
Single-row security-settings record (F9) — the net-new privacy flags. App-lock / biometric / auto-lock settings live in the app-lock feature's own store, not here (no duplication).

<details><summary>Used in the template — <code>core/database/src/commonMain/kotlin/kpt/core/database/security/dao/SecuritySettingsDao.kt:25</code></summary>

```kotlin
    /** The settings row, reactive; null until first written. */
    @Query("SELECT * FROM money_security_settings LIMIT 1")
    fun observe(): Flow<SecuritySettingsEntity?>

    /** Insert or replace the settings row. */
    @Upsert
    suspend fun upsert(settings: SecuritySettingsEntity)
```

</details>

### `core/database/src/commonMain/kotlin/kpt/core/database/security/entity/VaultDocumentEntity.kt`

```kotlin
data class VaultDocumentEntity(
```
Persistent row for a vault document's METADATA (F9). The demo keeps metadata only; a fork wires the secure-storage seam to keep the bytes. `type` uses the `kpt.core.database.security.converter.SecurityTypeConverters`.

<details><summary>Used in the template — <code>core/database/src/commonMain/kotlin/kpt/core/database/security/dao/VaultDocumentDao.kt:25</code></summary>

```kotlin
    /** All documents, newest first. */
    @Query("SELECT * FROM money_vault_documents ORDER BY addedAtMs DESC")
    fun observeAll(): Flow<List<VaultDocumentEntity>>

    /** One document by id, reactive; null when absent. */
    @Query("SELECT * FROM money_vault_documents WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<VaultDocumentEntity?>
```

</details>

### `core/database/src/commonMain/kotlin/kpt/core/database/subscriptions/converter/SubscriptionTypeConverters.kt`

```kotlin
class SubscriptionTypeConverters
```
Room 3 `ColumnTypeConverter`s for the subscriptions tables (F5). `SubscriptionKind` and `Cadence` each persist as their enum `name` (TEXT). Adding an enum entry is forward-compatible; a rename needs a data migration.

### `core/database/src/commonMain/kotlin/kpt/core/database/subscriptions/dao/SubscriptionDao.kt`

```kotlin
interface SubscriptionDao
```
Room DAO for subscriptions (F5). Reactive list + single reads; upsert + delete writes.

<details><summary>Used in the template — <code>core/data/src/commonMain/kotlin/kpt/core/data/subscriptions/impl/SubscriptionRepositoryImpl.kt:55</code></summary>

```kotlin
    @FromStore(AppStoreIds.SubscriptionPaymentsMutable)
    private val paymentsWriteStore: MutableStore<String, SubscriptionPayment>,
    private val subscriptionDao: SubscriptionDao,
    private val paymentDao: SubscriptionPaymentDao,
    private val accountRepository: AccountRepository,
) : SubscriptionRepository {
```

</details>

- `fun observeAll(): Flow<List<SubscriptionEntity>>` — All items, soonest-due first (the list buckets by due in-domain).
- `fun observeById(id: String): Flow<SubscriptionEntity?>` — One item by id, reactive; null when absent/deleted.
- `suspend fun getById(id: String): SubscriptionEntity?` — One item by id, one-shot (form hydrate + mark-paid advance read).
- `suspend fun upsert(subscription: SubscriptionEntity)` — Insert or replace an item.
- `suspend fun deleteById(id: String)` — Delete an item by id.
- `suspend fun clear()` — Wipe all items (logout / cache clear).

### `core/database/src/commonMain/kotlin/kpt/core/database/subscriptions/dao/SubscriptionPaymentDao.kt`

```kotlin
interface SubscriptionPaymentDao
```
Room DAO for subscription payments (F5). Per-item history + append-only inserts.

<details><summary>Used in the template — <code>core/data/src/commonMain/kotlin/kpt/core/data/subscriptions/impl/SubscriptionRepositoryImpl.kt:56</code></summary>

```kotlin
    private val paymentsWriteStore: MutableStore<String, SubscriptionPayment>,
    private val subscriptionDao: SubscriptionDao,
    private val paymentDao: SubscriptionPaymentDao,
    private val accountRepository: AccountRepository,
) : SubscriptionRepository {

    override fun subscriptions(scope: CoroutineScope): ScreenDataStream<List<Subscription>> =
```

</details>

- `fun observeForSubscription(subscriptionId: String): Flow<List<SubscriptionPaymentEntity>>` — Payments for one item, newest first.
- `fun observeAll(): Flow<List<SubscriptionPaymentEntity>>` — All payments, newest first (for the write store's reader contract).
- `suspend fun insert(payment: SubscriptionPaymentEntity)` — Insert a payment.
- `suspend fun deleteForSubscription(subscriptionId: String)` — Delete all payments for an item (when the item is deleted).
- `suspend fun clearAccountLink(accountId: String)` — Null out a deleted account's link on payments (keeps history, drops the seam).
- `suspend fun clear()` — Wipe all payments (logout / cache clear).

### `core/database/src/commonMain/kotlin/kpt/core/database/subscriptions/entity/SubscriptionEntity.kt`

```kotlin
data class SubscriptionEntity(
```
Persistent row for a recurring bill / subscription (F5). Stored locally only. Mirrors `kpt.core.model.subscriptions.Subscription`; mapping lives in `core/store/subscriptions/`.

<details><summary>Used in the template — <code>core/database/src/commonMain/kotlin/kpt/core/database/subscriptions/dao/SubscriptionDao.kt:25</code></summary>

```kotlin
    /** All items, soonest-due first (the list buckets by due in-domain). */
    @Query("SELECT * FROM money_subscriptions ORDER BY nextDueMs ASC")
    fun observeAll(): Flow<List<SubscriptionEntity>>

    /** One item by id, reactive; null when absent/deleted. */
    @Query("SELECT * FROM money_subscriptions WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<SubscriptionEntity?>
```

</details>

### `core/database/src/commonMain/kotlin/kpt/core/database/subscriptions/entity/SubscriptionPaymentEntity.kt`

```kotlin
data class SubscriptionPaymentEntity(
```
Persistent row for one payment toward a subscription (F5). Stored locally only. Mirrors `kpt.core.model.subscriptions.SubscriptionPayment`. The `subscriptionId` index keeps the per-item history read fast.

<details><summary>Used in the template — <code>core/database/src/commonMain/kotlin/kpt/core/database/subscriptions/dao/SubscriptionPaymentDao.kt:25</code></summary>

```kotlin
    /** Payments for one item, newest first. */
    @Query("SELECT * FROM money_subscription_payments WHERE subscriptionId = :subscriptionId ORDER BY paidAtMs DESC")
    fun observeForSubscription(subscriptionId: String): Flow<List<SubscriptionPaymentEntity>>

    /** All payments, newest first (for the write store's reader contract). */
    @Query("SELECT * FROM money_subscription_payments ORDER BY paidAtMs DESC")
    fun observeAll(): Flow<List<SubscriptionPaymentEntity>>
```

</details>

### `core/database/src/commonMain/kotlin/kpt/core/database/watchlist/dao/WatchlistDao.kt`

```kotlin
interface WatchlistDao
```
Data-access object for the `personal_watchlist` table. Reads are reactive `Flow`s; writes are `suspend`. Standard Room 3 KMP shape.

<details><summary>Used in the template — <code>core/data/src/commonMain/kotlin/kpt/core/data/watchlist/impl/WatchlistRepositoryImpl.kt:45</code></summary>

```kotlin
    @FromStore(AppStoreIds.Watchlist) private val watchlistStore: Store<Unit, List<WatchlistItem>>,
    @FromStore(AppStoreIds.WatchlistMutable) private val watchlistWriteStore: MutableStore<String, WatchlistItem>,
    private val dao: WatchlistDao,
) : WatchlistRepository {

    override fun watchlistStream(scope: CoroutineScope): ScreenDataStream<List<WatchlistItem>> =
        watchlistStore.asScreenStream(
```

</details>

- `fun observeAll(): Flow<List<WatchlistEntity>>` — Observe the full watchlist, ordered by addition time (newest first).
- `fun observeContains(coinId: String): Flow<Boolean>` — Reactive in-membership check for a given coin — emits whenever the watchlist changes.
- `fun observeById(coinId: String): Flow<WatchlistEntity?>` — Observe a single watchlist row by coin id — the per-item write store's SourceOfTruth reader.
- `suspend fun insert(entry: WatchlistEntity)` — Add a coin to the watchlist. If already present, replaces the row (no-op effectively).
- `suspend fun delete(coinId: String)` — Remove a coin from the watchlist. No-op if absent.
- `suspend fun deleteAll()` — Clear the whole watchlist — used by the Store's `deleteAll` (logout cache clear).

### `core/database/src/commonMain/kotlin/kpt/core/database/watchlist/entity/WatchlistEntity.kt`

```kotlin
data class WatchlistEntity(
```
Persistent row representing a coin in the user's personal watchlist. Local-only: no Store5 caching layer, no remote sync.

<details><summary>Used in the template — <code>core/data/src/commonTest/kotlin/kpt/core/data/watchlist/FakeWatchlistDao.kt:33</code></summary>

```kotlin
internal class FakeWatchlistDao : WatchlistDao {

    private val rows = MutableStateFlow<List<WatchlistEntity>>(emptyList())

    override fun observeAll(): Flow<List<WatchlistEntity>> =
        rows.map { list -> list.sortedByDescending { it.addedAtMs } }
```

</details>

---

_70 type(s), 188 function(s)/property(ies); 258 carry KDoc at source; 1 authored example(s); 62 live call site(s)._
<!-- api-docs:end -->
