# Cinema

A small movie browser that shows the modern Android stack in one readable app. Data
from [TMDB](https://www.themoviedb.org/).

- **Movies**: Popular and Top rated tabs, search, endless scrolling.
- **Detail**: backdrop, rating, genres, overview, cast, favorite toggle.
- **Favorites**: saved on the device, available offline.

## Screenshots

<p>
  <img src="docs/screenshots/movies.png" width="240" alt="Movies list">
  <img src="docs/screenshots/detail.png" width="240" alt="Movie detail">
  <img src="docs/screenshots/favorites.png" width="240" alt="Favorites">
</p>

## What it demonstrates

| Topic                | Used here                                                |
|----------------------|----------------------------------------------------------|
| UI                   | Jetpack Compose, Material 3, dynamic color, edge-to-edge |
| Navigation           | Navigation 3 (back stack you own, saved across restarts) |
| State                | ViewModel + StateFlow, lifecycle-aware collection        |
| Architecture         | MVVM, repository, unidirectional data flow               |
| Dependency injection | Hilt (including an assisted ViewModel)                   |
| Network              | Retrofit + OkHttp + kotlinx.serialization                |
| Paging               | Paging 3 with Compose                                    |
| Local storage        | Room (favorites)                                         |
| Images               | Coil 3                                                   |
| Concurrency          | Kotlin coroutines and Flow                               |
| Build                | Version catalog, KSP, Kotlin 2.x                         |
| Testing              | Unit tests (ViewModel, mapping), Compose UI test         |

## Architecture

```
Compose screen  <--  ViewModel  <--  MovieRepository  <--  TMDB API (Retrofit)
   (ui/)         StateFlow/Paging     (interface)       <--  Room (favorites)
```

- **One-way data flow**: screens render state and send events up; ViewModels expose `StateFlow` and
  `PagingData`.
- **Repository interface**: ViewModels depend on `MovieRepository` only, so tests use a fake and
  never
  touch Retrofit or Room.
- **Browse and search**: a `PagingSource` loads TMDB pages on demand. Category and (debounced)
  search
  query changes restart the pager with `flatMapLatest`.
- **Favorites**: Room is the source of truth. The list and the heart state are `Flow`s, so every
  screen
  updates by itself and works offline.
- **Navigation**: Navigation 3 with a plain back stack list in `CinemaNavigation.kt`.
- **DI**: Hilt provides the API, database and repository, and the detail ViewModel takes the movie
  id
  through assisted injection.

## Structure

```
data/    TMDB API, paging source, Room, repository
model/   Plain app models
di/      Hilt modules
ui/      One package per screen (home, detail, favorites), shared components, theme
```

## Build

Requires Android Studio (or JDK 17+ and the Android SDK).

1. Get a free API key at [themoviedb.org/settings/api](https://www.themoviedb.org/settings/api).
2. Add it to `local.properties` (this file is git-ignored):

   ```
   TMDB_API_KEY=your_key_here
   ```

3. Build and test:

   ```
   ./gradlew assembleDebug
   ./gradlew testDebugUnitTest
   ./gradlew connectedDebugAndroidTest   # needs a device or emulator
   ```
