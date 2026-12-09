# MoKat [Updated]
### Movie & TV Catalog
[![whoishusni](https://circleci.com/gh/whoishusni/MoKat.svg?style=svg)](https://circleci.com/gh/whoishusni/MoKat)

MoKat is a modern Android Movie & TV Catalog application powered by the TMDB API, built with **Jetpack Compose (Material 3)**, **Clean Architecture**, and a **Dynamic Feature** module in a **Cinematic Obsidian** dark theme.

## Features

- **Home Discovery (`MainActivity`)**
  - **Movies & TV Shows Switcher**: Toggle seamlessly between Movies and TV Series.
  - **Auto-Sliding Trending Hero Banner**: Featured top 5 trending titles that auto-advance every 1.5 seconds.
  - **Category Browsing**: *Popular*, *Now Playing / Airing Today*, *Top Rated*, and *Upcoming / On The Air*.
  - **Search & Filter**: Debounced search bar plus a `FilterBottomSheet` for sorting (*Popularity*, *Highest Rated*, *Newest*), filtering by dynamic TMDB genres, and release year.
  - **Pull-to-Refresh & Pagination**: Infinite-scroll grid with bottom loading indicator and offline Room fallback for Popular movies.
- **Rich Detail Screen (`DetailActivity`)**
  - Edge-to-edge backdrop, poster, rating badge, release date, runtime, genre chips, and overview.
  - **In-App Trailer Player**: Popup `WebView` YouTube player (displays *"Trailer Tidak Ditemukan"* when no trailer is available).
  - **Clickable Cast & Similar Titles**: Tap any cast member to view their profile, or tap similar titles to explore further.
  - **Share**: Share title, rating, and TMDB link via Android's share sheet.
- **Actor Profile (`ActorActivity`)**
  - Portrait, department badge, birthday/birthplace, expandable biography, and combined Movie & TV filmography.
- **Favorites (`:favorite` Dynamic Feature) & Watchlist (`WatchlistActivity`)**
  - Persistent encrypted local storage using **Room + SQLCipher**.
  - **Release Notifications**: `WorkManager` checks Watchlist items and notifies you when a watchlisted movie releases or a watchlisted TV series gets a new season.

## Modules

- `:app` — Presentation layer (`MainActivity`, `DetailActivity`, `ActorActivity`, `WatchlistActivity`, `WatchlistReleaseWorker`)
- `:core` — Domain models, use cases, repository, Retrofit API, Room + SQLCipher database, and shared Compose theme/components
- `:favorite` — Dynamic feature module (`FavoriteActivity`, `FavoriteViewModel`, `FavoriteModule`) accessed via `mokat://favorite`

## Tech Stack

- **Language & UI**: Kotlin `2.0.21`, Jetpack Compose (`compose-bom:2024.12.01`), Material 3
- **Build**: Gradle `8.11.1`, Android Gradle Plugin `8.7.3`, `compileSdk 36`, `targetSdk 36`, `minSdk 22`, Java 17
- **Architecture & DI**: Clean Architecture (UseCase / Repository / DataSource), Koin `3.5.6`
- **Networking & Images**: Retrofit `2.11.0`, OkHttp `4.12.0`, Chucker `4.0.0`, Coil Compose `2.7.0`
- **Persistence & Background**: Room `2.6.1`, SQLCipher `4.5.4`, WorkManager `2.10.0`

## Build & Run

```bash
# Run unit tests across :app, :core, and :favorite
./gradlew testDebugUnitTest

# Build debug APKs
./gradlew assembleDebug

# Install base + :favorite dynamic feature together on a connected device/emulator
./gradlew installDebug
```
