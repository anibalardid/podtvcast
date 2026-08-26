# Getting Started

This guide covers the normal local workflow: clone the repo, load the Android environment, configure release signing, build APKs, run the Android TV emulator, and validate the app.

## Requirements

- macOS.
- Git.
- Java 21 for Android builds.
- Android SDK with platform tools, command-line tools, build tools, and the Android TV system image.
- The Gradle wrapper from this repo.

`gradle.properties` is portable and does not select a machine-specific Java
path. Always run `source scripts/android-env.sh` before Gradle commands; that
script selects Java 21 and configures the Android SDK and AVD paths.

The local environment script expects these defaults unless you override them before sourcing it:

| Variable | Default |
|---|---|
| `ANDROID_HOME` | `$HOME/android-sdk` |
| `ANDROID_AVD_HOME` | `$HOME/android-avd` |
| `ANDROID_USER_HOME` | `$HOME/.android` |
| `JAVA_HOME` | Java 21 from `/usr/libexec/java_home -v 21` |

Full machine setup lives in [ENVIRONMENT.md](ENVIRONMENT.md).

## Clone

```bash
git clone git@github.com:anibalardid/podtvcast.git
cd podtvcast
```

## Load The Android Environment

Run this in every new shell before using Gradle, `adb`, `sdkmanager`, or the emulator:

```bash
source scripts/android-env.sh
```

It sets Java 21, Android SDK variables, and updates `PATH` for Android tools.

## Debug Build

```bash
./scripts/build-apk.sh debug
```

Output:

```text
app/build/outputs/apk/debug/app-debug.apk
```

You can also call Gradle directly:

```bash
./gradlew :app:assembleDebug
```

## Release Signing

Release signing uses a keystore outside the repo. Do not commit the keystore or passwords.

Set these variables in your shell:

```bash
export PODTV_KEYSTORE=/path/to/keystore.jks
export PODTV_STORE_PASS=...
export PODTV_KEY_PASS=...
```

Or create a local `.env` file in the project root:

```bash
PODTV_KEYSTORE=$HOME/.android/podtv-release.keystore
PODTV_STORE_PASS=replace-with-store-password
PODTV_KEY_PASS=replace-with-key-password
```

`.env` is ignored by git. The build refuses release signing if any required value is missing.

## Release Build

```bash
./scripts/build-apk.sh release
```

Output:

```text
app/build/outputs/apk/release/app-release.apk
```

Install a release build on a connected Android TV device or emulator:

```bash
./scripts/build-apk.sh install release
```

If install fails with a signature mismatch, remove the previous package first:

```bash
adb uninstall com.podtvcast.app
```

## Android TV Emulator

Start the repo-managed Android TV emulator:

```bash
./scripts/tv-emulator-start.sh
source scripts/android-env.sh
adb wait-for-device
adb shell getprop sys.boot_completed
adb shell date
```

Install and open the debug build:

```bash
./gradlew :app:installDebug
adb shell am start -n com.podtvcast.app/.MainActivity
```

Stop the emulator:

```bash
./scripts/tv-emulator-stop.sh
```

More details and troubleshooting: [EMULATOR.md](EMULATOR.md).

### One-command local release

After configuring the release signing values in `.env`, run:

```bash
./scripts/release-local.sh
```

The command validates the `tv_1080p` AVD, starts the repo-managed emulator,
waits for a complete boot, builds the signed release APK through
`scripts/build-apk.sh release`, installs it, and opens
`com.podtvcast.app/.MainActivity`. Use `--no-start` for an already running
emulator. It prints the APK path at the end and does not stop the emulator.
It fails clearly when the AVD, device, boot completion, signing configuration,
or APK is missing.

## Tests

Run JVM/unit tests:

```bash
./scripts/run-tests.sh --unit-only
```

Run the Android TV functional smoke test and capture screenshots:

```bash
./scripts/run-tests.sh --start-emulator --functional --visual
```

Screenshots are written to:

```text
build/test-results/visual/
```

## Useful Commands

```bash
source scripts/android-env.sh
./scripts/build-apk.sh debug
./scripts/build-apk.sh release
./scripts/release-local.sh
./gradlew :app:installDebug
./gradlew :app:bundleTvRelease
adb shell am start -n com.podtvcast.app/.MainActivity
./scripts/run-tests.sh --unit-only
./scripts/run-tests.sh --start-emulator --functional --visual
./scripts/tv-emulator-stop.sh
```
