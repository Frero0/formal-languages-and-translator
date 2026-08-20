#!/usr/bin/env bash

if [[ -n "${JAVA_HOME:-}" && -x "$JAVA_HOME/bin/java" && -x "$JAVA_HOME/bin/javac" ]]; then
    JAVA_COMMAND="$JAVA_HOME/bin/java"
    JAVA_COMPILER="$JAVA_HOME/bin/javac"
elif [[ -x /opt/homebrew/opt/openjdk@21/bin/java ]]; then
    JAVA_COMMAND="/opt/homebrew/opt/openjdk@21/bin/java"
    JAVA_COMPILER="/opt/homebrew/opt/openjdk@21/bin/javac"
elif command -v java >/dev/null 2>&1 && command -v javac >/dev/null 2>&1; then
    JAVA_COMMAND="$(command -v java)"
    JAVA_COMPILER="$(command -v javac)"
else
    echo "A JDK is required. Install Java 17 or newer and set JAVA_HOME." >&2
    exit 1
fi

export JAVA_COMMAND JAVA_COMPILER
