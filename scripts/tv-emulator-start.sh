#!/usr/bin/env bash
# Start (or restart) the Android TV emulator launchd service.
set -euo pipefail
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
LABEL="com.podtvcast.tvemu"
UID_NUM="$(id -u)"
PLIST="/tmp/$LABEL.plist"
AVD_NAME="${1:-tv_1080p}"

PROGRAM_PATH="$SCRIPT_DIR/tv-emulator.sh"
PROGRAM_PATH_ESCAPED="${PROGRAM_PATH//&/&amp;}"
PROGRAM_PATH_ESCAPED="${PROGRAM_PATH_ESCAPED//</&lt;}"
PROGRAM_PATH_ESCAPED="${PROGRAM_PATH_ESCAPED//>/&gt;}"

cat > "$PLIST" <<EOF
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE plist PUBLIC "-//Apple//DTD PLIST 1.0//EN" "http://www.apple.com/DTDs/PropertyList-1.0.dtd">
<plist version="1.0"><dict>
  <key>Label</key><string>$LABEL</string>
  <key>ProgramArguments</key>
  <array>
    <string>/bin/bash</string>
    <string>$PROGRAM_PATH_ESCAPED</string>
    <string>$AVD_NAME</string>
  </array>
  <key>RunAtLoad</key><true/>
  <key>KeepAlive</key><false/>
  <key>StandardOutPath</key><string>/tmp/tvemu.log</string>
  <key>StandardErrorPath</key><string>/tmp/tvemu.err.log</string>
</dict></plist>
EOF

if launchctl print "gui/$UID_NUM/$LABEL" >/dev/null 2>&1; then
  echo "Job exists — reloading it with the current repo path..."
  launchctl bootout "gui/$UID_NUM/$LABEL" >/dev/null 2>&1 || true
  for attempt in {1..10}; do
    launchctl print "gui/$UID_NUM/$LABEL" >/dev/null 2>&1 || break
    sleep 1
  done
fi

echo "Bootstrapping $LABEL..."
for attempt in {1..5}; do
  if launchctl bootstrap "gui/$UID_NUM" "$PLIST"; then
    break
  fi
  [[ "$attempt" -eq 5 ]] && exit 1
  sleep 1
done

echo "Emulator service requested for AVD $AVD_NAME."
echo "  Check: launchctl print gui/$UID_NUM/$LABEL"
echo "  Logs:  /tmp/tvemu.log"
