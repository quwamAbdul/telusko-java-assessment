#!/usr/bin/env sh
set -eu
cd "$(dirname "$0")/.."
sh scripts/build.sh
javac --release 17 -cp out -d out test/assessment/*.java
java -cp out assessment.InventoryTest
java -cp out assessment.LoanTest
