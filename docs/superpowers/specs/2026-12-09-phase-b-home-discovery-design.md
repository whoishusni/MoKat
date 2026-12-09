# Design Doc: Phase B — Home Content Discovery (Trending Banner, Filters, Movies/TV Switcher)

**Date:** 2026-12-09
**Project:** MoKat (`:app`, `:core`, `:favorite`)

## 1. Intent & Why
MoKat's Home screen currently supports only movies across 4 fixed categories and text search. Users cannot browse TV series, see a featured trending spotlight at the top of the feed, or filter/sort by genre, release year, and rating. Phase B adds these discovery capabilities while keeping **Cinematic Obsidian** (`#0D0F14`, `#171A21`, `#262B36`, `#F5A623`) cohesive.

## 2. Goals, Non-Goals, and Anti-Goals

### Goals
- **Movies / TV Shows Switcher**:
  - Compact segmented pill toggle (`Movies` | `TV Shows`) in `MainScreen` above/beside category chips.
  - Adapts categories, search (`/3/search/movie` vs `/3/search/tv`), trending, discover filters, and `DetailActivity` (`/3/movie/{id}` vs `/3/tv/{id}`).
  - Add `mediaType: MediaType = MediaType.MOVIE` to `Movies` domain model & `MoviesEntity` (Room `version = 3` with `MIGRATION_2_3` recreating `movies` table with composite `PRIMARY KEY(id, mediaType)` so Movie IDs and TV Show IDs never collide).
  - `MovieCategory` maps cleanly to both media types (`Popular` -> `popular`, `Now Playing` / `Airing Today` -> `now_playing` / `airing_today`, `Top Rated` -> `top_rated`, `Upcoming` / `On The Air` -> `upcoming` / `on_the_air`).
- **Trending Hero Banner**:
  - Featured horizontal `HorizontalPager` (top 5 trending items from `/3/trending/{movie|tv}/day`) displayed as the first full-span item in `MoviesGrid` when `searchQuery` is blank and no filter is active.
  - Shows backdrop image, gradient scrim, `TRENDING` amber badge, title, rating, and tap-to-open `DetailActivity`.
- **Genre / Year / Sort Filter Sheet**:
  - Filter icon button next to the search bar (shows an amber dot when any non-default filter is active).
  - `ModalBottomSheet` (`#171A21`) with:
    - **Sort By** chips: *Popularity*, *Highest Rated*, *Newest*.
    - **Genre** chips: *All* + genres fetched from `/3/genre/{movie|tv}/list`.
    - **Year** chips: *All*, `2026`, `2025`, `2024`, `2023`, `2022`.
    - **Reset** & **Apply** buttons.
  - When active, queries `/3/discover/{movie|tv}` with `sort_by`, `with_genres`, and `primary_release_year` / `first_air_date_year` (with pagination!).
  - **Interaction rules** *(Builder-check calls)*: Applying a filter clears `searchQuery`; typing a search query resets active `filter`; switching `MediaType` resets `filter` and reloads genres for the selected media type.
- **Actor Filmography (`combined_credits`)** *(Builder-check call)*:
  - Update `getActorDetail` to `append_to_response=combined_credits` so actors display both Movie and TV credits with the proper `MediaType`.

### Non-Goals
- Separate Episode/Season breakdown screen for TV shows (Detail shows TV overview, episode runtime, genres, trailer, cast, and similar TV shows).
- Offline caching of TV series, trending, or filtered discover pages.

### Anti-Goals
- Breaking existing Room favorites (`MIGRATION_2_3` preserves all existing rows as `MOVIE`).
- Nested scrollable vertical lists (the Trending Hero Banner is a `GridItemSpan(maxLineSpan)` item inside `MoviesGrid` so the whole feed scrolls smoothly together).

## 3. Architecture & Data Flow
1. **Core Models & API (`:core`)**:
   - `enum class MediaType(val path: String, val label: String) { MOVIE("movie", "Movies"), TV("tv", "TV Shows") }`
   - `data class Genre(val id: Int, val name: String)`
   - `data class MovieFilter(val sortBy: SortOption = SortOption.POPULARITY, val genreId: Int? = null, val year: Int? = null)`
   - `MoviesItem` handles TV fields (`name` fallback for `title`, `first_air_date` fallback for `release_date`) and `MovieDetailResponse` handles TV fields (`episode_run_time`, `number_of_seasons`) cleanly!
   - `ApiService` adds `getTrending`, `getGenres`, `discoverMedia`, `getTvByCategory`, `searchTv`, `getTvDetail`.
2. **UI (`:app`)**:
   - `MainUiState` adds `mediaType`, `trending: List<Movies>`, `genres: List<Genre>`, `filter: MovieFilter`, `isFilterSheetOpen: Boolean`.
   - `MainScreen` renders Search + Filter button, `MediaType` segmented pills, `Category` chips (hidden when filter/search active, or filter badge shown), `MoviesGrid` with `TrendingHeroPager` as header item.
