#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")/../.."

./gradlew :fixture-alvo:assembleDebug
adb install -r fixture-alvo/build/outputs/apk/debug/fixture-alvo-debug.apk
adb shell pm list packages com.erickmacena.retome.fixture
