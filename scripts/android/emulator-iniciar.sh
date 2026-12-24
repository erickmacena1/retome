#!/usr/bin/env bash
set -euo pipefail

export ANDROID_HOME="${ANDROID_HOME:-$HOME/Android/Sdk}"
export ANDROID_SDK_ROOT="${ANDROID_SDK_ROOT:-$ANDROID_HOME}"
AVD="${RETOME_AVD:-retome_api36}"
LOG="${TMPDIR:-/tmp}/retome-emulator.log"
PID_FILE="${TMPDIR:-/tmp}/retome-emulator.pid"

if [ "$(adb get-state 2>/dev/null || true)" = "device" ]; then
    echo "Emulador já está em execução."
    exit 0
fi

nohup emulator -avd "$AVD" \
    -no-window \
    -no-audio \
    -no-boot-anim \
    -gpu swiftshader_indirect \
    -no-snapshot \
    >"$LOG" 2>&1 &
echo $! >"$PID_FILE"

adb wait-for-device
for _ in $(seq 1 180); do
    if [ "$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" = "1" ]; then
        echo "Emulador pronto (PID $(cat "$PID_FILE"))."
        exit 0
    fi
    sleep 2
done

echo "Tempo esgotado aguardando o boot do emulador; veja $LOG." >&2
exit 1
