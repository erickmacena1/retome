#!/usr/bin/env bash
set -euo pipefail

if [ "$#" -eq 0 ]; then
    adb shell wm density
else
    adb shell wm density "$@"
fi
