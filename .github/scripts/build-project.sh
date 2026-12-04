#!/usr/bin/env bash
# Builds one loader project (a folder with its own gradlew) and turns compile errors into GitHub annotations,
# so they show up on the run's page (and in the API) with file and line.
# Usage: build-project.sh <folder>
set -uo pipefail
dir="$1"
log="$(mktemp)"
chmod +x "$dir/gradlew"
( cd "$dir" && ./gradlew build --console=plain --stacktrace ) 2>&1 | tee "$log"
code=${PIPESTATUS[0]}
if [ "$code" -ne 0 ]; then
  # javac: path/File.java:12: error: message
  grep -E '^/.+\.java:[0-9]+: error: ' "$log" | head -40 | while IFS= read -r line; do
    file="${line%%:*}"; rest="${line#*:}"; num="${rest%%:*}"; msg="${rest#*: error: }"
    file="${file#"$GITHUB_WORKSPACE/"}"
    echo "::error file=$file,line=$num::$msg"
  done
  # Gradle's own summary (dependency, mixin or plugin problems)
  awk '/^\* What went wrong:/{f=1;next} /^\* Try:/{f=0} f' "$log" | grep -v '^$' | head -15 | while IFS= read -r line; do
    echo "::error title=$dir::$line"
  done
fi
exit "$code"
