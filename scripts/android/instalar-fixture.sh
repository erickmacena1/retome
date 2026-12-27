#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")/../.."

VARIANTE="${1:-padrao}"
case "$VARIANTE" in
    padrao)
        TAREFA="assemblePadraoDebug"
        APK="fixture-alvo/build/outputs/apk/padrao/debug/fixture-alvo-padrao-debug.apk"
        PACOTE="com.erickmacena.retome.fixture"
        ;;
    semsuporte)
        TAREFA="assembleSemsuporteDebug"
        APK="fixture-alvo/build/outputs/apk/semsuporte/debug/fixture-alvo-semsuporte-debug.apk"
        PACOTE="com.erickmacena.retome.fixture.semsuporte"
        ;;
    semintent)
        TAREFA="assembleSemintentDebug"
        APK="fixture-alvo/build/outputs/apk/semintent/debug/fixture-alvo-semintent-debug.apk"
        PACOTE="com.erickmacena.retome.fixture.semintent"
        ;;
    *)
        echo "Uso: $0 [padrao|semsuporte|semintent]" >&2
        exit 1
        ;;
esac

./gradlew ":fixture-alvo:${TAREFA}"
adb install -r "$APK"
adb shell pm list packages "$PACOTE"
