# Design Doc: Phase A — Detail Exploration (Actor Profile, Similar Movies, Share)

**Date:** 2026-12-09
**Project:** MoKat (`:app`, `:core`, `:favorite`)

## 1. Intent & Why
MoKat's `DetailScreen` currently displays movie metadata, trailer, overview, and cast, but stops there: users cannot tap a cast member to see their biography and other movies, cannot discover similar movies from a film they like, and cannot share a movie with friends. Phase A turns `DetailScreen` into a true exploration hub while keeping the **Cinematic Obsidian** visual language intact.

## 2. Goals, Non-Goals, and Anti-Goals

### Goals
- **Similar Movies on DetailScreen**:
  - Extend `getMovieDetail` (`append_to_response=credits,videos,similar`) to parse `similar.results` into `List<Movies>` on `MovieDetail`.
  - Render a horizontal **Similar Movies** carousel below **Cast** using `MovieItemCard`-style cards (`136.dp` wide, `14.dp` radius, `#262B36` border, bottom gradient scrim, title, amber star rating).
  - Tapping any similar movie opens `DetailActivity` for that movie.
- **Share Movie**:
  - Add a floating circular **Share** icon button in `DetailScreen`'s top overlay bar (alongside Favorite).
  - Launches Android `Intent.ACTION_SEND` (`text/plain`) with movie title, rating, and TMDB URL (`https://www.themoviedb.org/movie/{id}`).
- **Actor Profile & Filmography (`ActorActivity` / `ActorScreen`)**:
  - Clicking any `CastCard` on `DetailScreen` opens `ActorActivity` passing `personId`, `name`, and `profilePath`.
  - Fetches TMDB `/3/person/{person_id}?append_to_response=movie_credits` to display:
    - Circular/rounded portrait, name, known-for department, birthday & birthplace (when available), expandable/full biography, and a **Known For / Filmography** grid/row of movies (`Movies` items) clickable to `DetailActivity`.
  - Inherits **Cinematic Obsidian** (`#0D0F14` background, `#171A21` surface, `#262B36` border, `#F5A623` accent, edge-to-edge).

### Non-Goals
- Offline caching of actor profiles or similar movies in Room.
- TV series credits (deferred to Phase B when TV Series support is added).
- Custom in-app share sheet (use system `Intent.createChooser`).

### Anti-Goals
- Making a separate extra network request for similar movies when `append_to_response=credits,videos,similar` handles it in one call.
- Breaking existing `DetailActivity` Favorite sync or `:favorite` module.

## 3. Constraints
- Tech stack: Kotlin `2.0.21`, Jetpack Compose Material 3, Koin `3.5.6`, Retrofit `2.11.0`, Coil `2.7.0`.
- `minSdk 22`, `compileSdk 36`, `targetSdk 36`.
- Consistent **Cinematic Obsidian** palette (`#0D0F14`, `#171A21`, `#262B36`, `#F5A623`).

## 4. Approaches Considered
- **Option 1 (Chosen): Extend `MovieDetail` + add `ActorDetail` direct Flow**: Add `similar` to `append_to_response` in `getMovieDetail` and add `/3/person/{person_id}?append_to_response=movie_credits` in `ApiService` -> `RemoteDataSource` -> `MoviesRepository` -> `MoviesUseCase` -> `ActorViewModel`. Zero Room changes needed.
- **Option 2: Cache actors & similar movies in Room**: Overkill for exploratory browsing and adds unnecessary Room migrations.

## 5. Architecture & Data Flow
1. **API & Models (`:core`)**:
   - `ApiService.getMovieDetail`: change default `appendToResponse` to `"credits,videos,similar"`.
   - `MovieDetailResponse`: add `similar: MovieResponse? = null`; `MovieDetail` adds `similarMovies: List<Movies> = emptyList()`.
   - `ApiService.getActorDetail(personId, apiKey, language, appendToResponse = "movie_credits")`: returns `ActorDetailResponse` (`id`, `name`, `biography`, `birthday`, `placeOfBirth`, `knownForDepartment`, `profilePath`, `movieCredits`).
   - `ActorDetail` domain model (`id`, `name`, `biography`, `birthday`, `placeOfBirth`, `knownForDepartment`, `profilePath`, `movies: List<Movies>`).
2. **UI (`:app`)**:
   - `DetailScreen`: Share button in top bar, `CastCard` clickable (`onCastClick: (CastMember) -> Unit`), `Similar Movies` `LazyRow` below `Cast` (`onMovieClick: (Movies) -> Unit`).
   - `ActorActivity` + `ActorViewModel` (registered in `AppModule.kt` and `AndroidManifest.xml` with `exported="false"`).

## 6. Left to the Builder
- Biography collapse/expand behavior if text is very long.
- Exact sorting/deduplication of `movieCredits.cast` (e.g., `distinctBy { it.id }` sorted by popularity or vote average).
- Unit tests for `DataMapper` (`similarMovies` and `mapActorResponseToDomain`).
