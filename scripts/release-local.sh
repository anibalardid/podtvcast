#!/usr/bin/env bash
# Build, install, and open the signed release APK on the repo-managed TV emulator.
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
AVD_NAME="tv_1080p"
PACKAGE_ACTIVITY="com.podtvcast.app/.MainActivity"
NO_START=false
BOOT_TIMEOUT_SECONDS=180

usage() {
  echo "Usage: $0 [--no-start]" >&2
}

while [[ $# -gt 0 ]]; do
  case "$1" in
    --no-start)
      NO_START=true
      shift
      ;;
    -h|--help)
      usage
      exit 0
      ;;
    *)
      echo "ERROR: unknown option: $1" >&2
      usage
      exit 1
      ;;
  esac
done

# shellcheck disable=SC1091
source "$SCRIPT_DIR/android-env.sh"

if ! emulator -list-avds | grep -Fxq "$AVD_NAME"; then
  echo "ERROR: Android TV AVD '$AVD_NAME' does not exist." >&2
  echo "Create it or choose a configured emulator before running this script." >&2
  exit 1
fi

if [[ "$NO_START" == false ]]; then
  echo "==> Starting Android TV emulator service for $AVD_NAME..."
  "$SCRIPT_DIR/tv-emulator-start.sh" "$AVD_NAME"
fi

echo "==> Waiting for an Android device..."
deadline=$((SECONDS + BOOT_TIMEOUT_SECONDS))
while (( SECONDS < deadline )); do
  if adb get-state 2>/dev/null | grep -Fxq "device"; then
    break
  fi
  sleep 2
done

if ! adb get-state 2>/dev/null | grep -Fxq "device"; then
  echo "ERROR: no Android device became ready within ${BOOT_TIMEOUT_SECONDS}s." >&2
  echo "Check adb devices and /tmp/tvemu.log or /tmp/tvemu.err.log." >&2
  exit 1
fi

echo "==> Waiting for Android TV boot to complete..."
deadline=$((SECONDS + BOOT_TIMEOUT_SECONDS))
while (( SECONDS < deadline )); do
  sys_boot_completed="$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')"
  dev_boot_complete="$(adb shell getprop dev.bootcomplete 2>/dev/null | tr -d '\r')"
  if [[ "$sys_boot_completed" == "1" && "$dev_boot_complete" == "1" ]]; then
    break
  fi
  sleep 2
done

if [[ "$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" != "1" ||
      "$(adb shell getprop dev.bootcomplete 2>/dev/null | tr -d '\r')" != "1" ]]; then
  echo "ERROR: Android TV boot did not complete within ${BOOT_TIMEOUT_SECONDS}s." >&2
  echo "Check /tmp/tvemu.log and retry after fixing the emulator." >&2
  exit 1
fi

APK="$PROJECT_ROOT/app/build/outputs/apk/release/app-release.apk"
echo "==> Building signed release APK..."
"$SCRIPT_DIR/build-apk.sh" release

if [[ ! -f "$APK" ]]; then
  echo "ERROR: release APK not found: $APK" >&2
  exit 1
fi

echo "==> Installing release APK..."
adb install -r "$APK"
echo "==> Opening PodTV..."
adb shell am start -n "$PACKAGE_ACTIVITY"
echo "==> Release APK ready: $APK"
