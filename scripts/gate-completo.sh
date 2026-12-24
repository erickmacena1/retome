#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")/.."

export ANDROID_HOME="${ANDROID_HOME:-$HOME/Android/Sdk}"
export ANDROID_SDK_ROOT="${ANDROID_SDK_ROOT:-$ANDROID_HOME}"

./scripts/gate-rapido.sh
./gradlew assembleDebug connectedDebugAndroidTest
gitleaks git . --redact --no-banner
osv-scanner scan source -r .
