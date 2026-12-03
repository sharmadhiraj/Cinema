# Cinema

A small movie browser that shows the modern Android stack in one readable app. Data from [TMDB](https://www.themoviedb.org/).

- **Movies**: Popular and Top rated tabs, search, endless scrolling.
- **Detail**: backdrop, rating, genres, overview, cast, favorite toggle.
- **Favorites**: saved on the device, available offline.

## What it demonstrates

| Topic              | Used here                                                  |
|--------------------|------------------------------------------------------------|
| UI                 | Jetpack Compose, Material 3, dynamic color, edge-to-edge   |
| Navigation         | Navigation 3 (back stack you own, saved across restarts)   |
| State              | ViewModel + StateFlow, lifecycle-aware collection          |
| Architecture       | MVVM, repository, unidirectional data flow                 |
| Dependency injection | Hilt (including an assisted ViewModel)                   |
| Network            | Retrofit + OkHttp + kotlinx.serialization                  |
| Paging             | Paging 3 with Compose                                      |
| Local storage      | Room (favorites)                                           |
| Images             | Coil 3                                                     |
| Concurrency        | Kotlin coroutines and Flow                                 |
| Build              | Version catalog, KSP, Kotlin 2.x                           |
| Testing            | Unit tests (ViewModel, mapping), Compose UI test           |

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
