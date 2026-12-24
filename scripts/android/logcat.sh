#!/usr/bin/env bash
set -euo pipefail

adb logcat -d "$@"
