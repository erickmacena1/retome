#!/usr/bin/env bash
set -euo pipefail

PID_FILE="${TMPDIR:-/tmp}/retome-emulator.pid"

adb emu kill >/dev/null 2>&1 || true
if [ -f "$PID_FILE" ]; then
    rm -f "$PID_FILE"
fi
