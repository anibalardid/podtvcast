# Android TV Development Environment — pod-tv-cast

Setup and verification notes for building an Android TV app (podcasts) on macOS.
This document is self-contained: everything needed to reproduce the toolchain
from scratch is here.

## 1. Where everything lives

| Component | Path |
|---|---|
| Android SDK | `$ANDROID_HOME`, default `$HOME/android-sdk` |
| AVDs | `$ANDROID_AVD_HOME`, default `$HOME/android-avd` |
| Android user home | `$ANDROID_USER_HOME`, default `$HOME/.android` |
| Java 21 (Zulu, for Android) | `/Library/Java/JavaVirtualMachines/zulu-21.jdk/Contents/Home` |
| Java system default | Whatever the host already uses |

If you store the SDK or AVDs on an external volume whose path contains spaces,
create space-free symlinks and point the environment variables at those symlinks.

## 2. Java 21 (required for AGP 8.9+ / Gradle 9+)

```bash
brew install --cask zulu@21
/usr/libexec/java_home -V   # must list 21.x alongside 1.8.0_292
```

**Coexistence rule:** Java 21 is used per-session through `scripts/android-env.sh`.
If another local service requires an older Java, keep that as the system default
and only source the Android env for this project.

```bash
export JAVA_HOME="$(/usr/libexec/java_home -v 1.8)"
```

Java 21 is used **per-session only**, via `scripts/android-env.sh` (see §4). Verify:

```bash
/usr/libexec/java_home -v 21  # → zulu-21 path
source scripts/android-env.sh # → now java -version is 21.x (Android builds)
```

## 3. SDK symlinks + launcher patch (space-in-path fix)

Apply this only if your SDK path contains spaces or Android tooling fails from
the physical path:

```bash
# Set this to the Android directory on the external volume.
export EXTERNAL_ANDROID_HOME="/Volumes/X9 Pro/Android"

# 1. Space-free symlinks to your Android SDK and AVD directories
ln -sfn "$EXTERNAL_ANDROID_HOME/sdk" "$HOME/android-sdk"
ln -sfn "$EXTERNAL_ANDROID_HOME/avd" "$HOME/android-avd"

# 2. Patch launchers to use the logical (symlinked) path
sed -i '' 's/pwd -P/pwd -L/' \
  "$HOME/android-sdk/cmdline-tools/latest/bin/sdkmanager" \
  "$HOME/android-sdk/cmdline-tools/latest/bin/avdmanager"
```

> Always invoke Android tooling through the symlinks instead of a path containing
> spaces. Otherwise sdkmanager can fail with
> `ClassNotFoundException: Pro.Android.sdk.cmdline-tools.latest`).

## 4. Env loader

`scripts/android-env.sh` (in this repo) exports the Android env for the **current
shell only**:

```bash
source scripts/android-env.sh
```

It sets `ANDROID_HOME`, `ANDROID_SDK_ROOT`, `ANDROID_AVD_HOME`,
`ANDROID_USER_HOME`, `JAVA_HOME=21`, and adds platform-tools, emulator, and
cmdline-tools to `PATH`. Override `ANDROID_HOME`, `ANDROID_AVD_HOME`, or
`ANDROID_USER_HOME` before sourcing the script if your machine uses different
locations.

## 5. Installed SDK packages (verified 2026-08-07)

- `cmdline-tools;latest` (12.0)
- `platform-tools` 37.0.1
- `emulator` 37.1.11 (latest available)
- `build-tools`
- `platforms;android-36`, `platforms;android-37.0`
- System images:
  - `system-images;android-35;google_apis;arm64-v8a` (phone)
  - `system-images;android-36;google_apis;arm64-v8a` (phone)
  - `system-images;android-36;android-tv;arm64-v8a` (**TV**)
- Licenses accepted (incl. `android-googletv-license`)

Verify:

```bash
source scripts/android-env.sh
sdkmanager --list_installed
```

### Install a new system image (e.g. a fresh TV image)

```bash
source scripts/android-env.sh
yes | sdkmanager --install "system-images;android-36;android-tv;arm64-v8a"
```

## 6. AVDs

Existing (all stored on the volume via `ANDROID_AVD_HOME`):
`pixel_phone`, `pixel_tablet`, `pixel_fold` (phones/tablets), `tv_1080p` and
`tv_4k` (**TV**).

Create the TV AVD (once):

```bash
source scripts/android-env.sh
avdmanager create avd -n tv_1080p \
  -k "system-images;android-36;android-tv;arm64-v8a" \
  -d tv_1080p --force
```

`tv_1080p` has `hw.keyboard = yes` (enabled so keyboard navigation works — see
EMULATOR.md). Device definitions available: `tv_720p`, `tv_1080p`, `tv_4k`.
There is no Android TV `tv_2k` device profile; use `tv_4k` for the higher
resolution manual display check.

> ARM64 images run natively on Apple Silicon (Hypervisor.framework). Do NOT pick
> x86_64 images — the emulator rejects them.

## 7. Build prerequisites

- Use the Gradle wrapper (`./gradlew`) from a shell where you ran
  `source scripts/android-env.sh` (Java 21 + SDK vars).
- Recommended versions for Compose for TV (verified against Google Maven, 2026):
  AGP 9.3.1, Gradle 9.5+, Kotlin 2.3.21 (do NOT use 2.4.x — KSP tops out at
  2.3.11 and Room needs it), `androidx.tv:tv-material:1.1.0`,
  `androidx.tv:tv-foundation:1.0.0`, Media3 1.11.0.
- There is **no** `androidx.tv:tv-material3` artifact — M3 for TV is inside
  `tv-material`.

### Build gotchas (verified 2026-08-07 with a real build)

1. **AGP 9 has built-in Kotlin** — do NOT apply `org.jetbrains.kotlin.android`
   (fails with "plugin is no longer required"). Only apply
   `com.android.application` + `org.jetbrains.kotlin.plugin.compose`.
   Configure the JVM target with `kotlin { compilerOptions { jvmTarget.set(JvmTarget.JVM_17) } }`
   (not `kotlinOptions`).
2. **Kotlin version ↔ plugin availability** (2026): compose plugin exists for
   2.3.0/2.3.10/2.3.20/2.3.21; KSP exists for 2.3.0…2.3.11. The compatible pair is
   **Kotlin 2.3.10 + KSP 2.3.10** (Room 2.8.4). Do NOT use Kotlin 2.3.21 with Room.
3. **`androidx.tv:tv-foundation:1.0.0` contains only text/IME APIs** — there is no
   `TvLazyRow`/`TvLazyColumn` in it anymore. Use `androidx.compose.foundation.lazy.LazyRow`.
4. **tv-material reuses M3's `ColorScheme` shape but with its own type**:
   use `androidx.tv.material3.{MaterialTheme, darkColorScheme, lightColorScheme}` and
   `androidx.compose.ui.graphics.Color`.
5. **No `Scaffold` in tv-material** — use `Box` + `.background(MaterialTheme.colorScheme.background)`.
6. **Paint the theme background at the root** — the Activity `windowBackground` is
   static (dark); if no composable paints the surface, light mode won't show.
7. `compileSdk` must be ≥ `targetSdk` (use 37 for target 37; platform 37.0 is installed).
8. **Coil 3.5 singleton**: `coil3.SingletonImageLoader.setSafe { ctx -> ImageLoader.Builder(ctx).build() }`
   (not `coil3.setSingletonImageLoaderFactory`).
9. **TV focus**: initial focus can land on a disabled button — use `FocusRequester`
   on the first item + `Modifier.focusProperties { canFocus = false }` on disabled
   buttons. For infinite scroll use `snapshotFlow` on the grid state (a
   `derivedStateOf` that captures a stale list never re-triggers).
10. **uiautomator dump is cached/stale** — delete the file before dumping or use
    `adb exec-out screencap` + pixel sampling for ground truth.

## 8. Troubleshooting

| Symptom | Fix |
|---|---|
| `Error: no se ha encontrado o cargado la clase principal Pro.Android.sdk...` | Invoke via a space-free SDK symlink; ensure the `pwd -L` patch (§3) |
| `emulator: ERROR: x86_64 images not supported` | You picked an x86_64 image; use `arm64-v8a` |
| `Unable to locate a Java Runtime` | `JAVA_HOME` not set — source `scripts/android-env.sh` |
| SDK "disappeared" | The SDK path or external volume is unavailable |
| sdkmanager not found | PATH missing `cmdline-tools/latest/bin` — re-source the env script |
