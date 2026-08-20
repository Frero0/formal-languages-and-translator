#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
source "$ROOT_DIR/scripts/java-env.sh"

"$ROOT_DIR/scripts/build.sh"

mkdir -p "$ROOT_DIR/build/test-classes" "$ROOT_DIR/build/generated"
"$JAVA_COMPILER" -Xlint:all -Werror \
    -cp "$ROOT_DIR/build/classes" \
    -d "$ROOT_DIR/build/test-classes" \
    "$ROOT_DIR/tests/ProjectTests.java"

"$JAVA_COMMAND" -ea \
    -cp "$ROOT_DIR/build/classes:$ROOT_DIR/build/test-classes" \
    ProjectTests

cd "$ROOT_DIR"
"$JAVA_COMMAND" -cp build/classes ArithmeticParser >/dev/null
"$JAVA_COMMAND" -cp build/classes Evaluator >/dev/null
"$JAVA_COMMAND" -cp build/classes LanguageParser >/dev/null

check_generated_program() {
    local source_file="$1"
    local standard_input="$2"
    local expected_output="$3"
    local actual_output

    cd "$ROOT_DIR"
    "$JAVA_COMMAND" -cp build/classes Translator "$source_file" >/dev/null

    cd "$ROOT_DIR/build/generated"
    "$JAVA_COMMAND" -jar "$ROOT_DIR/lib/jasmin.jar" Output.j >/dev/null
    actual_output="$(printf '%b' "$standard_input" | "$JAVA_COMMAND" -cp . Output)"

    if [[ "$actual_output" != "$expected_output" ]]; then
        echo "Generated program returned unexpected output for $source_file:" >&2
        echo "$actual_output" >&2
        exit 1
    fi
}

check_generated_program \
    "$ROOT_DIR/examples/program.lft" \
    $'48\n18\n' \
    $'6\n6\n100\n60\n303'
check_generated_program \
    "$ROOT_DIR/tests/fixtures/arithmetic.lft" \
    '' \
    $'9\n24\n4\n20'
check_generated_program \
    "$ROOT_DIR/tests/fixtures/booleans.lft" \
    '' \
    $'1\n2\n3'
check_generated_program \
    "$ROOT_DIR/tests/fixtures/block-and-loop.lft" \
    '' \
    $'0\n7'

echo "End-to-end compiler check passed."
