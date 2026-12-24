# Consuming `core/data` in a feature

> The repository layer — the ONLY seam a ViewModel talks to. It wraps a `core/store` `Store` into a
> `ScreenDataStream` (the screen read contract) and exposes suspend mutators for writes. Features
> NEVER touch `Store`, DAOs, or APIs directly; they inject a repository interface.

## Call sequence

1. **Declare the repository interface** with:
   - `fun <name>Stream(scope: CoroutineScope): ScreenDataStream<T>` — the reactive read the screen binds to.
   - `fun <name>DetailStream(id: String, scope: CoroutineScope): ScreenDataStream<T>` for detail/projection screens.
   - `suspend fun upsert(...)` / `suspend fun delete(id)` for writes (offline/mutable archetypes).
   - **No plain `Flow<…>` read beside the streams.** A derived total (`sum of monthly EMI`) is a
     `mapContent` over the list stream in the ViewModel, not a second DAO query over the same rows —
     two read paths over one table can disagree (the S5-2 split-read defect; `vm-stream-idiom.sh` VS-4
     warns). The only sanctioned raw `Flow` is one a NON-screen consumer needs (a widget, a worker),
     marked `// raw-flow: <reason>` on the line above.
   Mirror `LoanRepository` (offline) or `CryptoRepository` (network+cache, paging via `PagingScreenStream`).
2. **Implement it** (`impl/<Name>RepositoryImpl`): inject the `Store` from `core/store`
   (`Store<Key, Domain>` via its generated qualifier) and build the read stream with
   `store.asScreenStream(key, cacheKey = AppCacheKeys.X.LIST, scope)` / `store.asPagingScreenStream(...)`.
   Writes go THROUGH the store — `MutationGateway` / `store.write(...)` for mutable, the offline
   `MutableStore`'s write for local-only — a repository never calls a DAO write directly.
3. **Annotate the impl `@RepositoryBinding`** — `data-ksp` generates the Koin binding into
   `GeneratedRepositoryBindings`; a hand-written `single<YourRepository>` in `RepositoryModule` breaks
   the template sync (that file is template-owned and carries zero domain imports by design).
4. **The ViewModel injects the interface and EXPOSES the stream** —
   `val items: ScreenDataStream<Ui> = repo.<name>Stream(viewModelScope).mapContent { … }` — and the
   screen renders it with `ScreenContent(stream = viewModel.items)`. Never `.state…stateIn(…)` into a
   `StateFlow<ScreenState<…>>`, never `.state.onEach { updateState { … } }` (`vm-stream-idiom.sh` VS-1..3).

## Notes

- The `ScreenDataStream` (from `core-base/store`) carries `ScreenState.{Loading,Content,Empty,Error,NoNetwork,Unauthenticated}`
  plus `freshness` and `refresh()`/`retry()`, so the screen never hand-folds a nullable `Flow` and never hand-wires retry.
- Derive WITHOUT leaving the stream: `mapContent` / `combineContent` / `emptyIfContent` / `mapError` /
  `loadOnce()` on a stream; `combineScreenStreams(a, b)` for fan-in; `keyFlow.switchScreenStream { … }`
  for a dynamic key; `flow.asLocalScreenDataStream()` for a non-store local source.
- `UserDataRepository` is the reactive user/session read; `RepositoryModule` only `includes(GeneratedRepositoryBindings)` plus infrastructure singles.

Canonical example: feature/loans (`LoanRepository` offline read + write), feature/crypto (`CryptoRepository` network+cache).

Symbols: LoanRepository, CryptoRepository, WatchlistRepository, UserDataRepository, RepositoryModule
