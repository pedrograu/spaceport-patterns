#!/usr/bin/env bash
set -euo pipefail

root="$(cd "$(dirname "$0")/.." && pwd)"
python="${PYTHON:-$root/.venv/bin/python}"
[[ -x "$python" ]] || python="python3"

if [[ $# -gt 0 ]]; then
  patterns=("$@")
else
  patterns=()
  for dir in "$root"/patterns/*/; do
    patterns+=("$(basename "$dir")")
  done
fi

status=0
for pattern in "${patterns[@]}"; do
  package="${pattern//-/_}"
  java_out="$("$root/gradlew" -p "$root" -q --console=plain ":$pattern-java:run")"
  kotlin_out="$("$root/gradlew" -p "$root" -q --console=plain ":$pattern-kotlin:run")"
  python_out="$(cd "$root/patterns/$pattern/python" && "$python" -m "$package.demo")"
  if [[ "$java_out" == "$kotlin_out" && "$java_out" == "$python_out" ]]; then
    echo "$pattern: Java, Kotlin and Python demos match"
  else
    echo "$pattern: demo outputs differ"
    diff <(echo "$java_out") <(echo "$kotlin_out") | sed 's/^/  java vs kotlin: /' || true
    diff <(echo "$java_out") <(echo "$python_out") | sed 's/^/  java vs python: /' || true
    status=1
  fi
done
exit "$status"
