# Android TV emulator - running it

> **Quick start (verified 2026-08-11):**
> ```bash
> ./scripts/tv-emulator-start.sh          # start the launchd service
> source scripts/android-env.sh           # load adb + Java 21 + SDK vars
> adb wait-for-device
> adb shell getprop sys.boot_completed   # → "1" when ready
> adb shell date                          # should match the host clock
> ./gradlew :app:installDebug            # build + install (Java 21)
> adb shell am start -n com.podtvcast.app/.MainActivity
> ```
> The default AVD is `tv_1080p` (Android TV image, arm64). Functional tests
> always use this AVD. A separate `tv_4k` AVD is available for manual visual
> checks.

## Why it runs as a launchd service

The emulator is launched as a **launchd user job** (`com.podtvcast.tvemu`), not from
a shell or Terminal window. Reasons:

- Shell-launched processes die when the launching shell's process group is killed
  (e.g. an agent command timing out). launchd-owned processes are fully detached.
- No extra Terminal windows appear; the only window is the emulator device screen.
- Logs are captured to files we can read (`/tmp/tvemu.log`, `/tmp/tvemu.err.log`).

## Files in this repo

| File | Purpose |
|---|---|
| `scripts/tv-emulator.sh` | Exports the Android env + `exec`s the emulator (what launchd runs) |
| `/tmp/com.podtvcast.tvemu.plist` | Generated launchd job definition (not versioned) |
| `scripts/tv-emulator-start.sh` | Bootstrap (first time) or kickstart (restart) the job |
| `scripts/tv-emulator-stop.sh` | Stop the job (`launchctl bootout`) |

## Start

```bash
./scripts/tv-emulator-start.sh                  # tv_1080p
# ./scripts/tv-emulator-start.sh tv_4k           # manual 4K check
```

Wait for boot. The repo wrapper starts with `-no-snapshot-load -no-snapshot-save`
so the guest clock is fresh; stale snapshots have caused Apple HTTPS requests to
fail certificate/OCSP validation and make Explore look empty.

```bash
source scripts/android-env.sh
adb wait-for-device
adb shell getprop sys.boot_completed   # → "1" when ready
adb shell date                          # should be close to host `date`
```

## Stop

```bash
./scripts/tv-emulator-stop.sh
```

Closing the emulator window also stops it. The repo wrapper disables snapshot
save/load to keep TLS-backed discovery deterministic.

## First boot only — skip the TV setup wizard

The fresh TV image boots into a setup wizard that **blocks Home/Back navigation**.
Skip it once (settings persist):

```bash
source scripts/android-env.sh
adb shell settings put secure user_setup_complete 1
adb shell settings put secure tv_user_setup_complete 1
adb shell settings put global device_provisioned 1
adb shell am start -a android.intent.action.MAIN -c android.intent.category.HOME
```

## Navigation

**Known limitation:** the emulator toolbar's virtual buttons (back/home) do NOT
deliver events on Android TV images (TV has no touchscreen; the toolbar uses that
channel). Use the physical keyboard or adb instead.

### Keyboard (requires `hw.keyboard = yes`, already set on `tv_1080p`)

With the emulator window focused (click the device screen first):

| Key | Action |
|---|---|
| Arrow keys | D-pad navigation |
| Enter | OK / select |
| Esc | Back |
| Home (on MacBook: Fn + ←) | Home |

### adb keyevents

```bash
adb shell input keyevent 3    # HOME
adb shell input keyevent 4    # BACK
adb shell input keyevent 19   # DPAD_UP
adb shell input keyevent 20   # DPAD_DOWN
adb shell input keyevent 21   # DPAD_LEFT
adb shell input keyevent 22   # DPAD_RIGHT
adb shell input keyevent 23   # DPAD_CENTER (OK)
```

## Snapshots

Snapshots are intentionally disabled by `scripts/tv-emulator.sh`. Do not remove
`-no-snapshot-load -no-snapshot-save`: restoring an old `default_boot` snapshot
can freeze the Android guest clock and break HTTPS certificate validation for
Apple top charts. The symptom is Explore showing `No hay podcasts por ahora`
even though the host can `curl` Apple successfully.

If a manually-started emulator was run with snapshots, force a clean boot:

```bash
rm -rf "$ANDROID_AVD_HOME/tv_1080p.avd/snapshots"
./scripts/tv-emulator-start.sh
```

## Install & run an app on it

```bash
source scripts/android-env.sh
./gradlew :app:installDebug      # from the project root (Java 21)
adb shell am start -n <applicationId>/.MainActivity
adb logcat | grep AndroidRuntime
```

`tv-emulator-start.sh` generates the launchd plist with the current repository
path and only boots the Android TV device. It does not install or
launch PodTV. Install and launch the app explicitly with the commands above;
the functional test script does those steps automatically after booting
`tv_1080p`.

The plist is generated at `/tmp/com.podtvcast.tvemu.plist` each time the start
script runs. It is not a repository file and should not be edited in the repo.

## Clean app state for first-run testing

Clear the app package before launching when validating first-install behavior,
empty Home states, onboarding preferences, Room data, DataStore settings, or
locale-sensitive discovery:

```bash
source scripts/android-env.sh
./gradlew :app:installDebug
adb shell pm clear com.podtvcast.app
adb shell am start -n com.podtvcast.app/.MainActivity
adb shell getprop persist.sys.locale
```

The current `tv_1080p` test image is expected to use a Spanish locale such as
`es-AR`. Explore and recommendation rows should request Apple top charts from
the effective app locale through `ChartLocale`, so Spanish app UI prioritizes
Spanish-language discovery instead of defaulting to US English charts.

## Troubleshooting

| Symptom | Fix |
|---|---|
| `adb devices` empty | Is the job running? `launchctl print gui/$(id -u)/com.podtvcast.tvemu`; `pgrep -fl qemu`; check `/tmp/tvemu.log` |
| Job shows `state = exited` | It stopped (window closed / crash). Restart: `./scripts/tv-emulator-start.sh` |
| Job exits immediately, log ends with `No such file or directory` | Restart with `./scripts/tv-emulator-stop.sh && ./scripts/tv-emulator-start.sh`; this regenerates `/tmp/com.podtvcast.tvemu.plist` with the current repo path |
| `INSTALL_FAILED_UPDATE_INCOMPATIBLE` | A previously installed build has a different signature. `adb uninstall com.podtvcast.app` then reinstall |
| Explore/Descubrir is empty but host `curl` to Apple works | Check `adb shell date` against host `date`. If it is stale, restart through `./scripts/tv-emulator-stop.sh && ./scripts/tv-emulator-start.sh`; the wrapper disables snapshots. |
| Boot hangs | `tail -f /tmp/tvemu.log`; retry with `-gpu swiftshader_indirect` in `tv-emulator.sh` |
| Graphics glitches / ColorBuffer errors | Cosmetic on TV images; ignore unless crash |
| `adb` not found | `source scripts/android-env.sh` |

## Verifying the app actually renders (no image input needed)

The emulator window may not be visible to an agent. Confirm the app is live and
rendering via the UI hierarchy dump (works on TV, no touchscreen needed):

```bash
source scripts/android-env.sh
adb shell am start -n com.podtvcast.app/.MainActivity
adb shell uiautomator dump /sdcard/ui.xml
adb shell cat /sdcard/ui.xml | grep -oE 'text="[^"]+"' | grep -v 'text=""'
```

Expected on first run: the app shell opens directly on Home. Navigate to
Descubrir and verify that the visible text includes real podcast titles under
`Populares esta semana`; seeing only `No hay podcasts por ahora` is a failed
functional run.

Navigate with D-pad keyevents (see §Navigation) to walk the flow:
select a genre → suggestions → "Comenzar" → Home.

Check for crashes:
```bash
adb logcat -d -b crash | grep -i podtvcast
adb shell "ps -A | grep podtvcast"   # process must be alive
```
