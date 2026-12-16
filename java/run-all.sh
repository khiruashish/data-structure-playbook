#!/usr/bin/env bash
# Runs every program (Java 21+) and stores its output in java/output/<Name>.txt.
# Usage:  ./run-all.sh          (from the java/ folder)
set -euo pipefail
cd "$(dirname "$0")"
mkdir -p output
for f in *.java; do
  name="${f%.java}"
  echo "== $name"
  java -Dstdout.encoding=UTF-8 "$f" | tee "output/$name.txt"
done
