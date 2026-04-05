#!/usr/bin/env bash
set -euo pipefail

PROJECT_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
OUT_DIR="$PROJECT_ROOT/out"
JAR_PATH="$PROJECT_ROOT/lib/sqlite-jdbc.jar"

if ! command -v java >/dev/null 2>&1; then
  echo "Erreur: java est introuvable dans WSL." >&2
  echo "Installez un JDK puis relancez ./run.sh" >&2
  exit 1
fi

if ! command -v javac >/dev/null 2>&1; then
  echo "Erreur: javac est introuvable dans WSL." >&2
  echo "Installez un JDK puis relancez ./run.sh" >&2
  exit 1
fi

if [ ! -f "$JAR_PATH" ]; then
  echo "Erreur: driver SQLite introuvable: $JAR_PATH" >&2
  exit 1
fi

mkdir -p "$PROJECT_ROOT/data"
rm -rf "$OUT_DIR"
mkdir -p "$OUT_DIR"

mapfile -t SOURCES < <(find "$PROJECT_ROOT/src" -type f -name "*.java" | sort)

javac -cp "$JAR_PATH" -d "$OUT_DIR" "${SOURCES[@]}"
java --enable-native-access=ALL-UNNAMED -cp "$OUT_DIR:$JAR_PATH" main.Main
