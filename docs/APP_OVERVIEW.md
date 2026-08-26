# App Overview

PodTV is a native Android TV podcast player. It is built for remote-control navigation, large-screen readability, and uninterrupted playback while browsing.

## Main Capabilities

- Home, Explore, Search, Subscriptions, Following, Downloads, History, Listening, and Settings.
- Podcast detail with follow/unfollow, episode list, and episode search.
- Episode detail with playback, progress, chapters, downloads, and queue actions.
- Global mini player fixed at the bottom while audio is active.
- Now Playing screen with artwork, progress, play/pause, seek jumps, speed, and chapters.
- Local persistence for followed podcasts, episodes, progress, history, downloads, and queue state.

## Data Sources

The current MVP does not require API keys.

| Need | Source | API key |
|---|---|---|
| Search | iTunes Search API | No |
| Trends and categories | Apple top charts RSS JSON | No |
| Feed URL resolution | Apple lookup | No |
| Episodes | Direct podcast RSS | No |
| Audio | RSS `enclosure.url` | No |
| Chapters | RSS `podcast:chapters` | No |

More detail: [DATA_SOURCES.md](DATA_SOURCES.md).

## Technical Architecture

```text
Android TV Launcher
  -> MainActivity
  -> PodTvTheme
  -> PodTvApp
  -> AppShell
  -> AppNavHost

External sources
  -> iTunes Search API
  -> Apple top charts RSS JSON
  -> Apple lookup
  -> Direct podcast RSS feed
  -> podcast:chapters JSON when available

Local data
  -> Room: podcasts, episodes, downloads
  -> DataStore: theme, onboarding, seek preferences
  -> WorkManager: periodic feed refresh

Audio
  -> PlayerHolder
  -> MediaController
  -> PlaybackService
  -> MediaSession + ExoPlayer
```

## Stack

- Kotlin `2.3.10`
- Android Gradle Plugin `9.3.1`
- Gradle wrapper `9.5`
- Compose BOM `2026.06.01`
- Compose for TV: `androidx.tv:tv-material:1.1.0`, `tv-foundation:1.0.0`
- Navigation Compose
- Room `2.8.4`
- WorkManager `2.11.2`
- Media3 `1.11.0`
- Coil 3
- OkHttp

Android config:

- `applicationId`: `com.podtvcast.app`
- `minSdk`: 26
- `compileSdk`: 37
- `targetSdk`: 37
- `versionName`: `1.0.12`

## Repository Structure

```text
.
|-- app/                         # Main Android app
|   `-- src/main/java/com/podtvcast/app/
|       |-- data/                # APIs, RSS, DataStore, refresh
|       |-- data/db/             # Room entities, DAOs, database
|       |-- playback/            # Media3 player/session integration
|       |-- ui/                  # Compose for TV screens
|       `-- work/                # WorkManager refresh worker
|-- docs/                        # Setup, emulator, data, release, product docs
|-- docs/assets/                 # App icon, feature graphic, TV banner, screenshots
|-- scripts/                     # Build, tests, emulator, Android env
|-- gradle/libs.versions.toml    # Version catalog
|-- build.gradle.kts
|-- settings.gradle.kts
|-- README.md
`-- README_es.md
```

## Runtime Flow

1. Android launches `com.podtvcast.app/.MainActivity` from the normal launcher or Android TV `LEANBACK_LAUNCHER`.
2. `MainActivity` loads theme preferences from DataStore.
3. `PodTvTheme` applies the selected theme.
4. `PodTvApp` creates the `NavController` and mounts `AppShell`.
5. `AppNavHost` starts on Home.
6. Playback requests go through `PlayerHolder`, `PlaybackService`, Media3, and ExoPlayer.

Key product and UX decisions live in [PRODUCT_DESIGN/README.md](PRODUCT_DESIGN/README.md).
