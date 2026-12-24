#!/usr/bin/env bash
set -euo pipefail

adb shell pm grant "$@"
