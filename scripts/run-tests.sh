#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

# Load Java 21 + Android SDK before any Gradle task. Unit tests still need the
# Android plugin to resolve the SDK, so this must happen before testDebugUnitTest.
# shellcheck source=/dev/null
source scripts/android-env.sh

RUN_UNIT=1
RUN_FUNCTIONAL=0
RUN_VISUAL=0
START_EMULATOR=0

usage() {
  cat <<'USAGE'
Usage: scripts/run-tests.sh [options]

Options:
  --unit-only        Run JVM/unit tests only. This is the default.
  --functional      Also install/open the app on the Android TV emulator and run UI smoke checks.
  --visual          With --functional, capture screenshots into build/test-results/visual.
  --start-emulator  Start the tv_1080p launchd emulator service before functional checks.
  -h, --help        Show this help.

Examples:
  scripts/run-tests.sh
  scripts/run-tests.sh --functional --visual
  scripts/run-tests.sh --start-emulator --functional --visual
USAGE
}

while [[ $# -gt 0 ]]; do
  case "$1" in
    --unit-only)
      RUN_UNIT=1
      RUN_FUNCTIONAL=0
      RUN_VISUAL=0
      ;;
    --functional)
      RUN_FUNCTIONAL=1
      ;;
    --visual)
      RUN_FUNCTIONAL=1
      RUN_VISUAL=1
      ;;
    --start-emulator)
      START_EMULATOR=1
      RUN_FUNCTIONAL=1
      ;;
    -h|--help)
      usage
      exit 0
      ;;
    *)
      echo "Unknown option: $1" >&2
      usage >&2
      exit 2
      ;;
  esac
  shift
done

log() {
  printf '\n==> %s\n' "$*"
}

fail() {
  echo "ERROR: $*" >&2
  exit 1
}

assert_xml_contains() {
  local pattern="$1"
  if ! grep -q "$pattern" "$UI_XML"; then
    echo "UI dump did not contain: $pattern" >&2
    echo "Visible text:" >&2
    grep -oE 'text="[^"]+"' "$UI_XML" | grep -v 'text=""' | head -120 >&2 || true
    exit 1
  fi
}

visible_text() {
  grep -oE 'text="[^"]+"' "$UI_XML" | sed -E 's/^text="(.*)"$/\1/' | grep -v '^$'
}

assert_emulator_clock_is_current() {
  local host_epoch device_epoch drift
  host_epoch="$(date +%s)"
  device_epoch="$(adb shell date +%s 2>/dev/null | tr -d '\r' || true)"
  [[ "$device_epoch" =~ ^[0-9]+$ ]] || fail "Could not read emulator clock"
  drift=$(( host_epoch - device_epoch ))
  drift=${drift#-}
  if (( drift > 300 )); then
    fail "Emulator clock is ${drift}s away from host time; TLS-backed discovery may load empty. Restart without snapshots: ./scripts/tv-emulator-stop.sh && ./scripts/tv-emulator-start.sh"
  fi
}

dump_ui() {
  adb shell uiautomator dump /sdcard/podtv-ui.xml >/dev/null
  adb pull /sdcard/podtv-ui.xml "$UI_XML" >/dev/null
}

capture_screen() {
  local name="$1"
  [[ "$RUN_VISUAL" -eq 1 ]] || return 0
  mkdir -p "$VISUAL_DIR"
  adb shell screencap -p "/sdcard/${name}.png" >/dev/null
  adb pull "/sdcard/${name}.png" "$VISUAL_DIR/${name}.png" >/dev/null
  test -s "$VISUAL_DIR/${name}.png" || fail "Screenshot was empty: $VISUAL_DIR/${name}.png"
  log "Captured $VISUAL_DIR/${name}.png"
}

press() {
  adb shell input keyevent "$1" >/dev/null
}

tap() {
  adb shell input tap "$1" "$2" >/dev/null
}

if [[ "$RUN_UNIT" -eq 1 ]]; then
  log "Running JVM/unit tests"
  ./gradlew testDebugUnitTest
fi

if [[ "$RUN_FUNCTIONAL" -eq 1 ]]; then
  log "Preparing Android TV functional test"

  if [[ "$START_EMULATOR" -eq 1 ]]; then
    ./scripts/tv-emulator-start.sh tv_1080p
  fi

  adb wait-for-device
  boot_completed=""
  for attempt in {1..90}; do
    boot_completed="$(adb shell getprop sys.boot_completed | tr -d '\r')"
    [[ "$boot_completed" == "1" ]] && break
    sleep 1
  done
  [[ "$boot_completed" == "1" ]] || fail "Emulator is connected but not fully booted"
  assert_emulator_clock_is_current

  log "Installing and launching app"
  adb uninstall com.podtvcast.app >/dev/null 2>&1 || true
  ./gradlew :app:installDebug
  adb shell pm clear com.podtvcast.app >/dev/null
  adb shell am start -S -n com.podtvcast.app/.MainActivity >/dev/null
  sleep 2

  RESULTS_DIR="$ROOT_DIR/build/test-results/functional"
  VISUAL_DIR="$ROOT_DIR/build/test-results/visual"
  UI_XML="$RESULTS_DIR/ui.xml"
  mkdir -p "$RESULTS_DIR"

  dump_ui

  if grep -q 'text="¿Qué te gusta escuchar?"' "$UI_XML"; then
    fail "Onboarding wizard appeared after launch; app must open directly on Home"
  fi

  log "Checking app shell/Home"
  assert_xml_contains 'text="PodTV"'
  assert_xml_contains 'text="Inicio"'
  assert_xml_contains 'text="Buscar podcasts, episodios, autores'
  if ! grep -q 'text="Tendencias"' "$UI_XML" && ! grep -q 'text="Tu inicio está vacío"' "$UI_XML"; then
    fail "Home did not show populated content or the expected empty state"
  fi
  if grep -q 'text="Escuchado recientemente"' "$UI_XML"; then
    fail "Sidebar still contains the removed recent-list section"
  fi
  if grep -q 'text="Categorías"' "$UI_XML" || grep -q 'text="Categories"' "$UI_XML"; then
    fail "Sidebar still contains the removed Categories route"
  fi
  if grep -q 'text="Colecciones editoriales"' "$UI_XML" || grep -q 'text="Editorial collections"' "$UI_XML"; then
    fail "Home still shows an editorial section without a guaranteed data rail"
  fi
  capture_screen "home"

  log "Opening Explore from the sidebar"
  # Tap the sidebar route to avoid depending on an arbitrary previous focus
  # owner, then validate that focus lands in the content area.
  tap 122 215
  sleep 0.2
  press 20
  sleep 0.2
  press 23
  sleep 5
  dump_ui

  if ! grep -q 'text="Populares esta semana"' "$UI_XML" && ! grep -q 'text="Popular this week"' "$UI_XML"; then
    log "Explore was not opened on the first tap; retrying"
    tap 122 215
    sleep 0.2
    press 20
    sleep 0.2
    press 23
    sleep 5
    dump_ui
  fi

  if ! grep -q 'text="Populares esta semana"' "$UI_XML" && ! grep -q 'text="Popular this week"' "$UI_XML"; then
    fail "Explore was not opened"
  fi
  if ! grep -q 'text="Populares esta semana"' "$UI_XML" && ! grep -q 'text="Popular this week"' "$UI_XML"; then
    fail "Explore did not show the popular rail"
  fi
  if grep -q 'text="No hay podcasts por ahora"' "$UI_XML" || grep -q 'text="No podcasts yet"' "$UI_XML"; then
    fail "Explore opened but chart rails are empty; check emulator clock/TLS and Apple chart connectivity"
  fi

  focused_line="$(grep -oE 'text="[^"]*"[^>]*focused="true"[^>]+' "$UI_XML" || true)"
  if [[ -z "$focused_line" ]]; then
    fail "No focused node found after entering Explore"
  fi
  if [[ "$focused_line" == *'bounds="[0,'* || "$focused_line" == *'bounds="[28,'* ]]; then
    fail "Focus stayed in the sidebar after entering Explore: $focused_line"
  fi
  log "Focused node after Explore: $focused_line"
  capture_screen "explore"

  first_popular_title="$(visible_text | awk '
    $0 == "Populares esta semana" || $0 == "Popular this week" { in_popular=1; next }
    $0 == "Explorar por categoría" || $0 == "Explore by category" { in_popular=0 }
    in_popular && $0 !~ /^(PodTV|Inicio|Descubrir|Categorías|Suscripciones|Siguiendo|Descargas|Historial|Buscar|Escuchando|Configuración|Explorar)$/ { print; exit }
  ')"
  [[ -n "$first_popular_title" ]] || fail "Explore popular rail did not expose a podcast title"

  log "Checking independent category section in Explore"
  press 20
  sleep 0.4
  press 20
  sleep 0.4
  press 20
  sleep 1
  dump_ui
  if ! grep -q 'text="Explorar por categoría"' "$UI_XML" && ! grep -q 'text="Explore by category"' "$UI_XML"; then
    fail "Explore did not show the independent category section below discovery"
  fi
  focused_line="$(grep -oE 'text="[^"]*"[^>]*focused="true"[^>]+' "$UI_XML" || true)"
  if [[ "$focused_line" == *'bounds="[0,'* || "$focused_line" == *'bounds="[28,'* ]]; then
    fail "Focus returned to the sidebar while checking Explore categories: $focused_line"
  fi
  first_category_title="$(visible_text | awk '
    $0 == "Cine y TV" || $0 == "TV & Film" { in_category=1; next }
    in_category { print; exit }
  ')"
  if [[ -z "$first_popular_title" || -z "$first_category_title" ]]; then
    fail "Could not compare Explore popular and category podcast lists"
  fi
  if [[ "$first_popular_title" == "$first_category_title" ]]; then
    fail "Explore category row duplicated the popular row: $first_popular_title"
  fi
  capture_screen "explore-categories"

  log "Opening a podcast and checking detail focus"
  press 23
  sleep 3
  dump_ui
  if grep -q 'text="Dejar de seguir"' "$UI_XML"; then
    fail "Podcast detail opened a discovered podcast as already followed"
  fi
  if ! grep -q 'text="Seguir"' "$UI_XML" && ! grep -q 'text="Follow"' "$UI_XML"; then
    fail "Podcast detail did not show the follow button for an unfollowed podcast"
  fi
  if ! grep -q 'text="Buscar episodios"' "$UI_XML" && ! grep -q 'text="Search episodes"' "$UI_XML"; then
    fail "Podcast detail did not show the episode search field"
  fi
  focused_line="$(grep -oE 'text="[^"]*"[^>]*focused="true"[^>]+' "$UI_XML" || true)"
  if [[ "$focused_line" == *'bounds="[0,'* || "$focused_line" == *'bounds="[28,'* ]]; then
    fail "Focus stayed in the sidebar after opening podcast detail: $focused_line"
  fi
  capture_screen "podcast-detail"

  log "Adding podcast to library updates the detail button"
  press 23
  sleep 1
  dump_ui
  assert_xml_contains 'text="Dejar de seguir"'
  if grep -q 'text="Seguir"' "$UI_XML"; then
    fail "Follow button did not change after following the podcast"
  fi
  capture_screen "podcast-detail-added"

  log "Checking first episode focus and player launch"
  press 20
  sleep 0.5
  press 20
  sleep 0.5
  press 20
  sleep 1
  dump_ui
  focused_line="$(grep -oE 'text="[^"]*"[^>]*focused="true"[^>]+' "$UI_XML" || true)"
  if [[ "$focused_line" == *'bounds="[0,'* || "$focused_line" == *'bounds="[28,'* ]]; then
    fail "Focus moved to sidebar instead of first episode: $focused_line"
  fi
  capture_screen "podcast-first-episode"
  press 23
  sleep 3
  dump_ui
  assert_xml_contains 'text="Agregar a Escuchando"'
  assert_xml_contains 'text="Descripción del episodio"'
  capture_screen "episode-detail"

  # Playing an episode must keep the user on the episode detail route. The
  # persistent mini-player is the playback surface; the old full-screen player
  # is not opened as a side effect of pressing Reproducir here.
  press 23
  sleep 5
  dump_ui
  assert_xml_contains 'text="Progreso"'
  assert_xml_contains 'text="Reproducir"'
  capture_screen "episode-playing"

  log "Checking Settings cache clearing"
  adb shell am start -S -n com.podtvcast.app/.MainActivity >/dev/null
  sleep 1
  # Re-enter the sidebar from whichever content control retained focus after
  # playback, then select Settings by its stable route position.
  press 21
  for step in {1..9}; do press 20; done
  press 23
  sleep 1
  dump_ui
  assert_xml_contains 'text="Configuración"'

  press 20
  sleep 0.2
  press 20
  sleep 0.2
  press 23
  sleep 0.5
  dump_ui
  assert_xml_contains 'text="Datos y almacenamiento"'
  assert_xml_contains 'text="Vaciar cache"'
  assert_xml_contains 'text="Reiniciar datos"'

  press 23
  sleep 0.8
  dump_ui
  assert_xml_contains 'text="Cache vaciada."'
  capture_screen "settings-cache-cleared"

  log "Functional checks passed"
fi
