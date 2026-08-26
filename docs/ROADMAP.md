# Roadmap — Podcast app for Android TV (pod-tv-cast)

Status log kept as we chat; decisions are recorded here so a future session (or
another agent) can resume without re-deriving them.

## Decided

- **Platform**: Android TV / Google TV, native **Kotlin + Compose for TV** (Leanback deprecated).
- **Toolchain (Phase 0)**: DONE — see `ENVIRONMENT.md` + `EMULATOR.md` + `scripts/`.
  - Java 21 (Zulu) per-session via `scripts/android-env.sh`; Java 8 stays system default.
  - SDK + AVDs via `scripts/android-env.sh`; emulator runs as launchd service `com.podtvcast.tvemu`.
  - TV emulator: AVD `tv_1080p` (android-36 android-tv arm64), setup wizard skipped, keyboard nav.
- **Versions**: bump to Compose for TV stack — AGP 9.3.1, Gradle 9.5+, Kotlin 2.3.21
  (NOT 2.4.x — KSP tops at 2.3.11 for Room), `androidx.tv:tv-material:1.1.0`,
  `androidx.tv:tv-foundation:1.0.0`, Media3 1.11.0. (Note: no `tv-material3` artifact.)
- **Data sources**: validated — see `DATA_SOURCES.md`. Search = iTunes Search API with
  Podcast Index no-key fallback; Recommended = Apple top charts + lookup;
  Episodes = direct RSS parsing; $0 / no API keys for MVP.
- **Languages**: **multi-language** — es, en, fr, pt, zh, ja (strings resources).
  **Default = device/Google TV locale at first run**; fallback to English when the
  device language is not in the list.
- **Structure**: single module `:app`; `minSdk 26`, `compileSdk 36`, `targetSdk 37`.
- **Process**: phased work as we chat; each phase recorded here + docs updated.

## Phases

| Phase | Scope | Status |
|---|---|---|
| 0. Toolchain | env, emulator, docs, scripts | ✅ DONE |
| 1. Scaffold | Gradle + version catalog, `:app`, Compose TV, dark theme, navigation shell, TV manifest (banner + LEANBACK_LAUNCHER) | ⏳ next |
| 2. Data | Room (`Podcast`,`Episode`), iTunes search + fallback, RSS parser, WorkManager refresh | pending |
| 3. Playback | Media3 `PlaybackService`, Now Playing (artwork, progress, speed), resume, background audio | pending |
| 4. UI complete | Home rows, podcast detail, episode list, search (on-screen keyboard + voice), continue-listening | pending |
| 5. Polish | icons/banner, empty states, i18n QA, performance, sideload APK | pending |
| 6. Roadmap items | see MVP decisions below → future phases | pending |

## MVP decisions (answered 2026-08-07, multiple-choice questionnaire)

| Feature | Decision |
|---|---|
| Continue listening + Up Next queue | ✅ **MVP** |
| Playback speed (0.8x–2x) | ✅ **MVP** |
| Chapters (podcast:chapters) | ✅ **MVP** (user choice) |
| Top charts + categories in-app (discovery) | ✅ **MVP** |
| Manual subscribe by feed URL | ✅ **MVP** |
| Voice search (Google Assistant) | ✅ **MVP** (user choice) |
| Offline downloads | ⏳ **Roadmap** |
| OPML import/export | ⏳ **Roadmap** (user choice) |
| New-episode notifications (FCM) | ⏳ **Roadmap** |
| Account sync across devices | ⏳ **Roadmap** |

## Updated phase plan (after MVP scope)

| Phase | Scope | Status |
|---|---|---|
| 0. Toolchain | env, emulator, docs, scripts | ✅ DONE |
| 1. Scaffold | Gradle + version catalog, `:app`, Compose TV, **dark/light theme + toggle (DataStore)**, navigation shell, TV manifest | ✅ DONE (2026-08-07, build+emulator verified) |
| 1b. Onboarding | **First-launch wizard**: pick genres (verified Apple genre ids) → real top-charts suggestions (network, Coil artwork) → follow → start. Persisted (onboarding_complete, selected_genres, followed_podcasts) | ✅ DONE (2026-08-07, verified on emulator) |
| 1c. Wizard UX | **Infinite scroll pagination** (8/request, cap 40, spinner footer), **Skip** + **Search** buttons, state survives Search→BACK (rememberSaveable), initial-focus fixes (FocusRequester, disabled button canFocus=false) | ✅ DONE (2026-08-07, verified on emulator) |
| 2. Data | Room, iTunes search + Podcast Index fallback, RSS parser, WorkManager refresh | ✅ DONE — Room ✅, lookup→subscribe ✅, Library ✅, RSS parser + episode list ✅, **search (keyboard + results + subscribe) ✅ verified**, **WorkManager 15min refresh ✅**, retry 1s ✅, wizard country filter ✅ |
| 2c. Global nav | **TopNavBar on every screen** (Volver + Inicio/Buscar/Biblioteca/Ajustes, current highlighted); removed Home's redundant nav row; **Follow/Unfollow button** on podcast detail (verified: toggle + removal from Library + back) | ✅ DONE (2026-08-07) |
| 2d. Home | **Home = latest episodes of subscriptions (≥8 shown) with auto feed-refresh on open** ✅; **"New Releases" header button + full list screen** ✅ verified | ✅ DONE (2026-08-07) |
| 3. Playback | Media3 `PlaybackService` (background + launcher notification) ✅, **Now Playing** (artwork blur, progress, ±30s, speed 0.8–2x) ✅ verified playing; pending: resume position + Up Next queue | 🔄 mostly DONE — resume/queue next |
| 3. Playback | Media3 `PlaybackService`, Now Playing, speed 0.8–2x, resume + Up Next queue | ✅ DONE (2026-08-07) — resume + queue + progress preservation verified |
| 3b. Queue | **Play queue**: header button (global nav), QueueScreen (tap to play, ↑↓ reorder, remove), episode actions on focus (Play / Play-next / Add-to-end) | ✅ DONE (2026-08-07) |
| 4. UI complete | Home rows, detail, episode list, **chapters UI**, search (keyboard + **voice/Assistant**), continue-listening | ✅ DONE (2026-08-07) — chapters overlay in player (tap-to-seek) ✅, voice search (RecognizerIntent mic) ✅ |
| 5. i18n | es/en/fr/pt/zh/ja strings + device-locale default (fallback en) | ✅ DONE |
| 6. Polish | icons/banner, empty states, QA, **signed release APK** | ✅ **app-release.apk signed (V2)** at `app/build/outputs/apk/release/`; keystore `~/.android/podtv-release.keystore` (outside repo); sideload: `adb install app-release.apk` |
| 6b. Tests | **Unit tests (11)** — RSS parsing (duration formats, RFC dates, episodes), top-charts JSON, search JSON | ✅ DONE (all green) |
| 4. UI complete | Home rows (+ **top charts/categories**), podcast detail, episode list, **chapters UI**, search (keyboard + **voice/Assistant**), continue-listening | pending |
| 5. i18n | es/en/fr/pt/zh/ja strings + device-locale default (fallback en) | pending |
| 6. Polish | icons/banner, empty states, QA, sideload APK | pending |
| 7. Roadmap | downloads, OPML, FCM notifications, sync/accounts | future |
