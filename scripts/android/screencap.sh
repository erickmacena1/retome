#!/usr/bin/env bash
set -euo pipefail

OUT="${1:-capturas/tela-$(date +%Y%m%d-%H%M%S).png}"
mkdir -p "$(dirname "$OUT")"
adb exec-out screencap -p >"$OUT"
echo "$OUT"
