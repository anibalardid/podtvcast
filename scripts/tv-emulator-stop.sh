#!/usr/bin/env bash
# Stop the Android TV emulator launchd service. The emulator wrapper disables
# snapshot save/load so a stale guest clock cannot break TLS-backed discovery.
set -euo pipefail
UID_NUM="$(id -u)"
LABEL="com.podtvcast.tvemu"

if launchctl bootout "gui/$UID_NUM/$LABEL" 2>/dev/null; then
  echo "Emulator service stopped."
else
  echo "Service not running (or already stopped)."
fi
