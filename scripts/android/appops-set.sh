#!/usr/bin/env bash
set -euo pipefail

adb shell appops set "$@"
