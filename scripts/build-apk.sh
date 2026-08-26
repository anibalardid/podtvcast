#!/usr/bin/env bash
#
# build-apk.sh — Build a PodTV APK for installing on a real Android TV.
#
# Usage:
#   ./scripts/build-apk.sh              # interactive: asks debug/release/both
#   ./scripts/build-apk.sh debug        # build DEBUG apk only
#   ./scripts/build-apk.sh release      # build RELEASE apk only (signed)
#   ./scripts/build-apk.sh tv-release  # build Android TV RELEASE apk only (signed)
#   ./scripts/build-apk.sh all          # build DEBUG + RELEASE
#   ./scripts/build-apk.sh --debug      # build DEBUG apk only
#   ./scripts/build-apk.sh --release    # build RELEASE apk only (signed)
#   ./scripts/build-apk.sh --all        # build DEBUG + RELEASE
#   ./scripts/build-apk.sh install      # interactive + install on device
#   ./scripts/build-apk.sh install release  # build RELEASE + install
#   ./scripts/build-apk.sh install --release  # build RELEASE + install
#
# The APK lands in app/build/outputs/apk/<variant>/app-<variant>.apk. Keep this
# conventional filename: the package identity is stored inside the manifest,
# not inferred from the filename.
#   debug  -> app/build/outputs/apk/debug/app-debug.apk
#   release-> app/build/outputs/apk/release/app-release.apk
#   tv-release -> app/build/outputs/apk/tvRelease/app-tvRelease.apk
#
# For a real Android TV, install the RELEASE build: it is signed with your own
# keystore (~/.android/podtv-release.keystore) so it survives re-installs.
# The package identity inside the APK is com.podtvcast.app. Google Play uses
# that application ID; renaming app-release.apk is neither required nor useful.
#
# Prereqs:
#   - Java 21 + Android SDK (loaded via scripts/android-env.sh).
#   - For release: PODTV_KEYSTORE, PODTV_STORE_PASS, and PODTV_KEY_PASS,
#     either exported in the shell or defined in a local .env file.
#
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"

load_release_env() {
  local env_file="$PROJECT_ROOT/.env"
  [[ -f "$env_file" ]] || return 0

  while IFS= read -r line || [[ -n "$line" ]]; do
    line="${line#"${line%%[![:space:]]*}"}"
    line="${line%"${line##*[![:space:]]}"}"
    [[ -z "$line" || "$line" == \#* ]] && continue
    [[ "$line" == export[[:space:]]* ]] && line="${line#export }"
    [[ "$line" == *=* ]] || continue

    local key="${line%%=*}"
    local value="${line#*=}"
    key="${key%"${key##*[![:space:]]}"}"
    value="${value#"${value%%[![:space:]]*}"}"
    value="${value%"${value##*[![:space:]]}"}"

    case "$key" in
      PODTV_KEYSTORE|PODTV_STORE_PASS|PODTV_KEY_PASS)
        if [[ "$value" == \"*\" && "$value" == *\" ]]; then
          value="${value:1:${#value}-2}"
        elif [[ "$value" == \'*\' && "$value" == *\' ]]; then
          value="${value:1:${#value}-2}"
        fi
        value="${value/#\~/$HOME}"
        value="${value//\$HOME/$HOME}"
        if [[ -z "${!key:-}" ]]; then
          export "$key=$value"
        fi
        ;;
    esac
  done < "$env_file"
}

load_release_env

# Load the Android toolchain (Java 21 + SDK + adb on PATH) for this shell.
# shellcheck disable=SC1091
source "$SCRIPT_DIR/android-env.sh"

DO_INSTALL=false
VARIANTS=()

# Parse args
while [[ $# -gt 0 ]]; do
  case "$1" in
    install)
      DO_INSTALL=true
      shift
      ;;
    debug|--debug)
      VARIANTS+=("debug")
      shift
      ;;
     release|--release)
       VARIANTS+=("release")
       shift
       ;;
     tv|tv-release|--tv-release)
       VARIANTS+=("tvRelease")
       shift
       ;;
    all|--all)
      VARIANTS+=("debug" "release")
      shift
      ;;
    *)
      echo "Unknown argument: $1" >&2
      echo "Usage: $0 [install] [--debug|--release|--all]" >&2
      exit 1
      ;;
  esac
done

require_release_signing() {
  if [[ -z "${PODTV_KEYSTORE:-}" || -z "${PODTV_STORE_PASS:-}" || -z "${PODTV_KEY_PASS:-}" ]]; then
    echo "Release builds require PODTV_KEYSTORE, PODTV_STORE_PASS, and PODTV_KEY_PASS." >&2
    echo "Refusing to use hardcoded signing credentials." >&2
    exit 1
  fi
}

# Interactive mode if no variant flags given
if [[ ${#VARIANTS[@]} -eq 0 ]]; then
  echo "Select build variant:"
  echo "  1) Debug only"
  echo "  2) Release only"
  echo "  3) Both (debug + release)"
  read -r -p "Choice [1-3]: " CHOICE
  case "$CHOICE" in
    1) VARIANTS+=("debug") ;;
    2) VARIANTS+=("release") ;;
    3) VARIANTS+=("debug" "release") ;;
    *) echo "Invalid choice" >&2; exit 1 ;;
  esac
fi

for variant in "${VARIANTS[@]}"; do
    if [[ "$variant" == "release" || "$variant" == "tvRelease" ]]; then
    require_release_signing
  fi
done

build_variant() {
  local MODE="$1"
  local TASK APK VARIANT

  case "$MODE" in
    debug)
      TASK="assembleDebug"
      APK="$PROJECT_ROOT/app/build/outputs/apk/debug/app-debug.apk"
      VARIANT="debug"
      ;;
    release)
      TASK="assembleRelease"
      APK="$PROJECT_ROOT/app/build/outputs/apk/release/app-release.apk"
      VARIANT="release"
      ;;
    tvRelease)
      TASK="assembleTvRelease"
      APK="$PROJECT_ROOT/app/build/outputs/apk/tvRelease/app-tvRelease.apk"
      VARIANT="tvRelease"
      ;;
  esac

  echo "==> Building $VARIANT APK ($TASK) in $PROJECT_ROOT"
  (cd "$PROJECT_ROOT" && ./gradlew --console=plain "$TASK")

  if [[ ! -f "$APK" ]]; then
    echo "ERROR: expected APK not found: $APK" >&2
    exit 1
  fi

  SIZE=$(du -h "$APK" | cut -f1)
  echo
  echo "==> APK ready: $APK ($SIZE)"
  echo "    Path: $APK"

  if [[ "$DO_INSTALL" == true ]]; then
    echo "==> Installing on connected device/emulator..."
    adb devices | sed -n '2,10p'
    adb install -r "$APK"
    echo "==> Installed. Launching MainActivity..."
    adb shell am start -n com.podtvcast.app/.MainActivity
  fi
}

for variant in "${VARIANTS[@]}"; do
  build_variant "$variant"
done
