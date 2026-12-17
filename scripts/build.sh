#!/usr/bin/env sh
set -eu
cd "$(dirname "$0")/.."
mkdir -p out
# javac --release 17 -d out src/assessment/*.java
javac --release 17 -cp "lib/*" -d out src/assessment/*.java
