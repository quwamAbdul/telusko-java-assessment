#!/usr/bin/env sh
set -eu
cd "$(dirname "$0")/.."
sh scripts/build.sh
# java -cp out assessment.Main
java -cp "out;lib/*" assessment.Main
