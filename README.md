# PodTV

<p align="center">
  <img src="docs/assets/branding/app_icon_512x512.png" alt="PodTV app icon" width="128" height="128">
</p>

PodTV is a native podcast app for Android TV and Google TV. It is designed for couch use with a remote control: large text, visible focus states, D-pad navigation, real podcast discovery, and persistent playback while browsing.

[Leer en espanol](README_es.md)

## What It Does

- Discovers podcasts through Apple/iTunes charts, lookup, and search.
- Reads direct RSS feeds for episodes, audio, artwork, and chapters.
- Plays audio with Media3/ExoPlayer and a global mini player.
- Saves follows, progress, history, downloads, and the current listening queue locally with Room.
- Works without API keys for the current data sources.

## Quick Start

```bash
git clone git@github.com:anibalardid/podtvcast.git
cd podtvcast
source scripts/android-env.sh
./scripts/build-apk.sh debug
```

Run it on the Android TV emulator:

```bash
./scripts/tv-emulator-start.sh
source scripts/android-env.sh
adb wait-for-device
./gradlew :app:installDebug
adb shell am start -n com.podtvcast.app/.MainActivity
```

Build a signed release APK:

```bash
cp .env.example .env   # create it if your machine does not have one yet
./scripts/build-apk.sh release
```

To build, wait for the Android TV emulator, install the signed release APK, and
open PodTV in one command:

```bash
./scripts/release-local.sh
```

This requires Java 21 and the Android SDK/AVD environment loaded by
`scripts/android-env.sh`, the `tv_1080p` AVD, and release signing values in a
local `.env` (`PODTV_KEYSTORE`, `PODTV_STORE_PASS`, `PODTV_KEY_PASS`). Use
`./scripts/release-local.sh --no-start` when the emulator is already running.
The result is `app/build/outputs/apk/release/app-release.apk`; the emulator is
left running.

See [docs/GETTING_STARTED.md](docs/GETTING_STARTED.md) for the complete setup, including Java/Android SDK requirements and release signing.

## Screenshots

<p>
  <img src="docs/assets/screenshots/en-US/android-tv/01_home.png" alt="PodTV home screen on Android TV" width="32%">
  <img src="docs/assets/screenshots/en-US/android-tv/02_discover.png" alt="PodTV discovery screen on Android TV" width="32%">
  <img src="docs/assets/screenshots/en-US/android-tv/04_episode_detail.png" alt="PodTV episode details on Android TV" width="32%">
</p>

See the [complete English Android TV screenshot set](docs/assets/screenshots/en-US/android-tv/) and the [complete Spanish Android TV screenshot set](docs/assets/screenshots/es-AR/android-tv/). Store graphics are in [docs/assets/branding/](docs/assets/branding/).

## Documentation

- [Getting started](docs/GETTING_STARTED.md): clone, environment, signing, build, emulator, tests.
- [App overview](docs/APP_OVERVIEW.md): product behavior, stack, structure, data sources.
- [Environment](docs/ENVIRONMENT.md): Android SDK, Java, AVD setup.
- [Emulator](docs/EMULATOR.md): Android TV emulator workflow and troubleshooting.
- [Play Store](docs/PLAY_STORE.md): publishing checklist, privacy policy requirements, and listing materials.
- [Product design](docs/PRODUCT_DESIGN/README.md): TV UX, navigation, screens, focus, accessibility.

## Common Commands

```bash
source scripts/android-env.sh
./scripts/build-apk.sh debug
./scripts/build-apk.sh release
./scripts/release-local.sh
./gradlew :app:bundleTvRelease
./scripts/run-tests.sh --unit-only
./scripts/run-tests.sh --start-emulator --functional --visual
./scripts/tv-emulator-stop.sh
```

`./gradlew :app:bundleTvRelease` is the required Android TV AAB command for a
Google Play upload; the local release script is for signed APK sideloading.

## License

PodTV is licensed under the [Apache License, Version 2.0](LICENSE).
Attribution and project notices are documented in [NOTICE](NOTICE).
