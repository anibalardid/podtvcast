#!/usr/bin/env bash
# Wrapper run by launchd (com.podtvcast.tvemu). Self-contained env + emulator exec.
export ANDROID_HOME="${ANDROID_HOME:-$HOME/android-sdk}"
export ANDROID_SDK_ROOT="$ANDROID_HOME"
export ANDROID_AVD_HOME="${ANDROID_AVD_HOME:-$HOME/android-avd}"
export ANDROID_USER_HOME="${ANDROID_USER_HOME:-$HOME/.android}"
export JAVA_HOME="$(/usr/libexec/java_home -v 21)"
export PATH="$ANDROID_HOME/platform-tools:$ANDROID_HOME/emulator:$ANDROID_HOME/cmdline-tools/latest/bin:$PATH"

if [ ! -x "$ANDROID_HOME/emulator/emulator" ]; then
  echo "Android emulator not found at $ANDROID_HOME/emulator/emulator" >&2
  exit 1
fi

if [ ! -d "$ANDROID_AVD_HOME" ]; then
  echo "Android AVD directory not found at $ANDROID_AVD_HOME" >&2
  exit 1
fi

AVD_NAME="${1:-tv_1080p}"
exec "$ANDROID_HOME/emulator/emulator" -avd "$AVD_NAME" -gpu host -memory 3072 -no-boot-anim -audio coreaudio -no-snapshot-load -no-snapshot-save
