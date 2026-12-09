# Design Doc: Home Discovery & Rich Movie Detail Enhancement

**Date:** 2026-12-09
**Project:** MoKat (`:app`, `:core`, `:favorite`)

## 1. Intent & Why
MoKat currently displays a single static page of TMDB discover movies (fetched once when the local database is empty) and a basic detail screen with only poster, backdrop, title, rating, release date, overview, and favorite toggle. Users cannot search for movies, browse categories, refresh the list, load more pages, or inspect key movie details like genres, runtime, cast, and trailers.

Enhancing the Home and Detail screens makes MoKat a complete, usable movie catalog app while preserving its existing Clean Architecture (`:core` domain/data/UI components, `:app`, and `:favorite` dynamic feature).

## 2. Goals, Non-Goals, and Anti-Goals

### Goals
- **Home Discovery (#1):**
  - Category browsing via horizontal selectable chips/tabs: **Popular** (default), **Now Playing**, **Top Rated**, and **Upcoming**.
  - **Search** bar in the Home screen with debounced query input calling TMDB `/3/search/movie`.
  - **Pull-to-Refresh** (`PullToRefreshBox`) to reload the active category or search query from page 1.
  - **Pagination** (infinite scroll) loading subsequent pages as the user scrolls near the bottom of the grid, with a bottom loading indicator and end-of-list / retry handling.
- **Rich Movie Detail (#2):**
  - Fetch full movie details from TMDB `/3/movie/{movie_id}?append_to_response=credits,videos`.
  - Display **Genres** (chips/tags), **Runtime** (e.g. `2h 28m`), **Trailer** button (opens the first YouTube trailer/teaser via `ACTION_VIEW` Intent, disabled/hidden if none available), and horizontal **Cast** list (actor photo, name, character name).
  - Preserve immediate rendering of basic movie fields (`Movies` parcelable passed from list) while additional details load, with graceful fallback if offline or if detail fetch fails.
  - Preserve existing **Favorite** toggle backed by Room/SQLCipher so `:favorite` dynamic feature continues working seamlessly.

### Non-Goals
- Migrating `:favorite` dynamic feature to a single-module Compose Navigation graph (existing `mokat://favorite` deep link and `FavoriteActivity` remain intact).
- Offline caching of all categories, search results, paginated pages beyond page 1, or cast/video details.
- Embedded in-app YouTube video player (external YouTube/browser Intent is sufficient).
- Removing or changing the existing Room + SQLCipher favorite persistence.

### Anti-Goals
- Breaking the `:favorite` dynamic feature's ability to read/write favorites via `MoviesUseCase`.
- Blocking the Detail screen with a full-screen spinner when basic `Movies` data is already available from the Intent.
- Duplicating network/UI logic across `:app` and `:favorite`.

## 3. Constraints
- Multi-module structure: `:core` (domain, data, shared Compose theme & components), `:app` (Main & Detail), `:favorite` (dynamic-feature).
- Tech stack: Kotlin `2.0.21`, Jetpack Compose Material 3 (`compose-bom:2024.12.01`), Koin `3.5.6`, Retrofit `2.11.0`, Room `2.6.1` + SQLCipher `4.5.4`, Coil `2.7.0`.
- `minSdk 22`, `compileSdk 36`, `targetSdk 36`.
- Existing TMDB API key in `RemoteDataSource` continues to be used for TMDB v3 endpoints.

## 4. Approaches Considered

### Approach 1: Full Offline-First (Room + Paging 3 RemoteMediator)
Store all categories, remote keys, paginated items, and extended detail/cast tables in Room + SQLCipher using Paging 3.
- *Trade-off:* Full offline support for every tab and page, but requires major Room schema migrations, complex `RemoteMediator` logic per category, and high risk of regressions in SQLCipher and `:favorite`.

### Approach 2: Hybrid — Room for Offline Cache & Favorites, Direct Flow for Categories, Search, Pagination & Extended Detail *(Chosen)*
Keep Room/SQLCipher for initial offline movie cache and **Favorites**. Use direct `Flow` calls from `ApiService` -> `RemoteDataSource` -> `MoviesRepository` -> `MoviesUseCase` -> ViewModels for category switching, search, pull-to-refresh, page-based pagination, and `movie/{id}?append_to_response=credits,videos`.
- *Trade-off:* Search, pagination, and extended detail (cast/trailer/genres/runtime) require internet connectivity, while Favorites and initial cached movies work offline. Much cleaner, faster to implement, and zero risk to `:favorite`.

## 5. Architecture & Data Flow

### Core Data & Domain (`:core`)
1. **API (`ApiService`)**:
   - `GET 3/movie/{category}` (`popular`, `now_playing`, `top_rated`, `upcoming`) with `@Query("api_key")`, `@Query("language")`, `@Query("page")`.
   - `GET 3/search/movie` with `@Query("api_key")`, `@Query("language")`, `@Query("query")`, `@Query("page")`.
   - `GET 3/movie/{movie_id}` with `@Query("api_key")`, `@Query("language")`, `@Query("append_to_response") = "credits,videos"`.
2. **Response & Domain Models**:
   - `MovieCategory` enum (`POPULAR`, `NOW_PLAYING`, `TOP_RATED`, `UPCOMING`) with display label and API path.
   - `MovieDetail` domain model containing `runtime: Int?`, `genres: List<String>`, `cast: List<CastMember>` (`id`, `name`, `character`, `profilePath`), and `trailerKey: String?` (first YouTube `Trailer` or `Teaser` from `videos.results`).
   - `PaginatedMovies` (or `page`, `totalPages`, `movies: List<Movies>`) so ViewModel knows whether more pages exist.
3. **Repository & UseCase**:
   - Keep `getFavoriteMovies()` unchanged for `:favorite`.
   - Update `setFavoriteMovies()` to **upsert** (`insertOrUpdate` / `OnConflictStrategy.REPLACE`) so movies from Categories, Search, and Page 2+ are persisted even if not previously cached in Room.
   - Add `isMovieFavorite(movieId: Int): Flow<Boolean>` (and `getCachedHomeMovies(): Flow<List<Movies>>` reading `WHERE isCachedHome = 1` without triggering a network call).
   - Add `getMoviesByCategory(category: MovieCategory, page: Int): Flow<Resources<PaginatedMovies>>` (when `category == POPULAR && page == 1`, also caches results to Room with `isCachedHome = true` while preserving existing `isFavorite` flags).
   - Add `searchMovies(query: String, page: Int): Flow<Resources<PaginatedMovies>>`.
   - Add `getMovieDetail(movieId: Int): Flow<Resources<MovieDetail>>`.
4. **Database Migration (`MoviesDatabase`)** *(Builder-check call)*:
   - Bump `MoviesDatabase` from `version = 1` to `version = 2` and add `isCachedHome: Boolean` column to `MoviesEntity` with an explicit `Migration(1, 2)` (`ALTER TABLE movies ADD COLUMN isCachedHome INTEGER NOT NULL DEFAULT 1`) so existing user favorites are preserved.

### Home Screen (`:app` — `MainViewModel` & `MainScreen`)
- **State (`MainUiState`)**:
  - `selectedCategory: MovieCategory` (default `POPULAR`)
  - `searchQuery: String`
  - `movies: List<Movies>`
  - `currentPage: Int`, `totalPages: Int`
  - `isLoading: Boolean`, `isRefreshing: Boolean`, `isLoadingMore: Boolean`
  - `errorMessage: String?`
- **Behavior**:
  - Search bar at top (below `TopAppBar`); typing updates `searchQuery` and triggers debounced search from page 1. Clearing search returns to `selectedCategory` from page 1.
  - Category chips row (`LazyRow` of `FilterChip`) visible when `searchQuery` is blank.
  - `PullToRefreshBox` wrapping `MoviesGrid` triggers page 1 reload.
  - Scroll listener (`LazyGridState`) triggers `loadNextPage()` when near the end of the list and `currentPage < totalPages && !isLoadingMore`.
  - If initial network load fails on `POPULAR` page 1 and no movies are loaded yet, fall back to `getCachedHomeMovies()` from Room if non-empty (without triggering a second network call).

### Detail Screen (`:app` — `DetailMoviesViewModel` & `DetailScreen`)
- Receives `Movies` via Intent (renders backdrop, poster, title, rating, release date, overview immediately).
- `DetailMoviesViewModel` observes `isMovieFavorite(movie.id)` from Room so the favorite toggle always reflects the true persisted state (even when opened from Search or Categories).
- `DetailMoviesViewModel.loadMovieDetail(movie.id)` fetches `MovieDetail` as `StateFlow<Resources<MovieDetail>>`.
- Renders:
  - Runtime badge (e.g., `2h 28m`) next to rating/release date when available.
  - Genre `AssistChip` / `SuggestionChip` row below header.
  - "Watch Trailer" `Button` / `OutlinedButton` when `trailerKey != null`, launching `https://www.youtube.com/watch?v=$trailerKey` via `Intent.ACTION_VIEW`.
  - Horizontal `LazyRow` of `CastMember` cards (circular/rounded profile image via `MovieImage`, actor name, character name) below Overview.
  - Non-blocking loading indicator or silent fallback if offline/error on extended details.

## 6. Left to the Builder
- Exact Compose spacing, typography sizes, and chip styling within `MoKatTheme`.
- Search debounce duration (e.g., 400ms).
- Exact pagination scroll threshold (e.g., within 4 items of the end).
- Unit test coverage for new mapper/ViewModel/repository methods.
