#!/usr/bin/env bash
# Runs every program (Java 21+) and stores its output next to it:
#   java/*.java            -> java/output/<Name>.txt
#   java/solutions/*.java  -> java/output/solutions/<Name>.txt   (interview solutions; exit 1 on a failed test)
# Usage:  ./run-all.sh
set -euo pipefail
cd "$(dirname "$0")"
mkdir -p output/solutions
for f in *.java solutions/*.java; do
  name="${f%.java}"
  echo "== $name"
  java -Dstdout.encoding=UTF-8 "$f" | tee "output/$name.txt"
done
