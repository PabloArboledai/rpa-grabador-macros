#!/usr/bin/env bash
# Build en nube (GitHub Actions o Kaggle). Requiere: JDK 17, Android SDK 34,
# Gradle 8.9 en PATH o ./gradlew. Nunca correr en máquinas locales de Rubén.
set -euo pipefail
cd "$(dirname "$0")/.."

FLAVORS="${FLAVORS:-rubencito ricardito estebitan nubecita planets felipito}"

if [ ! -x ./gradlew ]; then
  command -v gradle >/dev/null || { echo "Falta gradle en PATH para generar el wrapper"; exit 1; }
  gradle wrapper --gradle-version 8.9
fi

mkdir -p dist
for f in $FLAVORS; do
  cap="$(printf '%s' "$f" | sed 's/./\U&/')"
  ./gradlew ":app:assemble${cap}Debug" --stacktrace
  apk="$(find "app/build/outputs/apk/$f/debug" -name '*.apk' | head -1)"
  cp "$apk" "dist/grabador-macros-$f-debug.apk"
done
cd dist && sha256sum ./*.apk | tee SHA256SUMS.txt && ls -l
