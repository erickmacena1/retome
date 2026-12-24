#!/usr/bin/env bash
set -euo pipefail

OUT="${1:-/tmp/retome-window-dump.xml}"
adb shell uiautomator dump /sdcard/window_dump.xml >/dev/null
adb exec-out cat /sdcard/window_dump.xml >"$OUT"
echo "$OUT"
