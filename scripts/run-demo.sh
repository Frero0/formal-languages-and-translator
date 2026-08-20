#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
source "$ROOT_DIR/scripts/java-env.sh"
FIRST_VALUE="${1:-48}"
SECOND_VALUE="${2:-18}"

"$ROOT_DIR/scripts/build.sh"

cd "$ROOT_DIR"
"$JAVA_COMMAND" -cp build/classes Translator

cd "$ROOT_DIR/build/generated"
"$JAVA_COMMAND" -jar "$ROOT_DIR/lib/jasmin.jar" Output.j

printf '\nRunning the generated program with values %s and %s:\n' \
    "$FIRST_VALUE" "$SECOND_VALUE"
printf '%s\n%s\n' "$FIRST_VALUE" "$SECOND_VALUE" \
    | "$JAVA_COMMAND" -cp . Output
