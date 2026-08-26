#!/usr/bin/env bash
# Source this file to load the Android toolchain for the CURRENT shell only.
# Java 21 is used inside this session.
# Usage:  source scripts/android-env.sh
export ANDROID_HOME="${ANDROID_HOME:-$HOME/android-sdk}"
export ANDROID_SDK_ROOT="$ANDROID_HOME"
export ANDROID_AVD_HOME="${ANDROID_AVD_HOME:-$HOME/android-avd}"
export ANDROID_USER_HOME="${ANDROID_USER_HOME:-$HOME/.android}"

# Java 21 for Android builds only (does not affect other shells / Elasticsearch)
if [ -d "/Library/Java/JavaVirtualMachines/zulu-21.jdk/Contents/Home" ]; then
  JAVA_HOME="/Library/Java/JavaVirtualMachines/zulu-21.jdk/Contents/Home"
elif [ -x "/usr/libexec/java_home" ]; then
  JAVA_HOME="$(/usr/libexec/java_home -v 21 2>/dev/null)"
fi
export JAVA_HOME

export PATH="$ANDROID_HOME/platform-tools:$ANDROID_HOME/emulator:$ANDROID_HOME/cmdline-tools/latest/bin:$PATH"

if [ ! -x "$ANDROID_HOME/platform-tools/adb" ]; then
  echo "Android SDK not found at $ANDROID_HOME" >&2
  echo "Expected a symlink to the external SDK; refusing to create a local directory." >&2
  return 1 2>/dev/null || exit 1
fi

if [ ! -x "$ANDROID_HOME/emulator/emulator" ]; then
  echo "Android emulator not found at $ANDROID_HOME/emulator/emulator" >&2
  return 1 2>/dev/null || exit 1
fi

if [ ! -d "$ANDROID_AVD_HOME" ]; then
  echo "Android AVD directory not found at $ANDROID_AVD_HOME" >&2
  echo "Expected a symlink to the external AVD directory; refusing to create a local directory." >&2
  return 1 2>/dev/null || exit 1
fi

echo "Android env loaded for this shell:"
echo "  ANDROID_HOME = $ANDROID_HOME"
echo "  ANDROID_AVD_HOME = $ANDROID_AVD_HOME"
echo "  ANDROID_USER_HOME = $ANDROID_USER_HOME"
echo "  JAVA_HOME    = $JAVA_HOME"
