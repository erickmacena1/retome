#!/usr/bin/env bash
set -euo pipefail

if [ "$#" -eq 0 ]; then
    adb shell wm size
else
    adb shell wm size "$@"
fi
