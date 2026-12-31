#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")/../.."

ABRIR=0
for arg in "$@"; do
    case "$arg" in
        --abrir) ABRIR=1 ;;
        -h|--help)
            echo "Uso: $0 [--abrir]"
            echo "Gera o APK de debug do app e imprime o caminho do arquivo e da pasta (WSL e Windows)."
            echo "  --abrir  abre a pasta no Explorador de Arquivos do Windows (WSL2)"
            exit 0
            ;;
        *)
            echo "Uso: $0 [--abrir]" >&2
            exit 1
            ;;
    esac
done

if [ "$ABRIR" -eq 1 ]; then
    ./gradlew apk -Paprir=true
else
    ./gradlew apk
fi
