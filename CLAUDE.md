# Cinema

Demo Android app (Kotlin, Compose, Hilt, Room, Paging, Navigation 3). Docs: `README.md`.

## Commands

- Build: `./gradlew assembleDebug`
- Unit tests: `./gradlew testDebugUnitTest`
- Do not run the app or an emulator unless asked.

## Layout

`app/src/main/java/com/sharmadhiraj/cinema/`: `data/` (API, paging, Room, repository), `model/`,
`di/`, `ui/<screen>/` (screen + ViewModel), `ui/components/`, `ui/theme/`.

## Rules

- Keep it a small, readable demo. Every library must earn its place in the README table.
- User-facing text goes in `strings.xml`.
- ViewModels depend on the `MovieRepository` interface, never on Retrofit or Room directly.
- Versions live only in `gradle/libs.versions.toml`.
- The TMDB key comes from `local.properties` (`TMDB_API_KEY`). Never commit it.
- Minimal code, clear names, few comments.
